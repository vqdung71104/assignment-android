package com.example.studentmanager

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class StudentViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = StudentRepository(application.applicationContext)
    private val _studentList = MutableLiveData<List<Student>>()
    val studentList: LiveData<List<Student>> = _studentList
    
    init {
        loadStudents()
    }
    
    private fun loadStudents() {
        _studentList.value = repository.getAllStudents()
    }
    
    fun addStudent(student: Student): Boolean {
        val result = repository.addStudent(student)
        if (result) {
            loadStudents()
        }
        return result
    }
    
    fun updateStudent(mssv: String, student: Student): Boolean {
        val result = repository.updateStudent(mssv, student)
        if (result) {
            loadStudents()
        }
        return result
    }
    
    fun deleteStudent(mssv: String): Boolean {
        val result = repository.deleteStudent(mssv)
        if (result) {
            loadStudents()
        }
        return result
    }
    
    fun getStudentByMssv(mssv: String): Student? {
        return repository.getStudentByMssv(mssv)
    }
    
    override fun onCleared() {
        super.onCleared()
        repository.close()
    }
}

