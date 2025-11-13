package com.example.semesterproject

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<Toolbar>(R.id.mainToolbar)
        setSupportActionBar(toolbar)

    }


    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_switch_mode -> {
                toggleTheme()
                true
            }
            R.id.action_about -> {
                showAboutDialog()
                true
            }
            R.id.action_rate -> {
                showRatingDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun toggleTheme() {
        val currentMode = AppCompatDelegate.getDefaultNightMode()
        val newMode = if (currentMode == AppCompatDelegate.MODE_NIGHT_YES)
            AppCompatDelegate.MODE_NIGHT_NO else AppCompatDelegate.MODE_NIGHT_YES
        AppCompatDelegate.setDefaultNightMode(newMode)
    }

    private fun showAboutDialog() {
        AlertDialog.Builder(this)
            .setTitle("About App")
            .setMessage("This is your personal journal app. Your personal space to write what excites you, frustrates you, and everything that" +
                    "goes on in your personal space. " +
                    "Version 1.0.1")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showRatingDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_rating, null)
        val stars = listOf<ImageView>(
            dialogView.findViewById(R.id.star1),
            dialogView.findViewById(R.id.star2),
            dialogView.findViewById(R.id.star3),
            dialogView.findViewById(R.id.star4),
            dialogView.findViewById(R.id.star5)
        )
        val submitButton = dialogView.findViewById<Button>(R.id.buttonSubmit)
        submitButton.visibility = View.GONE

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        stars.forEachIndexed { index, star ->
            star.setOnClickListener {
                for (i in 0..4) {
                    stars[i].setImageResource(
                        if (i <= index) R.drawable.ic_star_filled else R.drawable.ic_star_outline
                    )
                }
                submitButton.visibility = View.VISIBLE
            }
        }

        submitButton.setOnClickListener {
            Toast.makeText(this, "Successfully submitted!", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }

        dialog.show()
    }
}