package com.example.intentdemo

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.util.Log
import android.widget.Toast
import androidx.work.Worker
import androidx.work.WorkerParameters
import android.os.Handler
import android.os.Looper

class DownloadWorker(context: Context, workerParams: WorkerParameters) : Worker(context, workerParams) {

    override fun doWork(): Result {
        Log.d("DownloadWorker", "Work started: Downloading PDF...")
        
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(applicationContext, "Worker Started: Downloading PDF", Toast.LENGTH_SHORT).show()
        }

        try {
            val url = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"
            val request = DownloadManager.Request(Uri.parse(url))
                .setTitle("Downloading PDF")
                .setDescription("Downloading a sample PDF file")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "sample.pdf")
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val downloadManager = applicationContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)

            Log.d("DownloadWorker", "Work finished: Download enqueued")
            return Result.success()
        } catch (e: Exception) {
            Log.e("DownloadWorker", "Work failed: ${e.message}")
            return Result.failure()
        }
    }
}