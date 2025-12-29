package com.example.studentmanager

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log

class StudentDatabaseHelper(context: Context) : 
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {
    
    companion object {
        private const val DATABASE_NAME = "student_manager.db"
        private const val DATABASE_VERSION = 1
        
        // ten bang va cac cot
        const val TABLE_STUDENTS = "students"
        const val COLUMN_MSSV = "mssv"
        const val COLUMN_HO_TEN = "ho_ten"
        const val COLUMN_SO_DIEN_THOAI = "so_dien_thoai"
        const val COLUMN_DIA_CHI = "dia_chi"
    }
    
    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = """
            CREATE TABLE $TABLE_STUDENTS (
                $COLUMN_MSSV TEXT PRIMARY KEY,
                $COLUMN_HO_TEN TEXT NOT NULL,
                $COLUMN_SO_DIEN_THOAI TEXT NOT NULL,
                $COLUMN_DIA_CHI TEXT NOT NULL
            )
        """.trimIndent()
        
        db?.execSQL(createTableQuery)
    }
    
    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        onCreate(db)
    }
    
    // them sinh vien moi
    fun insertStudent(student: Student): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MSSV, student.mssv)
            put(COLUMN_HO_TEN, student.hoTen)
            put(COLUMN_SO_DIEN_THOAI, student.soDienThoai)
            put(COLUMN_DIA_CHI, student.diaChi)
        }
        
        val result = db.insert(TABLE_STUDENTS, null, values)
        Log.d("StudentDB", "insert student ${student.mssv}: ${if(result != -1L) "success" else "failed"}")
        return result != -1L
    }
    
    // lay tat ca sinh vien
    fun getAllStudents(): List<Student> {
        val students = mutableListOf<Student>()
        val db = readableDatabase
        val cursor: Cursor? = db.query(
            TABLE_STUDENTS,
            null,
            null,
            null,
            null,
            null,
            null
        )
        
        cursor?.use {
            val mssvIndex = it.getColumnIndex(COLUMN_MSSV)
            val hoTenIndex = it.getColumnIndex(COLUMN_HO_TEN)
            val soDienThoaiIndex = it.getColumnIndex(COLUMN_SO_DIEN_THOAI)
            val diaChiIndex = it.getColumnIndex(COLUMN_DIA_CHI)
            
            while (it.moveToNext()) {
                val student = Student(
                    mssv = it.getString(mssvIndex),
                    hoTen = it.getString(hoTenIndex),
                    soDienThoai = it.getString(soDienThoaiIndex),
                    diaChi = it.getString(diaChiIndex)
                )
                students.add(student)
            }
        }
        
        return students
    }
    
    // lay sinh vien theo mssv
    fun getStudentByMssv(mssv: String): Student? {
        val db = readableDatabase
        val cursor: Cursor? = db.query(
            TABLE_STUDENTS,
            null,
            "$COLUMN_MSSV = ?",
            arrayOf(mssv),
            null,
            null,
            null
        )
        
        var student: Student? = null
        cursor?.use {
            if (it.moveToFirst()) {
                val mssvIndex = it.getColumnIndex(COLUMN_MSSV)
                val hoTenIndex = it.getColumnIndex(COLUMN_HO_TEN)
                val soDienThoaiIndex = it.getColumnIndex(COLUMN_SO_DIEN_THOAI)
                val diaChiIndex = it.getColumnIndex(COLUMN_DIA_CHI)
                
                student = Student(
                    mssv = it.getString(mssvIndex),
                    hoTen = it.getString(hoTenIndex),
                    soDienThoai = it.getString(soDienThoaiIndex),
                    diaChi = it.getString(diaChiIndex)
                )
            }
        }
        
        return student
    }
    
    // cap nhat thong tin sinh vien
    fun updateStudent(mssv: String, student: Student): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MSSV, student.mssv)
            put(COLUMN_HO_TEN, student.hoTen)
            put(COLUMN_SO_DIEN_THOAI, student.soDienThoai)
            put(COLUMN_DIA_CHI, student.diaChi)
        }
        
        val rowsAffected = db.update(
            TABLE_STUDENTS,
            values,
            "$COLUMN_MSSV = ?",
            arrayOf(mssv)
        )
        
        Log.d("StudentDB", "update student $mssv: ${if(rowsAffected > 0) "success" else "failed"}")
        return rowsAffected > 0
    }
    
    // xoa sinh vien
    fun deleteStudent(mssv: String): Boolean {
        val db = writableDatabase
        val rowsDeleted = db.delete(
            TABLE_STUDENTS,
            "$COLUMN_MSSV = ?",
            arrayOf(mssv)
        )
        
        Log.d("StudentDB", "delete student $mssv: ${if(rowsDeleted > 0) "success" else "failed"}")
        return rowsDeleted > 0
    }
    
    // kiem tra sinh vien co ton tai khong
    fun isStudentExists(mssv: String): Boolean {
        val db = readableDatabase
        val cursor: Cursor? = db.query(
            TABLE_STUDENTS,
            arrayOf(COLUMN_MSSV),
            "$COLUMN_MSSV = ?",
            arrayOf(mssv),
            null,
            null,
            null
        )
        
        val exists = cursor?.count ?: 0 > 0
        cursor?.close()
        return exists
    }
}

