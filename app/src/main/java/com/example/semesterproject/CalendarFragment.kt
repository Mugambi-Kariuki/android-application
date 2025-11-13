package com.example.semesterproject

import android.os.Bundle
import android.view.View
import android.widget.CalendarView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController

class CalendarFragment : Fragment(R.layout.fragment_calendar) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val calendarView = view.findViewById<CalendarView>(R.id.calendarView)
        val previewText = view.findViewById<TextView>(R.id.textViewEntryPreview)

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val selectedDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)

            // Navigate to WriteEntryFragment with Safe Args
            val action = CalendarFragmentDirections
                .actionCalendarFragmentToWriteEntryFragment(selectedDate)
            findNavController().navigate(action)
        }
    }
}
