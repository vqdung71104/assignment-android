package com.example.filemanager

import java.io.File

data class FileItem(
    val file: File,
    val name: String = file.name,
    val isDirectory: Boolean = file.isDirectory,
    val size: Long = if (file.isFile) file.length() else 0,
    val lastModified: Long = file.lastModified()
) {
    // lay extension cua file
    fun getExtension(): String {
        return if (isDirectory) "" else name.substringAfterLast('.', "")
    }
    
    // kiem tra co phai file anh khong
    fun isImage(): Boolean {
        val ext = getExtension().lowercase()
        return ext in listOf("jpg", "jpeg", "png", "bmp", "gif")
    }
    
    // kiem tra co phai file text khong
    fun isTextFile(): Boolean {
        val ext = getExtension().lowercase()
        return ext in listOf("txt", "text", "log")
    }
    
    // format kich thuoc file
    fun getFormattedSize(): String {
        if (isDirectory) return ""
        
        return when {
            size < 1024 -> "$size B"
            size < 1024 * 1024 -> "${size / 1024} KB"
            size < 1024 * 1024 * 1024 -> "${size / (1024 * 1024)} MB"
            else -> "${size / (1024 * 1024 * 1024)} GB"
        }
    }
}

