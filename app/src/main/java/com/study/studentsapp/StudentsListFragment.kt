package com.study.studentsapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.study.studentsapp.databinding.FragmentStudentsListBinding
import com.study.studentsapp.models.StudentsList

class StudentsListFragment : Fragment() {
    private var binding: FragmentStudentsListBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentStudentsListBinding.inflate(layoutInflater, container, false)

        setupRecyclerView()
        return binding?.root
    }

    private fun setupRecyclerView() {
        val layout = LinearLayoutManager(context)
        binding?.recyclerView?.layoutManager = layout
        binding?.recyclerView?.setHasFixedSize(true)
        binding?.recyclerView?.addDefaultDivider()

        val adapter = StudentsAdapter(StudentsList.shared.students)
        binding?.recyclerView?.adapter = adapter
    }
}