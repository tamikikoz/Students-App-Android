package com.study.studentsapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.study.studentsapp.databinding.FragmentEditStudentBinding
import com.study.studentsapp.models.Student
import com.study.studentsapp.models.StudentsList
import com.study.studentsapp.models.getValueByLabel
import com.study.studentsapp.utils.Constants
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class EditStudentFragment : Fragment(), DatePickerFragment.OnDateSelectedListener,
    TimePickerFragment.OnTimeSelectedListener {

    private var binding: FragmentEditStudentBinding? = null
    private val inputs = mutableMapOf<String, EditText>()
    private val calendar = Calendar.getInstance()
    private var student: Student? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentEditStudentBinding.inflate(layoutInflater, container, false)

        val studentId = arguments?.getString("studentId")
        student = StudentsList.shared.students.find { it.id == studentId }

        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val fieldsContainer = binding?.fieldsContainer
        val inflater = LayoutInflater.from(requireContext())

        Constants.LABELS.forEach { label ->
            val item = inflater.inflate(R.layout.item_field, fieldsContainer, false)
            val labelView = item.findViewById<TextView>(R.id.field_label)
            val inputView = item.findViewById<EditText>(R.id.field_input)

            labelView.text = label
            inputView.setText(student?.getValueByLabel(label))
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

        binding?.deleteStudentButton?.setOnClickListener { view ->
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Are you sure you want to delete this student?")
                .setPositiveButton("Delete") { dialog, _ ->
                    dialog.dismiss()
                    StudentsList.shared.students.remove(student)

                    view.findNavController().navigate(R.id.studentsListFragment)
                }.setNegativeButton("Cancel") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }

        binding?.saveStudentButton?.setOnClickListener { view ->
            val data = Constants.LABELS.associateWith { label ->
                inputs[label]?.text?.toString().orEmpty().trim()
            }

            val isChecked = binding?.checkbox?.isChecked ?: false

            if (data.values.all { it.isNotEmpty() }) {
                val newValues = Student(
                    name = data.getValue("Name"),
                    id = data.getValue("Id"),
                    phone = data.getValue("Phone"),
                    address = data.getValue("Address"),
                    isChecked = isChecked,
                    birthDate = data.getValue("Birth Date"),
                    birthTime = data.getValue("Birth Time")
                )
                val currPosition = StudentsList.shared.students.indexOf(student)
                StudentsList.shared.students.set(currPosition, newValues)

                inputs.values.forEach { it.text?.clear() }
                binding?.checkbox?.isChecked = false

                MaterialAlertDialogBuilder(requireContext())
                    .setTitle("Success")
                    .setMessage("Student edited successfully!")
                    .setPositiveButton("OK") { dialog, _ ->
                        dialog.dismiss()
                        view.findNavController().navigate(R.id.studentsListFragment)
                    }
                    .show()
            } else {
                var firstEmpty: EditText? = null
                Constants.LABELS.forEach { label ->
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
