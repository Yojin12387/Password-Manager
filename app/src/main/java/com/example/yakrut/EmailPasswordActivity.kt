package com.example.yakrut

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.material.button.MaterialButton

class EmailPasswordActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var emailPasswordAdapter: EmailPasswordAdapter
    private lateinit var emailPasswordList: MutableList<EmailPassword>
    private lateinit var db: FirebaseFirestore
    private lateinit var auth: FirebaseAuth
    private lateinit var siteName: String

    companion object {
        private const val REQUEST_CODE_ADD_EMAIL_PASSWORD = 1
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_email_password)

        db = FirebaseFirestore.getInstance()
        auth = FirebaseAuth.getInstance()

        siteName = intent.getStringExtra("siteName") ?: ""
        Log.d("EmailPasswordActivity", "Полученное название сайта: $siteName")

        if (siteName.isEmpty()) {
            Log.e("EmailPasswordActivity", "siteName не передан! Завершение активности.")
            Toast.makeText(this, "Ошибка: название сайта не передано.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        emailPasswordList = mutableListOf()
        emailPasswordAdapter = EmailPasswordAdapter(emailPasswordList, db, this, siteName) // Передаем siteName

        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = emailPasswordAdapter

        val buttonAddEmail: MaterialButton = findViewById(R.id.buttonAddEmail)
        buttonAddEmail.setOnClickListener {
            val intent = Intent(this, AddEmailPasswordActivity::class.java)
            intent.putExtra("siteName", siteName)
            startActivityForResult(intent, REQUEST_CODE_ADD_EMAIL_PASSWORD)
        }

        fetchEmailPasswords()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val buttonBack: ImageButton = findViewById(R.id.buttonBack)
        buttonBack.setOnClickListener {
            finish()
        }
    }

    private fun fetchEmailPasswords() {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            Log.d("EmailPasswordActivity", "Пользователь авторизован: ${currentUser.email}")

            db.collection("users")
                .document(currentUser.uid)
                .collection("sites")
                .document(siteName)
                .collection("credentials")
                .get()
                .addOnSuccessListener { documents ->
                    if (documents.isEmpty) {
                        Log.w("EmailPasswordActivity", "Нет учетных записей для сайта: $siteName")
                        Toast.makeText(this, "Нет учетных записей для сайта: $siteName", Toast.LENGTH_SHORT).show()
                    } else {
                        emailPasswordList.clear()
                        for (document in documents) {
                            val email = document.getString("email") ?: ""
                            val password = document.getString("password") ?: ""
                            val documentId = document.id
                            emailPasswordList.add(EmailPassword(email, password, documentId))
                        }
                        emailPasswordAdapter.notifyDataSetChanged()
                        Log.d("EmailPasswordActivity", "Загружено ${emailPasswordList.size} учетных записей")
                    }
                }
                .addOnFailureListener { e ->
                    e.printStackTrace()
                    Log.e("EmailPasswordActivity", "Ошибка загрузки данных: ${e.message}")
                }
        } else {
            Log.w("EmailPasswordActivity", "Пользователь не авторизован")
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_ADD_EMAIL_PASSWORD && resultCode == RESULT_OK) {
            fetchEmailPasswords()
        }
    }
}
