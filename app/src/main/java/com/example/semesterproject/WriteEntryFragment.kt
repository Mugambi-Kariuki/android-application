package com.example.semesterproject

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import java.io.File
import java.io.FileOutputStream

class WriteEntryFragment : Fragment(R.layout.fragment_write_entry) {

    private val args: WriteEntryFragmentArgs by navArgs()
    private val viewModel: JournalViewModel by viewModels()

    private var selectedMood: String = "😊"
    private var selectedImageUri: String? = null
    private lateinit var currentEntry: JournalEntry

    private val createDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            savePdfToUri(currentEntry, uri)
        } else {
            Toast.makeText(requireContext(), "Save canceled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val editText = view.findViewById<EditText>(R.id.editTextContent)
        val buttonSave = view.findViewById<Button>(R.id.buttonSave)
        val buttonShare = view.findViewById<Button>(R.id.buttonShare)
        val dateTextView = view.findViewById<TextView>(R.id.textViewDate)
        val buttonClear = view.findViewById<Button>(R.id.buttonClear)
        val buttonViewJournals = view.findViewById<Button>(R.id.buttonViewJournals)


        buttonViewJournals.setOnClickListener {
            findNavController().navigate(R.id.action_writeEntryFragment_to_viewEntriesFragment)
        }
        buttonClear.setOnClickListener {
            // Show a confirmation dialog before clearing everything
            AlertDialog.Builder(requireContext())
                .setTitle("Confirm Clear")
                .setMessage("Are you sure you want to clear all fields? This action cannot be undone.")
                .setIcon(android.R.drawable.ic_dialog_alert) // Optional: adds a warning icon
                .setPositiveButton("Yes, Clear") { _, _ ->
                    // If the user clicks "Yes", then clear the inputs
                    clearAllInputs()
                    Toast.makeText(requireContext(), "All fields cleared!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Cancel", null) // If the user clicks "Cancel", do nothing
                .show()
        }


        val spinner = view.findViewById<Spinner>(R.id.spinnerMoodCategory)
        val radioGroup = view.findViewById<RadioGroup>(R.id.radioGroupSpecificMoods)
        val customMoodInput = view.findViewById<EditText>(R.id.editTextCustomMood)

        val selectedDate = args.selectedDate
        dateTextView.text = "Date: $selectedDate"

        viewModel.fetchEntryByDate(selectedDate)
        viewModel.entryByDate.observe(viewLifecycleOwner) { entry ->
            if (entry != null && entry.content.isNotBlank()) {
                AlertDialog.Builder(requireContext())
                    .setTitle("Load previous entry?")
                    .setMessage("You already wrote something for ${entry.date}. Load it?")
                    .setPositiveButton("Yes") { _, _ ->
                        editText.setText(entry.content)
                        selectedMood = entry.mood
                    }
                    .setNegativeButton("No") { _, _ ->
                        editText.setText("")
                    }
                    .show()
            }
        }


        val moodMap = mapOf(
            "Positive" to listOf("Happy", "Excited", "Proud", "Hopeful", "Other"),
            "Negative" to listOf("Sad", "Stressed", "Angry", "Frustrated", "Overwhelmed", "Other"),
            "Neutral" to listOf("Calm", "Tired", "Uncertain", "Other")
        )
        val categories = moodMap.keys.toList()
        spinner.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, categories)

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedCategory = categories[position]
                val moods = moodMap[selectedCategory] ?: emptyList()

                radioGroup.removeAllViews()
                customMoodInput.visibility = View.GONE

                moods.forEach { mood ->
                    val radioButton = RadioButton(requireContext()).apply {
                        text = mood
                        textSize = 16f
                    }
                    radioGroup.addView(radioButton)
                }

                radioGroup.setOnCheckedChangeListener { _, checkedId ->
                    val selected = radioGroup.findViewById<RadioButton>(checkedId)?.text.toString()
                    if (selected == "Other") {
                        customMoodInput.visibility = View.VISIBLE
                        selectedMood = ""
                    } else {
                        customMoodInput.visibility = View.GONE
                        selectedMood = selected
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        buttonSave.setOnClickListener {
            if (customMoodInput.visibility == View.VISIBLE) {
                selectedMood = customMoodInput.text.toString().ifBlank { "😊" }
            }

            val entry = JournalEntry(
                title = "My Entry",
                content = editText.text.toString(),
                date = selectedDate,
                mood = selectedMood,
                imageUri = selectedImageUri
            )

            viewModel.saveEntry(entry)
            showPreviewDialog(entry)
        }

        buttonShare.setOnClickListener {
            if (customMoodInput.visibility == View.VISIBLE) {
                selectedMood = customMoodInput.text.toString().ifBlank { "😊" }
            }

            val entry = JournalEntry(
                title = "My Entry",
                content = editText.text.toString(),
                date = selectedDate,
                mood = selectedMood,
                imageUri = selectedImageUri
            )
            exportEntryToCache(entry)
        }
    }

    // In WriteEntryFragment.kt

    // In WriteEntryFragment.kt

    private fun showPreviewDialog(entry: JournalEntry) {
        currentEntry = entry

        val previewText = """
        📅 Date: ${entry.date}
        😊 Mood: ${entry.mood}

        ✍️ Entry:
        ${entry.content}
    """.trimIndent()


        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Preview Journal Entry")
            .setMessage(previewText)
            .setPositiveButton("Save as PDF") { _, _ ->
                val defaultName = "journal_${entry.date}.pdf"
                createDocumentLauncher.launch(defaultName)
            }
            .setNeutralButton("Save and New") { _, _ ->
                viewModel.saveEntry(entry)
                resetForNewEntry()
                Toast.makeText(requireContext(), "Entry saved. Ready for new entry.", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .create()


        dialog.show()


        dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setTextColor(
            ContextCompat.getColor(requireContext(), R.color.info)
        )
    }


    private fun resetForNewEntry() {

        val editText = view?.findViewById<EditText>(R.id.editTextContent)
        val spinner = view?.findViewById<Spinner>(R.id.spinnerMoodCategory)
        val radioGroup = view?.findViewById<RadioGroup>(R.id.radioGroupSpecificMoods)
        val customMoodInput = view?.findViewById<EditText>(R.id.editTextCustomMood)


        editText?.setText("")


        spinner?.setSelection(0)
        radioGroup?.clearCheck()
        customMoodInput?.setText("")
        customMoodInput?.visibility = View.GONE
        selectedMood = ""


        selectedImageUri = null
    }
    private fun clearAllInputs() {
        view?.findViewById<EditText>(R.id.editTextContent)?.setText("")
        view?.findViewById<Spinner>(R.id.spinnerMoodCategory)?.setSelection(0)
        view?.findViewById<RadioGroup>(R.id.radioGroupSpecificMoods)?.removeAllViews()
        view?.findViewById<EditText>(R.id.editTextCustomMood)?.apply {
            setText("")
            visibility = View.GONE
        }
        selectedMood = ""
        selectedImageUri = null
    }



    private fun savePdfToUri(entry: JournalEntry, uri: Uri) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = document.startPage(pageInfo)

        val canvas = page.canvas
        val paint = Paint().apply { textSize = 14f }

        canvas.drawText("Date: ${entry.date}", 10f, 25f, paint)
        canvas.drawText("Mood: ${entry.mood}", 10f, 50f, paint)
        canvas.drawText("Entry:", 10f, 75f, paint)
        canvas.drawText(entry.content, 10f, 100f, paint)

        document.finishPage(page)

        try {
            requireContext().contentResolver.openOutputStream(uri)?.use { outputStream ->
                document.writeTo(outputStream)
            }
            document.close()
            Toast.makeText(requireContext(), "PDF saved successfully", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to save PDF", Toast.LENGTH_SHORT).show()
        }
    }
    



    private fun exportEntryToCache(entry: JournalEntry) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(300, 600, 1).create()
        val page = document.startPage(pageInfo)

        val canvas = page.canvas
        val paint = Paint().apply { textSize = 14f }

        canvas.drawText("Date: ${entry.date}", 10f, 25f, paint)
        canvas.drawText("Mood: ${entry.mood}", 10f, 50f, paint)
        canvas.drawText("Entry:", 10f, 75f, paint)
        canvas.drawText(entry.content, 10f, 100f, paint)

        document.finishPage(page)

        val file = File(requireContext().cacheDir, "journal_${entry.date}.pdf")
        try {
            document.writeTo(FileOutputStream(file))
            document.close()

            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.provider",
                file
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            startActivity(Intent.createChooser(shareIntent, "Share Journal Entry"))
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Failed to export PDF", Toast.LENGTH_SHORT).show()
        }
    }
}