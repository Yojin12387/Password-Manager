package com.example.yakrut

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AddEmailPasswordActivity : AppCompatActivity() {
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    private lateinit var editTextEmail: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var buttonAdd: Button

    private lateinit var siteName: String // Переменная для хранения названия сайта

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_email_password)

        // Инициализация Firestore и FirebaseAuth
        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        // Получение названия сайта из Intent
        siteName = intent.getStringExtra("siteName") ?: ""

        // Проверка на пустое название сайта
        if (siteName.isEmpty()) {
            Toast.makeText(this, "Ошибка: название сайта не передано.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Получение ссылок на элементы интерфейса
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        buttonAdd = findViewById(R.id.buttonAdd)

        // Установка обработчика нажатия на кнопку "Добавить"
        buttonAdd.setOnClickListener {
            val email = editTextEmail.text.toString().trim()
            val password = editTextPassword.text.toString().trim()

            if (email.isNotEmpty() && password.isNotEmpty()) {
                saveEmailPassword(email, password)
            } else {
                Toast.makeText(this, "Пожалуйста, заполните все поля", Toast.LENGTH_SHORT).show()
            }
        }

        // Обработчик нажатия на кнопку "Назад"
        val buttonBack: ImageButton = findViewById(R.id.buttonBack)
        buttonBack.setOnClickListener {
            finish()
        }
    }

    @SuppressLint("SuspiciousIndentation")
    private fun saveEmailPassword(email: String, password: String) {
        val userId = auth.currentUser?.uid ?: return

        val credentialsData = hashMapOf(
            "email" to email,
            "password" to password
        )

        val path = "users/$userId/sites/$siteName/credentials/$email"
        Log.d("FirestorePath", path)

        db.collection("users")
            .document(userId)
            .collection("sites")
            .document(siteName)
            .collection("credentials")
            .document(email)
            .set(credentialsData)
            .addOnSuccessListener {
                Toast.makeText(this, "Учетные данные успешно добавлены", Toast.LENGTH_SHORT).show()
                setResult(RESULT_OK)
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка при добавлении учетных данных: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}


