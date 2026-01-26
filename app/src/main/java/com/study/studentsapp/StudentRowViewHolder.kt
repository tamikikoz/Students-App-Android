package com.study.studentsapp

import android.content.Intent
import androidx.recyclerview.widget.RecyclerView
import com.study.studentsapp.databinding.StudentRowLayoutBinding
import com.study.studentsapp.models.Student
import com.study.studentsapp.utils.Constants

class StudentRowViewHolder(
    private val binding: StudentRowLayoutBinding
): RecyclerView.ViewHolder(binding.root) {
    private var student: Student? = null

    init {
        binding.checkbox.setOnClickListener { view ->
            (view?.tag as? Int)?.let { _ ->
                student?.isChecked = binding.checkbox.isChecked
            }
        }

//        binding.root.setOnClickListener {
//            val position = bindingAdapterPosition
//
//            if (position != RecyclerView.NO_POSITION) {
//                val context = binding.root.context
//                val intent = Intent(context, StudentDetailsActivity::class.java).apply {
//                    putExtra(Constants.STUDENT_POSITION, position)
//                }
//
//                context.startActivity(intent)
//            }
//        }
    }

    fun bind(student: Student, position: Int) {
        this.student = student
        binding.nameTextView.text = student.name
        binding.idTextView.text = student.id
        binding.checkbox.apply {
            isChecked = student.isChecked
            tag = position
        }
    }
}