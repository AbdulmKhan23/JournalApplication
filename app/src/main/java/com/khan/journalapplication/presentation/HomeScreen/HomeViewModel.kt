package com.khan.journalapplication.presentation.HomeScreen

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khan.journalapplication.data.remote.DailyQuoteResponse
import com.khan.journalapplication.data.remote.JournalApi
import com.khan.journalapplication.model.Journal
import com.khan.journalapplication.data.repository.JournalRepo
import com.khan.journalapplication.offline.OfflineModePreferences
import com.khan.journalapplication.util.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: JournalRepo,
    networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
) : ViewModel() {
    val isOnline = networkMonitor.isOnline

    private val _journalList = MutableStateFlow<List<Journal>>(emptyList())
    val journalList: StateFlow<List<Journal>> = _journalList

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage

    private val _lastSyncTime = MutableStateFlow<Long?>(null)
    val lastSyncTime: StateFlow<Long?> = _lastSyncTime

    init {
        viewModelScope.launch() {
            repository.getAllJournals().collect (){journals ->
                _journalList.value=journals

            }
        }
    }
    fun addJournal(journal: Journal) = viewModelScope.launch { repository.addJournal(journal) }
    fun updateJournal(journal: Journal) = viewModelScope.launch { repository.updateJournal(journal) }
    fun removeJournal(journal: Journal) = viewModelScope.launch { repository.deleteJournal(journal) }

    /** Called by the Search screen's pull-to-refresh gesture. */
    fun refreshDraftJournals() {
        startDraftSync()
    }

    /** Called by the separate Sync option on the Profile screen. */
    fun syncDraftJournals() {
        startDraftSync()
    }

    private fun startDraftSync() {
        if (_isRefreshing.value) return

        if (OfflineModePreferences.isEnabled(context)) {
            _syncMessage.value =
                "Turn off Offline Mode before syncing drafts."
            return
        }

        if (!isOnline.value) {
            _syncMessage.value =
                "No internet connection. Your drafts will remain saved."
            return
        }
        if (_isRefreshing.value) return

        if (!isOnline.value) {
            _syncMessage.value =
                "No internet connection. Your drafts will remain saved."
            return
        }

        viewModelScope.launch {
            _isRefreshing.value = true
            _syncMessage.value = null

            try {
                val result = repository.syncDraftJournals()

                if (result.synced > 0 || result.failed == 0) {
                    _lastSyncTime.value = System.currentTimeMillis()
                }

                _syncMessage.value = when {
                    result.synced == 0 && result.failed == 0 ->
                        "All journals are already synced."

                    result.failed == 0 ->
                        "${result.synced} draft journal(s) synced."

                    result.synced == 0 ->
                        "Drafts could not be synced. Please try again."

                    else ->
                        "${result.synced} synced and ${result.failed} could not be synced."
                }
            } catch (exception: Exception) {
                _syncMessage.value =
                    "Drafts could not be synced. Please try again."
            } finally {
                _isRefreshing.value = false
            }
        }
    }


}
