package com.study.studentsapp.models

data class Student(
    val name: String,
    val id: String,
    val phone: String,
    var address: String,
    var isChecked: Boolean,
)

fun Student.getValueByLabel(label: String): String = when (label) {
    "Name" -> this.name
    "Id" -> this.id
    "Phone" -> this.phone
    "Address" -> this.address
    else -> ""
}