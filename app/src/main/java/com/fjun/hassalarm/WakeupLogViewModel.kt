package com.fjun.hassalarm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.fjun.hassalarm.history.WakeupEvent
import com.fjun.hassalarm.history.WakeupEventDao
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WakeupLogViewModel(private val dao: WakeupEventDao) : ViewModel() {
    val list: StateFlow<List<WakeupEvent>> = dao.getAll().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun clear() {
        viewModelScope.launch {
            dao.deleteAll()
        }
    }
}

class WakeupLogViewModelFactory(private val dao: WakeupEventDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WakeupLogViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WakeupLogViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
