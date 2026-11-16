package com.example.sign_board_translator

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.lifecycle.lifecycleScope
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        progressBar = findViewById(R.id.progressBar)

        // Already signed in? Go straight to the main screen.
        if (auth.currentUser != null) {
            openMain()
            return
        }

        findViewById<Button>(R.id.btnGoogleSignIn).setOnClickListener {
            signInWithGoogle()
        }
    }

    private fun signInWithGoogle() {
        // default_web_client_id is created automatically from google-services.json
        val googleOption = GetSignInWithGoogleOption
            .Builder(getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleOption)
            .build()

        progressBar.visibility = View.VISIBLE
        lifecycleScope.launch {
            try {
                // 1. Show the Google account picker
                val credentialManager = CredentialManager.create(this@LoginActivity)
                val result = credentialManager.getCredential(this@LoginActivity, request)

                // 2. Get the Google ID token
                val googleCredential = GoogleIdTokenCredential.createFrom(result.credential.data)

                // 3. Sign in to Firebase with that token
                val firebaseCredential = GoogleAuthProvider.getCredential(googleCredential.idToken, null)
                auth.signInWithCredential(firebaseCredential)
                    .addOnSuccessListener {
                        progressBar.visibility = View.GONE
                        Toast.makeText(this@LoginActivity, "Welcome " + it.user?.displayName, Toast.LENGTH_SHORT).show()
                        openMain()
                    }
                    .addOnFailureListener { e ->
                        progressBar.visibility = View.GONE
                        Toast.makeText(this@LoginActivity, "Firebase error: " + e.message, Toast.LENGTH_LONG).show()
                    }
            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                Toast.makeText(this@LoginActivity, "Sign-in failed: " + e.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
