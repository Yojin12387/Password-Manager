package com.example.yakrut

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.google.android.material.button.MaterialButton

class SiteListActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var siteAdapter: SiteAdapter
    private var siteList: MutableList<String> = mutableListOf()
    private lateinit var firestore: FirebaseFirestore
    private lateinit var auth: FirebaseAuth

    companion object {
        private const val ADD_SITE_REQUEST_CODE = 1
    }

    @SuppressLint("WrongViewCast")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_site_list)

        auth = FirebaseAuth.getInstance()
        firestore = Firebase.firestore

        val currentUser = auth.currentUser
        if (currentUser == null) {
            Toast.makeText(this, "Пользователь не аутентифицирован", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        recyclerView = findViewById(R.id.recyclerView)

        siteAdapter = SiteAdapter(siteList,
            onItemClick = { siteName ->
                val intent = Intent(this, EmailPasswordActivity::class.java)
                intent.putExtra("siteName", siteName)
                startActivity(intent)
            },
            onEditClick = { siteName ->
                // Логика редактирования сайта (если требуется)
            },
            onDeleteClick = { siteName ->
                deleteSite(siteName)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = siteAdapter

        loadUserSites()

        val buttonAddSite: MaterialButton = findViewById(R.id.buttonAddSite)
        buttonAddSite.setOnClickListener {
            val intent = Intent(this, AddSiteActivity::class.java)
            startActivityForResult(intent, ADD_SITE_REQUEST_CODE)
        }
    }

    private fun deleteSite(siteName: String) {
        val userId = auth.currentUser?.uid ?: return
        val credentialsRef = firestore.collection("users")
            .document(userId)
            .collection("sites")
            .document(siteName)
            .collection("credentials")

        credentialsRef.get()
            .addOnSuccessListener { querySnapshot ->
                for (document in querySnapshot.documents) {
                    document.reference.delete()
                }
                deleteSiteDocument(userId, siteName)
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка при получении паролей: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun deleteSiteDocument(userId: String, siteName: String) {
        firestore.collection("users")
            .document(userId)
            .collection("sites")
            .document(siteName)
            .delete()
            .addOnSuccessListener {
                val position = siteList.indexOf(siteName)
                if (position >= 0) {
                    siteList.removeAt(position)
                    siteAdapter.notifyItemRemoved(position)
                    Toast.makeText(this, "Сайт и все пароли удалены", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Ошибка при удалении сайта: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == ADD_SITE_REQUEST_CODE && resultCode == RESULT_OK) {
            data?.getStringExtra("SITE_NAME")?.let { siteName ->
                siteList.add(siteName)
                siteAdapter.notifyItemInserted(siteList.size - 1)
                Toast.makeText(this, "Сайт добавлен", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadUserSites() {
        Log.d("SiteListActivity", "Загрузка сайтов для пользователя")
        val userId = auth.currentUser!!.uid

        firestore.collection("users")
            .document(userId)
            .collection("sites")
            .get()
            .addOnSuccessListener { documents ->
                siteList.clear()
                for (document in documents) {
                    val siteName = document.getString("name")
                    siteName?.let {
                        siteList.add(it)
                        Log.d("SiteListActivity", "Загружен сайт: $it")
                    }
                }
                siteAdapter.notifyDataSetChanged()
                Log.d("SiteListActivity", "Загружено ${siteList.size} сайтов")
            }
            .addOnFailureListener { exception ->
                Log.e("SiteListActivity", "Ошибка загрузки данных: ${exception.message}")
                Toast.makeText(this, "Ошибка загрузки...", Toast.LENGTH_SHORT).show()
            }
    }
}
