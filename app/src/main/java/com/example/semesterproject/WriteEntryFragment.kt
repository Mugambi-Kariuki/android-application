package com.example.semesterproject

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView

class WriteEntryFragment : Fragment(R.layout.fragment_write_entry) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val editText = view.findViewById<EditText>(R.id.editTextContent)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewMood)
        val buttonSave = view.findViewById<Button>(R.id.buttonSave)

        // TODO: Set up mood adapter, handle save logic
    }
}
