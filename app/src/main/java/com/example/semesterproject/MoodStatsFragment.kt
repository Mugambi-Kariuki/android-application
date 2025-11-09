package com.example.semesterproject

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment

class MoodStatsFragment : Fragment(R.layout.fragment_mood_stats) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewMoodStats)
        // TODO: Load mood stats and bind to adapter
    }
}
