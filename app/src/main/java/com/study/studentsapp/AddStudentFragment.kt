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
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.collections.set
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class AddStudentFragment : Fragment(), DatePickerFragment.OnDateSelectedListener, TimePickerFragment.OnTimeSelectedListener {

    private var binding: FragmentAddStudentBinding? = null
    private val labels = listOf("Name", "Id", "Phone", "Address", "Birth Date", "Birth Time")
    private val inputs = mutableMapOf<String, EditText>()
    private val calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentAddStudentBinding.inflate(layoutInflater, container, false)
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

            when (label) {
                "Birth Date" -> {
                    inputView.isFocusable = false
                    inputView.isClickable = true
                    inputView.setOnClickListener { showDatePickerDialog() }
                }
                "Birth Time" -> {
                    inputView.isFocusable = false
                    inputView.isClickable = true
                    inputView.setOnClickListener { showTimePickerDialog() }
                }
            }
            fieldsContainer?.addView(item)
        }

        setupView()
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
                    isChecked = isChecked,
                    birthDate = data.getValue("Birth Date"),
                    birthTime = data.getValue("Birth Time")
                )
                StudentsList.shared.students.add(student)

                inputs.values.forEach { it.text?.clear() }
                binding?.checkbox?.isChecked = false

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Success")
                    .setMessage("Student added successfully!")
                    .setPositiveButton("OK") { dialog, _ ->
                        dialog.dismiss()
                        view.findNavController().popBackStack()
                    }
                    .show()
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

    private fun showDatePickerDialog() {
        DatePickerFragment().showMaterialDatePicker(this)
    }

    private fun showTimePickerDialog() {
        TimePickerFragment().showMaterialTimePicker(this)
    }

    override fun onDateSelected(year: Int, month: Int, day: Int) {
        calendar.set(Calendar.YEAR, year)
        calendar.set(Calendar.MONTH, month)
        calendar.set(Calendar.DAY_OF_MONTH, day)
        updateBirthDateInView()
    }

    override fun onTimeSelected(hourOfDay: Int, minute: Int) {
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
        calendar.set(Calendar.MINUTE, minute)
        updateBirthTimeInView()
    }

    private fun updateBirthDateInView() {
        val myFormat = "dd/MM/yyyy"
        val sdf = SimpleDateFormat(myFormat, Locale.US)
        inputs["Birth Date"]?.setText(sdf.format(calendar.time))
    }

    private fun updateBirthTimeInView() {
        val myFormat = "hh:mm a"
        val sdf = SimpleDateFormat(myFormat, Locale.US)
        inputs["Birth Time"]?.setText(sdf.format(calendar.time))
    }
}
