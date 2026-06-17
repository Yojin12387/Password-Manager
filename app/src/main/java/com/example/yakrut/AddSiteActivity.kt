package com.example.yakrut

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddSiteActivity : AppCompatActivity() {
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_site)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        setupWindowInsets()

        val siteNameEditText = findViewById<EditText>(R.id.editTextSiteName)
        val siteUrlEditText = findViewById<EditText>(R.id.editTextSiteUrl)
        val emailEditText = findViewById<EditText>(R.id.editTextEmail)
        val passwordEditText = findViewById<EditText>(R.id.editTextPassword)
        val addButton = findViewById<Button>(R.id.buttonAddSite)
        val backButton = findViewById<ImageButton>(R.id.buttonBack)

        addButton.setOnClickListener {
            addSite(siteNameEditText, siteUrlEditText, emailEditText, passwordEditText)
        }

        backButton.setOnClickListener {
            onBackPressed()
        }
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun addSite(
        siteNameEditText: EditText,
        siteUrlEditText: EditText,
        emailEditText: EditText,
        passwordEditText: EditText
    ) {
        val siteName = siteNameEditText.text.toString().trim()
        val siteUrl = siteUrlEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (siteName.isEmpty() || email.isEmpty() || password.isEmpty()) {
            showToast("Пожалуйста, заполните все обязательные поля")
            return
        }

        val currentUser = auth.currentUser ?: run {
            showToast("Пожалуйста, войдите в систему")
            return
        }

        val siteData = hashMapOf(
            "name" to siteName,
            "url" to siteUrl,
            "userId" to currentUser.uid
        )

        db.collection("users")
            .document(currentUser.uid)
            .collection("sites")
            .document(siteName)
            .set(siteData)
            .addOnSuccessListener {
                saveCredentials(currentUser.uid, siteName, email, password)
            }
            .addOnFailureListener { e ->
                showToast("Ошибка при добавлении сайта: ${e.message}")
            }
    }

    private fun saveCredentials(userId: String, siteName: String, email: String, password: String) {
        val credentialsData = hashMapOf(
            "email" to email,
            "password" to password
        )

        db.collection("users")
            .document(userId)
            .collection("sites")
            .document(siteName)
            .collection("credentials")
            .document(email)
            .set(credentialsData)
            .addOnSuccessListener {
                showToast("Сайт успешно добавлен")
                returnSiteName(siteName)
            }
            .addOnFailureListener { e ->
                showToast("Ошибка при добавлении учетных данных: ${e.message}")
            }
    }

    private fun returnSiteName(siteName: String) {
        val intent = Intent()
        intent.putExtra("SITE_NAME", siteName)
        setResult(RESULT_OK, intent)
        finish()
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
