package com.example.studentmanager

import android.content.Context

class StudentRepository(context: Context) {
    private val dbHelper = StudentDatabaseHelper(context)
    
    // lay tat ca sinh vien
    fun getAllStudents(): List<Student> {
        return dbHelper.getAllStudents()
    }
    
    // them sinh vien moi
    fun addStudent(student: Student): Boolean {
        // kiem tra mssv da ton tai chua
        if (dbHelper.isStudentExists(student.mssv)) {
            return false
        }
        return dbHelper.insertStudent(student)
    }
    
    // cap nhat thong tin sinh vien
    fun updateStudent(mssv: String, student: Student): Boolean {
        // kiem tra sinh vien co ton tai khong
        if (!dbHelper.isStudentExists(mssv)) {
            return false
        }
        return dbHelper.updateStudent(mssv, student)
    }
    
    // xoa sinh vien
    fun deleteStudent(mssv: String): Boolean {
        // kiem tra sinh vien co ton tai khong
        if (!dbHelper.isStudentExists(mssv)) {
            return false
        }
        return dbHelper.deleteStudent(mssv)
    }
    
    // lay sinh vien theo mssv
    fun getStudentByMssv(mssv: String): Student? {
        return dbHelper.getStudentByMssv(mssv)
    }
    
    // dong database khi khong su dung
    fun close() {
        dbHelper.close()
    }
}

