package com.example.filemanager

import android.graphics.BitmapFactory
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class ImageViewerActivity : AppCompatActivity() {
    
    private lateinit var fileNameTextView: TextView
    private lateinit var imageView: ImageView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_image_viewer)
        
        fileNameTextView = findViewById(R.id.fileNameTextView)
        imageView = findViewById(R.id.imageView)
        
        // lay duong dan file tu intent
        val filePath = intent.getStringExtra("file_path")
        
        if (filePath != null) {
            loadImage(filePath)
        } else {
            Toast.makeText(this, "khong tim thay file", Toast.LENGTH_SHORT).show()
            finish()
        }
        
        // enable back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
    
    private fun loadImage(filePath: String) {
        try {
            val file = File(filePath)
            
            if (!file.exists() || !file.isFile) {
                Toast.makeText(this, "file khong ton tai", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            
            fileNameTextView.text = file.name
            
            // doc va hien thi anh
            val bitmap = BitmapFactory.decodeFile(file.absolutePath)
            
            if (bitmap != null) {
                imageView.setImageBitmap(bitmap)
            } else {
                Toast.makeText(this, "khong the hien thi anh", Toast.LENGTH_SHORT).show()
            }
            
        } catch (e: Exception) {
            Toast.makeText(this, "loi hien thi anh: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

