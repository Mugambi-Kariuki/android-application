package com.example.semesterproject

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val JournalDao = JournalDatabase.getInstance(application).journalDao()
    private val moodDao = JournalDatabase.getInstance(application).moodDao()

    val allMoods: LiveData<List<MoodTag>> = moodDao.getAllMoods()
    val allEntries: LiveData<List<JournalEntry>> = JournalDao.getAllEntries()


    private val _entryByDate = MutableLiveData<JournalEntry?>()
    val entryByDate: LiveData<JournalEntry?> = _entryByDate

    fun fetchEntryByDate(date: String) {
        viewModelScope.launch {
            _entryByDate.value = JournalDao.getEntryByDate(date)
        }
    }

    fun saveEntry(entry: JournalEntry) {
        viewModelScope.launch {
            JournalDao.insert(entry)
        }
    }

    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch {
            JournalDao.delete(entry)
        }
    }

    fun updateEntry(entry: JournalEntry) {
        viewModelScope.launch {
            JournalDao.update(entry)
        }
    }


    fun searchEntries(query: String): LiveData<List<JournalEntry>> {
        return JournalDao.searchEntries(query)
    }
}
