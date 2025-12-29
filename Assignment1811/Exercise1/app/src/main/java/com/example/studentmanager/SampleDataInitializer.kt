package com.example.studentmanager

import android.content.Context

object SampleDataInitializer {
    
    fun initializeSampleData(context: Context) {
        val repository = StudentRepository(context)
        
        // kiem tra neu da co du lieu thi khong them nua
        if (repository.getAllStudents().isNotEmpty()) {
            return
        }
        
        // them mot so sinh vien mau
        val sampleStudents = listOf(
            Student("SV001", "Nguyen Van A", "0901234567", "Ha Noi"),
            Student("SV002", "Tran Thi B", "0912345678", "Ho Chi Minh"),
            Student("SV003", "Le Van C", "0923456789", "Da Nang"),
            Student("SV004", "Pham Thi D", "0934567890", "Can Tho"),
            Student("SV005", "Hoang Van E", "0945678901", "Hai Phong")
        )
        
        sampleStudents.forEach { student ->
            repository.addStudent(student)
        }
        
        repository.close()
    }
}

