package com.saicc.xiujournal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.saicc.xiujournal.XiuJournalApp
import com.saicc.xiujournal.domain.model.JournalAttachment
import com.saicc.xiujournal.domain.model.JournalCollection
import com.saicc.xiujournal.domain.model.JournalEntry
import com.saicc.xiujournal.domain.model.JournalTag
import com.saicc.xiujournal.domain.model.LocationStat
import com.saicc.xiujournal.domain.model.TagExpenseStat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class JournalState(
    val collections: List<JournalCollection> = emptyList(),
    val tags: List<JournalTag> = emptyList(),
    val entries: List<JournalEntry> = emptyList(),
    val selectedCollectionId: String = JournalCollection.DEFAULT_ID,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val selectedCollection: JournalCollection?
        get() = collections.find { it.id == selectedCollectionId }

    val filteredEntries: List<JournalEntry>
        get() = entries.filter { it.collectionId == selectedCollectionId }
            .sortedByDescending { it.displayTime }
}

data class SummaryState(
    val locationStats: List<LocationStat> = emptyList(),
    val tagExpenseStats: List<TagExpenseStat> = emptyList(),
    val selectedCollectionId: String = JournalCollection.DEFAULT_ID,
    val filterStartTime: Long? = null,
    val filterEndTime: Long? = null,
    val isLoading: Boolean = false
) {
    val totalExpense: Double get() = tagExpenseStats.sumOf { it.totalExpense }
}

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as XiuJournalApp).journalRepository

    private val _state = MutableStateFlow(JournalState())
    val state: StateFlow<JournalState> = _state.asStateFlow()

    private val _summaryState = MutableStateFlow(SummaryState())
    val summaryState: StateFlow<SummaryState> = _summaryState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            withContext(Dispatchers.IO) {
                val collections = repo.collections
                val tags = repo.tags
                val entries = repo.entries
                _state.update {
                    it.copy(collections = collections, tags = tags, entries = entries, isLoading = false)
                }
            }
        }
    }

    fun loadSummaryData() {
        viewModelScope.launch {
            _summaryState.update { it.copy(isLoading = true) }
            withContext(Dispatchers.IO) {
                val s = _summaryState.value
                val locationStats = repo.getLocationStats(s.filterStartTime, s.filterEndTime)
                val tagExpenseStats = repo.getTagExpenseStats(s.filterStartTime, s.filterEndTime)
                _summaryState.update {
                    it.copy(locationStats = locationStats, tagExpenseStats = tagExpenseStats, isLoading = false)
                }
            }
        }
    }

    fun selectCollection(collectionId: String) {
        _state.update { it.copy(selectedCollectionId = collectionId) }
    }

    fun addCollection(name: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.addCollection(name) }
            loadData()
        }
    }

    fun updateCollection(collection: JournalCollection) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.updateCollection(collection) }
            loadData()
        }
    }

    fun deleteCollection(collectionId: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.deleteCollection(collectionId) }
            if (_state.value.selectedCollectionId == collectionId) {
                _state.update { it.copy(selectedCollectionId = JournalCollection.DEFAULT_ID) }
            }
            loadData()
        }
    }

    fun addTag(name: String, colorHex: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.addTag(name, colorHex) }
            loadData()
        }
    }

    fun deleteTag(tagId: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.deleteTag(tagId) }
            loadData()
        }
    }

    fun addEntry(
        collectionId: String,
        content: String,
        attachments: List<JournalAttachment>,
        tags: List<JournalTag>,
        entryTime: Long?,
        location: String?,
        expense: Double
    ) {
        viewModelScope.launch {
            val entry = JournalEntry(
                collectionId = collectionId,
                content = content,
                attachments = attachments,
                tags = tags,
                entryTime = entryTime,
                location = location?.takeIf { it.isNotBlank() },
                expense = expense
            )
            withContext(Dispatchers.IO) { repo.addEntry(entry) }
            loadData()
        }
    }

    fun deleteEntry(entryId: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { repo.deleteEntry(entryId) }
            loadData()
        }
    }

    fun getEntry(entryId: String): JournalEntry? = repo.getEntry(entryId)

    fun getDaysWithEntries(year: Int, month: Int): Set<Int> {
        return repo.getDaysWithEntries(year, month, JournalCollection.DEFAULT_ID)
    }

    fun getEntriesByDate(year: Int, month: Int, day: Int): List<JournalEntry> {
        return repo.getEntriesByDate(year, month, day)
    }

    fun setSummaryCollection(collectionId: String) {
        _summaryState.update { it.copy(selectedCollectionId = collectionId) }
        loadSummaryData()
    }

    fun setSummaryDateFilter(startTime: Long?, endTime: Long?) {
        _summaryState.update { it.copy(filterStartTime = startTime, filterEndTime = endTime) }
        loadSummaryData()
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
