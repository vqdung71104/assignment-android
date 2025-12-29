package com.example.studentmanager

import android.content.Context
import android.util.Log

object DatabaseTestHelper {
    private const val TAG = "DatabaseTest"
    
    // test kiem tra so luong ban ghi trong database
    fun testDatabaseCount(context: Context) {
        val repository = StudentRepository(context)
        val students = repository.getAllStudents()
        Log.d(TAG, "=== DATABASE TEST ===")
        Log.d(TAG, "tong so sinh vien trong database: ${students.size}")
        
        students.forEachIndexed { index, student ->
            Log.d(TAG, "[$index] mssv: ${student.mssv}, ten: ${student.hoTen}")
        }
        Log.d(TAG, "=== END TEST ===")
        repository.close()
    }
    
    // test them sinh vien
    fun testAddStudent(context: Context, student: Student): Boolean {
        val repository = StudentRepository(context)
        val result = repository.addStudent(student)
        Log.d(TAG, "them sinh vien ${student.mssv}: ${if(result) "thanh cong" else "that bai"}")
        repository.close()
        return result
    }
    
    // test xoa sinh vien
    fun testDeleteStudent(context: Context, mssv: String): Boolean {
        val repository = StudentRepository(context)
        val result = repository.deleteStudent(mssv)
        Log.d(TAG, "xoa sinh vien $mssv: ${if(result) "thanh cong" else "that bai"}")
        repository.close()
        return result
    }
    
    // test cap nhat sinh vien
    fun testUpdateStudent(context: Context, mssv: String, student: Student): Boolean {
        val repository = StudentRepository(context)
        val result = repository.updateStudent(mssv, student)
        Log.d(TAG, "cap nhat sinh vien $mssv: ${if(result) "thanh cong" else "that bai"}")
        repository.close()
        return result
    }
    
    // test tim sinh vien
    fun testFindStudent(context: Context, mssv: String): Student? {
        val repository = StudentRepository(context)
        val student = repository.getStudentByMssv(mssv)
        if (student != null) {
            Log.d(TAG, "tim thay sinh vien: ${student.mssv} - ${student.hoTen}")
        } else {
            Log.d(TAG, "khong tim thay sinh vien voi mssv: $mssv")
        }
        repository.close()
        return student
    }
    
    // kiem tra database path
    fun getDatabasePath(context: Context): String {
        return context.getDatabasePath("student_manager.db").absolutePath
    }
    
    // in thong tin chi tiet tat ca sinh vien
    fun printAllStudentsDetail(context: Context) {
        val repository = StudentRepository(context)
        val students = repository.getAllStudents()
        
        Log.d(TAG, "========================================")
        Log.d(TAG, "DATABASE PATH: ${getDatabasePath(context)}")
        Log.d(TAG, "TONG SO SINH VIEN: ${students.size}")
        Log.d(TAG, "========================================")
        
        students.forEach { student ->
            Log.d(TAG, "mssv: ${student.mssv}")
            Log.d(TAG, "  - ho ten: ${student.hoTen}")
            Log.d(TAG, "  - sdt: ${student.soDienThoai}")
            Log.d(TAG, "  - dia chi: ${student.diaChi}")
            Log.d(TAG, "----------------------------------------")
        }
        
        repository.close()
    }
}

