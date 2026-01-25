package com.study.studentsapp.models

data class Student(
    val name: String,
    val id: String,
    val phone: String,
    var address: String,
    var isChecked: Boolean,
    var birthDate: String,
    var birthTime: String
)
