package com.example.filemanager

import android.view.ContextMenu
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class FileAdapter(
    private var items: List<FileItem>,
    private val onItemClick: (FileItem) -> Unit
) : RecyclerView.Adapter<FileAdapter.FileViewHolder>() {
    
    private var selectedPosition = -1
    
    inner class FileViewHolder(view: View) : RecyclerView.ViewHolder(view), View.OnCreateContextMenuListener {
        val iconImageView: ImageView = view.findViewById(R.id.iconImageView)
        val nameTextView: TextView = view.findViewById(R.id.nameTextView)
        val infoTextView: TextView = view.findViewById(R.id.infoTextView)
        
        init {
            view.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    onItemClick(items[position])
                }
            }
            
            view.setOnCreateContextMenuListener(this)
            
            view.setOnLongClickListener {
                selectedPosition = adapterPosition
                false
            }
        }
        
        override fun onCreateContextMenu(
            menu: ContextMenu?,
            v: View?,
            menuInfo: ContextMenu.ContextMenuInfo?
        ) {
            if (adapterPosition != RecyclerView.NO_POSITION) {
                val item = items[adapterPosition]
                
                // khong hien thi context menu cho nut quay lai (..)
                if (item.name == "..") {
                    return
                }
                
                if (item.isDirectory) {
                    menu?.setHeaderTitle(item.name)
                    menu?.add(0, CONTEXT_RENAME, 0, "doi ten")
                    menu?.add(0, CONTEXT_DELETE, 1, "xoa")
                } else {
                    menu?.setHeaderTitle(item.name)
                    menu?.add(0, CONTEXT_RENAME, 0, "doi ten")
                    menu?.add(0, CONTEXT_DELETE, 1, "xoa")
                    menu?.add(0, CONTEXT_COPY, 2, "sao chep")
                }
            }
        }
    }
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FileViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_file, parent, false)
        return FileViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: FileViewHolder, position: Int) {
        val item = items[position]
        
        holder.nameTextView.text = item.name
        
        // set icon dua vao loai file
        when {
            item.name == ".." -> {
                holder.iconImageView.setImageResource(R.drawable.ic_back)
                holder.infoTextView.text = "quay lai thu muc cha"
            }
            item.isDirectory -> {
                holder.iconImageView.setImageResource(R.drawable.ic_folder)
                holder.infoTextView.text = "thu muc"
            }
            item.isImage() -> {
                holder.iconImageView.setImageResource(R.drawable.ic_image)
                holder.infoTextView.text = item.getFormattedSize()
            }
            item.isTextFile() -> {
                holder.iconImageView.setImageResource(R.drawable.ic_text)
                holder.infoTextView.text = item.getFormattedSize()
            }
            else -> {
                holder.iconImageView.setImageResource(R.drawable.ic_file)
                holder.infoTextView.text = item.getFormattedSize()
            }
        }
    }
    
    override fun getItemCount() = items.size
    
    fun updateItems(newItems: List<FileItem>) {
        items = newItems
        notifyDataSetChanged()
    }
    
    fun getSelectedItem(): FileItem? {
        return if (selectedPosition >= 0 && selectedPosition < items.size) {
            items[selectedPosition]
        } else null
    }
    
    companion object {
        const val CONTEXT_RENAME = 1
        const val CONTEXT_DELETE = 2
        const val CONTEXT_COPY = 3
    }
}

