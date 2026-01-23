package com.study.studentsapp

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.study.studentsapp.databinding.ActivityStudentDetailsBinding
import com.study.studentsapp.models.StudentsList
import com.study.studentsapp.models.getValueByLabel
import com.study.studentsapp.utils.Constants

class StudentDetailsActivity : AppCompatActivity() {
    private var binding: ActivityStudentDetailsBinding? = null
    private val title = "Student Details"
    private var currStudentPosition: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        currStudentPosition = intent.getIntExtra(Constants.STUDENT_POSITION, -1)

        binding = ActivityStudentDetailsBinding.inflate(layoutInflater)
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

    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            finish()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun setupView() {
        val fieldsContainer = binding?.fieldsContainer
        val inflater = layoutInflater
        val student = StudentsList.shared.students[currStudentPosition]

        Constants.LABELS.forEach { label ->
            val item = inflater.inflate(R.layout.detail_item_field, fieldsContainer, false)
            val labelView = item.findViewById<TextView>(R.id.field_label)
            val valueView = item.findViewById<TextView>(R.id.field_value)

            labelView.text = "$label:"
            valueView.text = student.getValueByLabel(label)

            fieldsContainer?.addView(item)
        }

        binding?.checkbox?.isChecked = student.isChecked

        binding?.editlButton?.setOnClickListener {
            if (currStudentPosition != RecyclerView.NO_POSITION) {
                val intent = Intent(this, EditStudentActivity::class.java).apply {
                    putExtra(Constants.STUDENT_POSITION, currStudentPosition)
                }

                editLauncher.launch(intent)
            }
        }
    }
}