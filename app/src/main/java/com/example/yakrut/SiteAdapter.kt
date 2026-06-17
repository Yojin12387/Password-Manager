package com.example.yakrut

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class SiteAdapter(
    private val siteList: List<String>,
    private val onItemClick: (String) -> Unit,
    private val onEditClick: (String) -> Unit,
    private val onDeleteClick: (String) -> Unit
) : RecyclerView.Adapter<SiteAdapter.SiteViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SiteViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.site_item, parent, false)
        return SiteViewHolder(view)
    }

    override fun onBindViewHolder(holder: SiteViewHolder, position: Int) {
        val siteName = siteList[position]
        holder.siteName.text = siteName

        holder.itemView.setOnClickListener { onItemClick(siteName) }

        holder.menuButton.setOnClickListener { showPopupMenu(holder.menuButton, siteName) }
    }

    override fun getItemCount(): Int {
        return siteList.size
    }

    private fun showPopupMenu(view: View, siteName: String) {
        val popup = PopupMenu(view.context, view)
        popup.inflate(R.menu.menu_items) // Убедитесь, что файл menu_items.xml существует
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.edit -> {
                    onEditClick(siteName)
                    true
                }
                R.id.delete -> {
                    onDeleteClick(siteName) // Обработка удаления
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    class SiteViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val siteName: TextView = itemView.findViewById(R.id.site_name)
        val menuButton: ImageView = itemView.findViewById(R.id.menu_button) // Добавьте кнопку меню
    }
}



