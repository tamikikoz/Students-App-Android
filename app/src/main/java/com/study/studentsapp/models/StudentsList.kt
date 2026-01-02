package com.study.studentsapp.models

class StudentsList private constructor() {

    val students = mutableListOf<Student>()

    init {
        for (i in 1..10) {
            val student = Student(
                name = "Student $i",
                id = "ID${1000 + i}",
                phone = "Phone $i",
                address = "Address $i",
                isChecked = false
            )
            students.add(student)
        }
    }
    companion object {
        val shared = StudentsList()
    }
}