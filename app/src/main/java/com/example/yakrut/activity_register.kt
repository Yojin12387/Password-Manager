package com.example.yakrut

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class ActivityRegister : AppCompatActivity() {
    private lateinit var editTextEmail: EditText
    private lateinit var editTextPassword: EditText
    private lateinit var editTextConfirmPassword: EditText
    private lateinit var buttonRegister: Button
    private lateinit var textViewLogin: TextView
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        // Инициализация FirebaseAuth
        firebaseAuth = FirebaseAuth.getInstance()

        // Инициализация полей ввода и кнопки
        editTextEmail = findViewById(R.id.editTextEmail)
        editTextPassword = findViewById(R.id.editTextPassword)
        editTextConfirmPassword = findViewById(R.id.editTextConfirmPassword)
        buttonRegister = findViewById(R.id.buttonRegister)
        textViewLogin = findViewById(R.id.textViewLogin) // Инициализация TextView для входа

        // Установка слушателя нажатия кнопки регистрации
        buttonRegister.setOnClickListener {
            registerUser()
        }

        // Обработчик нажатия на текст "Уже есть аккаунт? Войдите"
        textViewLogin.setOnClickListener {
            // Переход на экран входа
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun registerUser() {
        val email = editTextEmail.text.toString().trim()
        val password = editTextPassword.text.toString().trim()
        val confirmPassword = editTextConfirmPassword.text.toString().trim()

        // Проверка введенных данных
        when {
            email.isEmpty() -> {
                showToast("Введите Email")
            }
            password.isEmpty() -> {
                showToast("Введите пароль")
            }
            confirmPassword.isEmpty() -> {
                showToast("Подтвердите пароль")
            }
            password != confirmPassword -> {
                showToast("Пароли не совпадают")
            }
            else -> {
                // Регистрация пользователя в Firebase
                firebaseAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this) { task ->
                        if (task.isSuccessful) {
                            showToast("Регистрация успешна!")
                            // Здесь можно перейти на другой экран
                        } else {
                            showToast("Ошибка: ${task.exception?.message}")
                        }
                    }
            }
        }
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
