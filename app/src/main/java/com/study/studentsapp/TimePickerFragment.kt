package com.study.studentsapp

import androidx.fragment.app.Fragment
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import java.util.Calendar

class TimePickerFragment : Fragment() {

    interface OnTimeSelectedListener {
        fun onTimeSelected(hourOfDay: Int, minute: Int)
    }

    fun showMaterialTimePicker(parentFragment: Fragment) {
        val calendar = Calendar.getInstance()
        val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
        val currentMinute = calendar.get(Calendar.MINUTE)

        val materialTimePicker = MaterialTimePicker.Builder()
            .setTimeFormat(TimeFormat.CLOCK_24H)
            .setHour(currentHour)
            .setMinute(currentMinute)
            .setTitleText("Select time")
            .build()

        materialTimePicker.addOnPositiveButtonClickListener { _ ->
            val hour = materialTimePicker.hour
            val minute = materialTimePicker.minute
            (parentFragment as? OnTimeSelectedListener)?.onTimeSelected(hour, minute)
        }

        materialTimePicker.show(parentFragment.childFragmentManager, "MATERIAL_TIME_PICKER")
    }
}