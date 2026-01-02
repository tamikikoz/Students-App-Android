package com.study.studentsapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import com.study.studentsapp.databinding.FragmentAddStudentBinding
import androidx.navigation.findNavController
import com.study.studentsapp.models.Student
import com.study.studentsapp.models.StudentsList
import kotlin.collections.set

class AddStudentFragment : Fragment() {

    private var binding: FragmentAddStudentBinding? = null
    private val labels = listOf("Name", "Id", "Phone", "Address")
    private val inputs = mutableMapOf<String, EditText>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddStudentBinding.inflate(layoutInflater, container, false)
        setupView()

        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val fieldsContainer = binding?.fieldsContainer
        val inflater = LayoutInflater.from(requireContext())

        labels.forEach { label ->
            val item = inflater.inflate(R.layout.item_field, fieldsContainer, false)
            val labelView = item.findViewById<TextView>(R.id.field_label)
            val inputView = item.findViewById<EditText>(R.id.field_input)

            labelView.text = label
            inputs[label] = inputView
            fieldsContainer?.addView(item)
        }
    }

    private fun setupView() {
        binding?.cancelButton?.setOnClickListener {
            it.findNavController().popBackStack()
        }

        binding?.saveStudentButton?.setOnClickListener { view ->
            val data = labels.associateWith { label ->
                inputs[label]?.text?.toString().orEmpty().trim()
            }

            val isChecked = binding?.checkbox?.isChecked ?: false

            if (data.values.all { it.isNotEmpty() }) {
                val student = Student(
                    name = data.getValue("Name"),
                    id = data.getValue("Id"),
                    phone = data.getValue("Phone"),
                    address = data.getValue("Address"),
                    isChecked = isChecked
                )
                StudentsList.shared.students.add(student)

                inputs.values.forEach { it.text?.clear() }
                binding?.checkbox?.isChecked = false

                view.findNavController().popBackStack()
            } else {
                var firstEmpty: EditText? = null
                labels.forEach { label ->
                    val value = data[label].orEmpty()
                    val input = inputs[label]
                    if (value.isEmpty()) {
                        input?.error = getString(R.string.error_required)
                        if (firstEmpty == null) firstEmpty = input
                    } else {
                        input?.error = null
                    }
                }
                firstEmpty?.requestFocus()
            }
        }
    }
}