package com.study.studentsapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.study.studentsapp.databinding.FragmentStudentDetailsBinding
import com.study.studentsapp.models.StudentsList
import com.study.studentsapp.models.getValueByLabel
import com.study.studentsapp.utils.Constants
import androidx.core.view.MenuProvider
import androidx.lifecycle.Lifecycle
import android.view.MenuInflater
import android.view.Menu

class StudentDetailsFragment : Fragment() {

    private var binding: FragmentStudentDetailsBinding? = null

    private var studentId: String? = ""


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentStudentDetailsBinding.inflate(layoutInflater, container, false)
        studentId = arguments?.getString("studentId")

        return binding?.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.main_menu_edit -> {
                        val bundle = Bundle().apply {
                            putString("studentId", studentId)
                        }
                        findNavController().navigate(
                            R.id.action_studentDetailsFragment_to_editStudentFragment,
                            bundle
                        )
                        true
                    }

                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)


        val student = StudentsList.shared.students.find { it.id == studentId }

        val fieldsContainer = binding?.fieldsContainer
        val inflater = LayoutInflater.from(requireContext())

        Constants.LABELS.forEach { label ->
            val item = inflater.inflate(R.layout.item_detail_field, fieldsContainer, false)
            val labelView = item.findViewById<TextView>(R.id.field_label)
            val valueView = item.findViewById<TextView>(R.id.field_value)
            val formatedLabel = "$label:"

            labelView.text = formatedLabel
            valueView.text = student?.getValueByLabel(label)

            fieldsContainer?.addView(item)
        }
    }
}
