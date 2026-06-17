package com.example.yakrut

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class EmailPassword(
    val email: String,
    val password: String,
    val documentId: String // ID документа для удаления
)

class EmailPasswordAdapter(
    private val emailPasswordList: MutableList<EmailPassword>,
    private val db: FirebaseFirestore,
    private val context: EmailPasswordActivity,
    private val siteName: String // Добавляем siteName в параметры
) : RecyclerView.Adapter<EmailPasswordAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_email_password, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val emailPassword = emailPasswordList[position]
        holder.emailTextView.text = emailPassword.email
        holder.passwordTextView.text = emailPassword.password

        holder.menuButton.setOnClickListener { view ->
            showPopupMenu(view, emailPassword)
        }
    }

    override fun getItemCount(): Int {
        return emailPasswordList.size
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val emailTextView: TextView = itemView.findViewById(R.id.email)
        val passwordTextView: TextView = itemView.findViewById(R.id.password)
        val menuButton: ImageView = itemView.findViewById(R.id.menu_button)
    }

    private fun showPopupMenu(view: View, emailPassword: EmailPassword) {
        val popup = PopupMenu(context, view)
        popup.menuInflater.inflate(R.menu.menu_options, popup.menu)

        popup.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.edit -> {
                    // Логика редактирования (можно добавить)
                    true
                }
                R.id.delete -> {
                    deleteEmailPassword(emailPassword.documentId)
                    true
                }
                else -> false
            }
        }

        popup.show()
    }

    private fun deleteEmailPassword(documentId: String) {
        val userId = FirebaseAuth.getInstance().currentUser!!.uid
        db.collection("users")
            .document(userId)
            .collection("sites")
            .document(siteName) // Используем переданное название сайта
            .collection("credentials")
            .document(documentId)
            .delete()
            .addOnSuccessListener {
                Toast.makeText(context, "Учетные данные удалены", Toast.LENGTH_SHORT).show()
                emailPasswordList.removeIf { it.documentId == documentId }
                notifyDataSetChanged() // Обновляем список
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Ошибка удаления: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}
