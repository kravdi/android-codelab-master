package com.sap.codelab.view.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sap.codelab.model.Memo
import com.sap.codelab.repository.IMemoRepository
import com.sap.codelab.utils.coroutines.ScopeProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the Home Activity.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal class HomeViewModel(
    private val repository: IMemoRepository,
    private val applicationScope: CoroutineScope = ScopeProvider.application
) : ViewModel() {

    private val _showAll = MutableStateFlow(false)
    val showAll: StateFlow<Boolean> = _showAll

    val memos: StateFlow<List<Memo>> = _showAll
        .flatMapLatest { showAll ->
            if (showAll) repository.observeAll() else repository.observeOpen()
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * Loads all memos.
     */
    fun loadAllMemos() {
        _showAll.value = true
    }

    /**
     * Loads all open (not done) memos.
     */
    fun loadOpenMemos() {
        _showAll.value = false
    }

    /**
     * Updates the given memo, marking it as done if isChecked is true.
     *
     * @param memo      - the memo to update.
     * @param isChecked - whether the memo has been checked (marked as done).
     */
    fun updateMemo(memo: Memo, isChecked: Boolean) {
        applicationScope.launch(Dispatchers.Default) {
            // We'll only forward the update if the memo has been checked, since we don't offer to uncheck memos right now
            if (isChecked) {
                repository.updateMemo(memo.copy(isDone = true))
            }
        }
    }
}
