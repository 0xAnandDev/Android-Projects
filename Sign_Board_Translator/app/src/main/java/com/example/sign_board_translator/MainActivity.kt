package com.example.sign_board_translator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // Spinner languages and their codes (same order)
    private val languageNames = arrayOf("English", "Hindi", "Odia", "Telugu", "Bengali")
    private val languageCodes = arrayOf("en", "hi", "or", "te", "bn")

    private lateinit var imageView: ImageView
    private lateinit var etSourceText: EditText
    private lateinit var tvDetected: TextView
    private lateinit var spinnerTarget: Spinner
    private lateinit var tvTranslated: TextView
    private lateinit var progressBar: ProgressBar

    private var detectedCode = "en"   // source language found by ML Kit
    private var photoUri: Uri? = null

    // Camera: saves a full size photo to photoUri
    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success && photoUri != null) {
            processImage(photoUri!!)
        }
    }

    // Gallery: pick any image
    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            processImage(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        imageView = findViewById(R.id.imageView)
        etSourceText = findViewById(R.id.etSourceText)
        tvDetected = findViewById(R.id.tvDetected)
        spinnerTarget = findViewById(R.id.spinnerTarget)
        tvTranslated = findViewById(R.id.tvTranslated)
        progressBar = findViewById(R.id.progressBar)

        val user = FirebaseAuth.getInstance().currentUser
        findViewById<TextView>(R.id.tvUser).text = "Hello, " + (user?.displayName ?: "User")

        // Fill the spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, languageNames)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerTarget.adapter = adapter

        findViewById<Button>(R.id.btnCamera).setOnClickListener { openCamera() }
        findViewById<Button>(R.id.btnGallery).setOnClickListener { pickImage.launch("image/*") }
        findViewById<Button>(R.id.btnDetect).setOnClickListener { detectLanguage(etSourceText.text.toString()) }
        findViewById<Button>(R.id.btnTranslate).setOnClickListener { translateText() }
        findViewById<Button>(R.id.btnCopy).setOnClickListener { copyText() }
        findViewById<Button>(R.id.btnShare).setOnClickListener { shareText() }
        findViewById<Button>(R.id.btnHistory).setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener { logout() }
    }

    private fun openCamera() {
        // Create an empty file in the cache folder for the camera to write into
        val folder = File(cacheDir, "images")
        folder.mkdirs()
        val file = File(folder, "photo.jpg")
        photoUri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        takePicture.launch(photoUri!!)
    }

    // ML Kit Text Recognition
    private fun processImage(uri: Uri) {
        imageView.setImageURI(null)   // forces refresh when the same file is reused
        imageView.setImageURI(uri)

        val image = InputImage.fromFilePath(this, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        recognizer.process(image)
            .addOnSuccessListener { result ->
                if (result.text.isEmpty()) {
                    Toast.makeText(this, "No text found in image", Toast.LENGTH_SHORT).show()
                } else {
                    etSourceText.setText(result.text)
                    detectLanguage(result.text)
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Text recognition failed: " + e.message, Toast.LENGTH_LONG).show()
            }
    }

    // ML Kit Language Identification
    private fun detectLanguage(text: String) {
        if (text.isBlank()) {
            Toast.makeText(this, "Enter or scan some text first", Toast.LENGTH_SHORT).show()
            return
        }

        val languageIdentifier = LanguageIdentification.getClient()
        languageIdentifier.identifyPossibleLanguages(text)
            .addOnSuccessListener { languages ->
                val best = languages[0]   // list is sorted, highest confidence first
                val percent = (best.confidence * 100).toInt()

                if (best.languageTag == "und") {
                    detectedCode = "en"   // undetermined: use English as source
                    tvDetected.text = "Detected: Unknown (using English)"
                } else {
                    detectedCode = best.languageTag
                    tvDetected.text = "Detected: " + getLanguageName(detectedCode) + " ($percent%)"
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Language detection failed: " + e.message, Toast.LENGTH_LONG).show()
            }
    }

    private fun getLanguageName(code: String): String {
        val index = languageCodes.indexOf(code)
        return if (index >= 0) languageNames[index] else code
    }

    // MyMemory translation
    private fun translateText() {
        val text = etSourceText.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(this, "Nothing to translate", Toast.LENGTH_SHORT).show()
            return
        }

        val sourceCode = detectedCode
        val targetCode = languageCodes[spinnerTarget.selectedItemPosition]

        if (sourceCode == targetCode) {
            Toast.makeText(this, "Source and target language are the same", Toast.LENGTH_SHORT).show()
            return
        }

        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                // Network call on a background thread
                val translated = withContext(Dispatchers.IO) {
                    TranslateApi.translate(text, sourceCode, targetCode)
                }
                tvTranslated.text = translated
                saveToHistory(text, translated, sourceCode, targetCode)
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Translation failed: " + e.message, Toast.LENGTH_LONG).show()
            }
            progressBar.visibility = View.GONE
        }
    }

    // Room: save one history row
    private suspend fun saveToHistory(source: String, translated: String, from: String, to: String) {
        val date = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(Date())
        val item = HistoryEntity(
            sourceText = source,
            translatedText = translated,
            sourceLang = getLanguageName(from),
            targetLang = getLanguageName(to),
            date = date
        )
        withContext(Dispatchers.IO) {
            AppDatabase.getDatabase(this@MainActivity).historyDao().insert(item)
        }
    }

    private fun copyText() {
        val text = tvTranslated.text.toString()
        if (text.isEmpty()) return
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("translation", text))
        Toast.makeText(this, "Copied", Toast.LENGTH_SHORT).show()
    }

    private fun shareText() {
        val text = tvTranslated.text.toString()
        if (text.isEmpty()) return
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, text)
        startActivity(Intent.createChooser(intent, "Share translation"))
    }

    private fun logout() {
        FirebaseAuth.getInstance().signOut()
        lifecycleScope.launch {
            // Also forget the chosen Google account
            CredentialManager.create(this@MainActivity).clearCredentialState(ClearCredentialStateRequest())
            startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            finish()
        }
    }
}
