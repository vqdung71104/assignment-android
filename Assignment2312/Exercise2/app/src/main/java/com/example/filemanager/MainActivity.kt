package com.example.filemanager

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.io.File

class MainActivity : AppCompatActivity() {
    
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: FileAdapter
    private lateinit var currentPathTextView: TextView
    private lateinit var emptyTextView: TextView
    
    private var currentDirectory: File = Environment.getExternalStorageDirectory()
    private var fileItems = mutableListOf<FileItem>()
    
    // launcher cho permission
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.entries.all { it.value }
        if (granted) {
            loadFiles()
        } else {
            Toast.makeText(this, "can quyen truy cap de su dung", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        currentPathTextView = findViewById(R.id.currentPathTextView)
        emptyTextView = findViewById(R.id.emptyTextView)
        recyclerView = findViewById(R.id.recyclerView)
        
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.setHasFixedSize(false)
        recyclerView.isNestedScrollingEnabled = true
        adapter = FileAdapter(fileItems) { item ->
            onItemClick(item)
        }
        recyclerView.adapter = adapter
        
        // kiem tra va yeu cau permission
        checkPermissions()
    }
    
    private fun checkPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // android 11 tro len
            if (Environment.isExternalStorageManager()) {
                loadFiles()
            } else {
                // yeu cau MANAGE_EXTERNAL_STORAGE permission
                try {
                    val intent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
                    startActivity(intent)
                    Toast.makeText(this, "vui long cap quyen quan ly file", Toast.LENGTH_LONG).show()
                } catch (e: Exception) {
                    requestLegacyPermissions()
                }
            }
        } else {
            // android 10 tro xuong
            requestLegacyPermissions()
        }
    }
    
    private fun requestLegacyPermissions() {
        val permissions = arrayOf(
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        )
        
        val needRequest = permissions.any {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        
        if (needRequest) {
            requestPermissionLauncher.launch(permissions)
        } else {
            loadFiles()
        }
    }
    
    override fun onResume() {
        super.onResume()
        // tai lai file khi quay lai tu settings
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (Environment.isExternalStorageManager()) {
                loadFiles()
            }
        }
    }
    
    private fun loadFiles() {
        fileItems.clear()
        
        try {
            // nut quay lai (..) neu khong phai root
            val parent = currentDirectory.parentFile
            if (parent != null && parent.canRead()) {
                fileItems.add(FileItem(parent, "..", true, 0, 0))
            }
            
            val files = currentDirectory.listFiles()
            
            if (files == null || files.isEmpty()) {
                // neu chi co nut .. thi van hien thi recyclerview
                if (fileItems.isEmpty()) {
                    emptyTextView.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    emptyTextView.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                }
            } else {
                emptyTextView.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                
                // sap xep: thu muc truoc, sau do file, theo ten
                val sortedFiles = files.sortedWith(
                    compareBy<File> { !it.isDirectory }
                        .thenBy { it.name.lowercase() }
                )
                
                sortedFiles.forEach { file ->
                    fileItems.add(FileItem(file))
                }
            }
            
            adapter.updateItems(fileItems)
            currentPathTextView.text = currentDirectory.absolutePath
            
        } catch (e: Exception) {
            Toast.makeText(this, "loi doc thu muc: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun onItemClick(item: FileItem) {
        if (item.isDirectory) {
            // kiem tra neu la nut quay lai (..)
            if (item.name == "..") {
                val parent = currentDirectory.parentFile
                if (parent != null && parent.canRead()) {
                    currentDirectory = parent
                    loadFiles()
                }
            } else {
                // mo thu muc
                currentDirectory = item.file
                loadFiles()
            }
        } else {
            // mo file
            when {
                item.isTextFile() -> openTextFile(item)
                item.isImage() -> openImageFile(item)
                else -> {
                    Toast.makeText(this, "khong ho tro dinh dang file nay", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    
    private fun openTextFile(item: FileItem) {
        val intent = Intent(this, TextViewerActivity::class.java)
        intent.putExtra("file_path", item.file.absolutePath)
        startActivity(intent)
    }
    
    private fun openImageFile(item: FileItem) {
        val intent = Intent(this, ImageViewerActivity::class.java)
        intent.putExtra("file_path", item.file.absolutePath)
        startActivity(intent)
    }
    
    override fun onBackPressed() {
        val parent = currentDirectory.parentFile
        if (parent != null && parent.canRead()) {
            currentDirectory = parent
            loadFiles()
        } else {
            super.onBackPressed()
        }
    }
    
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }
    
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_create_folder -> {
                showCreateFolderDialog()
                true
            }
            R.id.menu_create_file -> {
                showCreateFileDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
    
    private fun showCreateFolderDialog() {
        val input = EditText(this)
        input.hint = "ten thu muc"
        
        AlertDialog.Builder(this)
            .setTitle("tao thu muc moi")
            .setView(input)
            .setPositiveButton("tao") { _, _ ->
                val folderName = input.text.toString().trim()
                if (folderName.isNotEmpty()) {
                    createFolder(folderName)
                } else {
                    Toast.makeText(this, "vui long nhap ten thu muc", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("huy", null)
            .show()
    }
    
    private fun createFolder(name: String) {
        try {
            val newFolder = File(currentDirectory, name)
            if (newFolder.exists()) {
                Toast.makeText(this, "thu muc da ton tai", Toast.LENGTH_SHORT).show()
            } else {
                if (newFolder.mkdir()) {
                    Toast.makeText(this, "tao thu muc thanh cong", Toast.LENGTH_SHORT).show()
                    loadFiles()
                } else {
                    Toast.makeText(this, "tao thu muc that bai", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "loi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showCreateFileDialog() {
        val input = EditText(this)
        input.hint = "ten file (vd: test.txt)"
        
        AlertDialog.Builder(this)
            .setTitle("tao file van ban moi")
            .setView(input)
            .setPositiveButton("tao") { _, _ ->
                val fileName = input.text.toString().trim()
                if (fileName.isNotEmpty()) {
                    createFile(fileName)
                } else {
                    Toast.makeText(this, "vui long nhap ten file", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("huy", null)
            .show()
    }
    
    private fun createFile(name: String) {
        try {
            val newFile = File(currentDirectory, name)
            if (newFile.exists()) {
                Toast.makeText(this, "file da ton tai", Toast.LENGTH_SHORT).show()
            } else {
                if (newFile.createNewFile()) {
                    Toast.makeText(this, "tao file thanh cong", Toast.LENGTH_SHORT).show()
                    loadFiles()
                } else {
                    Toast.makeText(this, "tao file that bai", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "loi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    override fun onContextItemSelected(item: MenuItem): Boolean {
        val selectedItem = adapter.getSelectedItem() ?: return super.onContextItemSelected(item)
        
        return when (item.itemId) {
            FileAdapter.CONTEXT_RENAME -> {
                showRenameDialog(selectedItem)
                true
            }
            FileAdapter.CONTEXT_DELETE -> {
                showDeleteConfirmDialog(selectedItem)
                true
            }
            FileAdapter.CONTEXT_COPY -> {
                showCopyDialog(selectedItem)
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }
    
    private fun showRenameDialog(item: FileItem) {
        val input = EditText(this)
        input.setText(item.name)
        input.selectAll()
        
        AlertDialog.Builder(this)
            .setTitle("doi ten")
            .setView(input)
            .setPositiveButton("doi ten") { _, _ ->
                val newName = input.text.toString().trim()
                if (newName.isNotEmpty()) {
                    renameFile(item, newName)
                } else {
                    Toast.makeText(this, "vui long nhap ten moi", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("huy", null)
            .show()
    }
    
    private fun renameFile(item: FileItem, newName: String) {
        try {
            val newFile = File(currentDirectory, newName)
            if (newFile.exists()) {
                Toast.makeText(this, "ten da ton tai", Toast.LENGTH_SHORT).show()
            } else {
                if (item.file.renameTo(newFile)) {
                    Toast.makeText(this, "doi ten thanh cong", Toast.LENGTH_SHORT).show()
                    loadFiles()
                } else {
                    Toast.makeText(this, "doi ten that bai", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Toast.makeText(this, "loi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showDeleteConfirmDialog(item: FileItem) {
        val message = if (item.isDirectory) {
            "ban co chac muon xoa thu muc '${item.name}'?"
        } else {
            "ban co chac muon xoa file '${item.name}'?"
        }
        
        AlertDialog.Builder(this)
            .setTitle("xac nhan xoa")
            .setMessage(message)
            .setPositiveButton("xoa") { _, _ ->
                deleteFile(item)
            }
            .setNegativeButton("huy", null)
            .show()
    }
    
    private fun deleteFile(item: FileItem) {
        try {
            val deleted = if (item.isDirectory) {
                item.file.deleteRecursively()
            } else {
                item.file.delete()
            }
            
            if (deleted) {
                Toast.makeText(this, "xoa thanh cong", Toast.LENGTH_SHORT).show()
                loadFiles()
            } else {
                Toast.makeText(this, "xoa that bai", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, "loi: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
    
    private fun showCopyDialog(item: FileItem) {
        // lay danh sach cac thu muc
        val directories = fileItems.filter { it.isDirectory }
        
        if (directories.isEmpty()) {
            Toast.makeText(this, "khong co thu muc de sao chep", Toast.LENGTH_SHORT).show()
            return
        }
        
        val dirNames = directories.map { it.name }.toTypedArray()
        
        AlertDialog.Builder(this)
            .setTitle("sao chep den thu muc")
            .setItems(dirNames) { _, which ->
                val targetDir = directories[which].file
                copyFile(item, targetDir)
            }
            .setNegativeButton("huy", null)
            .show()
    }
    
    private fun copyFile(item: FileItem, targetDir: File) {
        try {
            val targetFile = File(targetDir, item.name)
            
            if (targetFile.exists()) {
                Toast.makeText(this, "file da ton tai trong thu muc dich", Toast.LENGTH_SHORT).show()
                return
            }
            
            item.file.copyTo(targetFile, overwrite = false)
            Toast.makeText(this, "sao chep thanh cong", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            Toast.makeText(this, "loi sao chep: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

