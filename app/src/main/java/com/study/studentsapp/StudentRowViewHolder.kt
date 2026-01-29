package com.study.studentsapp

import android.os.Bundle
import androidx.navigation.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.study.studentsapp.databinding.StudentRowLayoutBinding
import com.study.studentsapp.models.Student

class StudentRowViewHolder(
    private val binding: StudentRowLayoutBinding
) : RecyclerView.ViewHolder(binding.root) {
    private var student: Student? = null

    init {
        binding.checkbox.setOnClickListener { view ->
            (view?.tag as? Int)?.let { _ ->
                student?.isChecked = binding.checkbox.isChecked
            }
        }

        binding.root.setOnClickListener { view ->
            val currentId = student?.id

            if (currentId != null) {
                val bundle = Bundle().apply {
                    putString("studentId", currentId)
                }

                view.findNavController().navigate(
                    R.id.action_studentsListFragment_to_studentDetailsFragment,
                    bundle
                )
            }
        }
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