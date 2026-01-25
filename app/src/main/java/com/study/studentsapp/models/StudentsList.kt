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
                isChecked = false,
                birthDate = "06/11/2003",
                birthTime = "12:00"
            )
            students.add(student)
        }
    }
    companion object {
        val shared = StudentsList()
    }
}