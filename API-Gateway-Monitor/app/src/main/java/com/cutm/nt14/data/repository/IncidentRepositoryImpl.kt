package com.cutm.nt14.data.repository

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.cutm.nt14.data.local.daos.AbuseEventDao
import com.cutm.nt14.data.local.daos.DDoSIncidentDao
import com.cutm.nt14.data.local.daos.FingerprintDao
import com.cutm.nt14.data.local.daos.ReportDao
import com.cutm.nt14.data.local.entities.Fingerprint
import com.cutm.nt14.domain.detector.FingerprintGenerator
import com.cutm.nt14.data.local.daos.RequestLogDao
import com.cutm.nt14.data.local.entities.Report
import com.cutm.nt14.data.local.entities.AbuseEvent
import com.cutm.nt14.data.local.entities.DDoSIncident
import com.cutm.nt14.data.local.entities.RequestLog
import com.cutm.nt14.domain.detector.AbuseDetector
import com.cutm.nt14.domain.detector.DDoSDetector
import com.cutm.nt14.domain.repository.IncidentRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.*
import javax.inject.Inject

class IncidentRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val abuseDao: AbuseEventDao,
    private val ddosDao: DDoSIncidentDao,
    private val logDao: RequestLogDao,
    private val reportDao: ReportDao,
    private val fingerprintDao: FingerprintDao
) : IncidentRepository {

    private val abuseDetector = AbuseDetector()
    private val ddosDetector = DDoSDetector()

    override fun getAllAbuseEvents(): Flow<List<AbuseEvent>> = abuseDao.getAllEvents()
    override fun getAllDDoSIncidents(): Flow<List<DDoSIncident>> = ddosDao.getAllIncidents()

    override suspend fun saveAbuseEvent(event: AbuseEvent) = abuseDao.insertEvent(event)
    override suspend fun saveDDoSIncident(incident: DDoSIncident) = ddosDao.insertIncident(incident)

    override suspend fun runDetection() {
        val allLogs = logDao.getAllLogs().first()
        
        // Group logs by IP/User for abuse detection
        val logsByIp = allLogs.groupBy { it.sourceIp }
        logsByIp.forEach { (ip, logs) ->
            val riskScore = abuseDetector.analyze(logs)
            if (riskScore >= 70) {
                val event = AbuseEvent(
                    eventId = UUID.randomUUID().toString(),
                    logId = logs.first().logId,
                    eventType = "ABUSE_IP",
                    riskScore = riskScore,
                    action = "ALERT",
                    createdAt = System.currentTimeMillis()
                )
                saveAbuseEvent(event)
                val userId = logs.first().userId
                val deviceId = android.provider.Settings.Secure.getString(
                    context.contentResolver, android.provider.Settings.Secure.ANDROID_ID
                ) ?: "unknown"
                fingerprintDao.insertFingerprint(
                    Fingerprint(
                        fingerprintId = FingerprintGenerator.generateUserFingerprint(userId, ip, deviceId),
                        userId = userId,
                        ipHash = FingerprintGenerator.generateHash(ip),
                        deviceHash = FingerprintGenerator.generateHash(deviceId),
                        tokenHash = FingerprintGenerator.generateHash(userId),
                        riskLevel = if (riskScore >= 90) "HIGH" else "MEDIUM"
                    )
                )
                sendAlert("API Abuse Detected", "IP $ip has a risk score of $riskScore")
            }
        }

        // Group logs by Endpoint for DDoS detection
        val logsByEndpoint = allLogs.groupBy { it.endpointId }
        logsByEndpoint.forEach { (endpointId, logs) ->
            if (ddosDetector.analyze(logs)) {
                val incident = DDoSIncident(
                    incidentId = UUID.randomUUID().toString(),
                    endpointId = endpointId,
                    startTime = System.currentTimeMillis(),
                    requestSpike = logs.size, // Simplified
                    severity = "CRITICAL",
                    status = "ACTIVE"
                )
                saveDDoSIncident(incident)
                sendAlert("DDoS Attack Detected", "Critical spike on endpoint $endpointId")
            }
        }

        generateDailyReport(allLogs)
    }

    /** Builds one report per calendar day from the last 24h of logs; same-day runs overwrite it. */
    private suspend fun generateDailyReport(allLogs: List<RequestLog>) {
        val now = System.currentTimeMillis()
        val dayLogs = allLogs.filter { now - it.timestamp <= 24L * 60 * 60 * 1000 }
        if (dayLogs.isEmpty()) return

        val failed = dayLogs.count { it.statusCode >= 400 }
        val throttled = dayLogs.count { it.statusCode == 429 }
        val avgLatency = dayLogs.map { it.latencyMs }.average().toInt()
        val errorRate = failed * 100 / dayLogs.size
        val abuseCount = abuseDao.getAllEvents().first().count { now - it.createdAt <= 24L * 60 * 60 * 1000 }
        val incidentCount = ddosDao.getAllIncidents().first().count { now - it.startTime <= 24L * 60 * 60 * 1000 }
        val topEndpoint = dayLogs.groupingBy { it.endpointId }.eachCount().maxByOrNull { it.value }?.key ?: "-"

        val recommendation = when {
            incidentCount > 0 -> "Spike incidents recorded: tighten the burst limit on $topEndpoint and review blacklist candidates."
            errorRate >= 25 -> "Error rate is high ($errorRate%): lower the per-minute limit on $topEndpoint."
            abuseCount > 0 -> "Abusive sources detected: review the flagged IPs in the Security tab for blacklisting."
            else -> "Traffic is healthy. Current rate limit rules are adequate."
        }
        val day = java.text.SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        reportDao.insertReport(
            Report(
                reportId = "daily_$day",
                period = "DAILY $day",
                summary = "${dayLogs.size} requests, $errorRate% failed ($throttled throttled), avg latency ${avgLatency}ms, " +
                    "$abuseCount abuse events, $incidentCount DDoS incidents. Busiest endpoint: $topEndpoint.",
                recommendation = recommendation,
                generatedAt = now
            )
        )
    }

    private fun sendAlert(title: String, body: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "high_risk_alerts"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "High-Risk Security Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
    }
}
