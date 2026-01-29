package com.study.studentsapp

import android.os.Bundle
import androidx.fragment.app.Fragment
import com.google.android.material.datepicker.MaterialDatePicker
import java.util.Calendar
import java.util.TimeZone

class DatePickerFragment : Fragment() {

    interface OnDateSelectedListener {
        fun onDateSelected(year: Int, month: Int, day: Int)
    }

    fun showMaterialDatePicker(parentFragment: Fragment) {
        val materialDatePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        materialDatePicker.addOnPositiveButtonClickListener { selection ->
            val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
            utc.timeInMillis = selection

            val year = utc.get(Calendar.YEAR)
            val month = utc.get(Calendar.MONTH)
            val day = utc.get(Calendar.DAY_OF_MONTH)

            (parentFragment as? OnDateSelectedListener)?.onDateSelected(year, month, day)
        }

        materialDatePicker.show(parentFragment.childFragmentManager, "MATERIAL_DATE_PICKER")
    }
}