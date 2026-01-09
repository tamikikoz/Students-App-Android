package com.study.studentsapp

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.findNavController
import com.study.studentsapp.databinding.ActivityAddStudentBinding
import com.study.studentsapp.models.Student
import com.study.studentsapp.models.StudentsList

class AddStudentActivity : AppCompatActivity() {
    private var binding: ActivityAddStudentBinding? = null
    private val labels = listOf("Name", "Id", "Phone", "Address")
    private val inputs = mutableMapOf<String, EditText>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityAddStudentBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        setupView()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupView() {
        val fieldsContainer = binding?.fieldsContainer
        val inflater = layoutInflater

        labels.forEach { label ->
            val item = inflater.inflate(R.layout.form_item_field, fieldsContainer, false)
            val labelView = item.findViewById<TextView>(R.id.field_label)
            val inputView = item.findViewById<EditText>(R.id.field_input)

            labelView.text = label
            inputs[label] = inputView
            fieldsContainer?.addView(item)
        }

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

                val nav = view.findNavController()
                val startDestinationId = nav.currentDestination?.id
                val listener = object : NavController.OnDestinationChangedListener {
                    override fun onDestinationChanged(controller: NavController, destination: NavDestination, arguments: Bundle?) {
                        if (destination.id != startDestinationId) {
                            inputs.values.forEach { it.text?.clear() }
                            binding?.checkbox?.isChecked = false
                            controller.removeOnDestinationChangedListener(this)
                        }
                    }
                }
                nav.addOnDestinationChangedListener(listener)
                nav.popBackStack()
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