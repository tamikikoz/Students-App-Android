package com.study.studentsapp

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.study.studentsapp.databinding.ActivityEditStudentBinding
import com.study.studentsapp.models.Student
import com.study.studentsapp.models.StudentsList
import com.study.studentsapp.models.getValueByLabel
import com.study.studentsapp.utils.Constants

class EditStudentActivity : AppCompatActivity() {
    private var binding: ActivityEditStudentBinding? = null
    private val inputs = mutableMapOf<String, EditText>()
    private var currStudentPosition: Int = -1

    private val title = "Edit Student"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        currStudentPosition = intent.getIntExtra(Constants.STUDENT_POSITION, -1)

        binding = ActivityEditStudentBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        supportActionBar?.title = title
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupView()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    private fun setupView() {
        val fieldsContainer = binding?.fieldsContainer
        val inflater = layoutInflater
        val student = StudentsList.shared.students[currStudentPosition]

        Constants.LABELS.forEach { label ->
            val item = inflater.inflate(R.layout.form_item_field, fieldsContainer, false)
            val labelView = item.findViewById<TextView>(R.id.field_label)
            val inputView = item.findViewById<EditText>(R.id.field_input)

            labelView.text = label
            inputView.setText(student.getValueByLabel(label))
            inputs[label] = inputView
            fieldsContainer?.addView(item)
        }

        binding?.checkbox?.isChecked = student.isChecked

        binding?.cancelButton?.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        binding?.deleteButton?.setOnClickListener {
            StudentsList.shared.students.removeAt(currStudentPosition)
            setResult(RESULT_OK)
            finish()
        }


        binding?.saveStudentButton?.setOnClickListener {
            val data = Constants.LABELS.associateWith { label ->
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
                StudentsList.shared.students.set(currStudentPosition, student)

                setResult(RESULT_OK)
                finish()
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
}