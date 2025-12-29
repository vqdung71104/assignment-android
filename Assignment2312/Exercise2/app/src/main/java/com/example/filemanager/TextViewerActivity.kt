package com.example.filemanager

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class TextViewerActivity : AppCompatActivity() {
    
    private lateinit var fileNameTextView: TextView
    private lateinit var contentTextView: TextView
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_text_viewer)
        
        fileNameTextView = findViewById(R.id.fileNameTextView)
        contentTextView = findViewById(R.id.contentTextView)
        
        // lay duong dan file tu intent
        val filePath = intent.getStringExtra("file_path")
        
        if (filePath != null) {
            loadTextFile(filePath)
        } else {
            Toast.makeText(this, "khong tim thay file", Toast.LENGTH_SHORT).show()
            finish()
        }
        
        // enable back button
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
    
    private fun loadTextFile(filePath: String) {
        try {
            val file = File(filePath)
            
            if (!file.exists() || !file.isFile) {
                Toast.makeText(this, "file khong ton tai", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
            
            fileNameTextView.text = file.name
            
            // doc noi dung file
            val content = file.readText()
            contentTextView.text = content
            
        } catch (e: Exception) {
            Toast.makeText(this, "loi doc file: ${e.message}", Toast.LENGTH_SHORT).show()
            contentTextView.text = "khong the doc file"
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

