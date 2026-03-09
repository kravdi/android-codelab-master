package com.sap.codelab.view.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sap.codelab.model.Memo
import com.sap.codelab.repository.IMemoRepository
import com.sap.codelab.utils.coroutines.ScopeProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class MemoDetailViewModel(
    private val repository: IMemoRepository,
    private val savedState: SavedStateHandle,
    private val applicationScope: CoroutineScope = ScopeProvider.application
) : ViewModel() {

    private val _memo = MutableStateFlow<Memo?>(null)
    val memo: StateFlow<Memo?> = _memo

    private val _saveResult = MutableStateFlow<SaveResult?>(null)
    val saveResult: StateFlow<SaveResult?> = _saveResult

    val selectedLatitude: Double get() = savedState[KEY_LAT] ?: 0.0
    val selectedLongitude: Double get() = savedState[KEY_LNG] ?: 0.0
    val locationSelected: Boolean get() = savedState[KEY_LOCATION_SELECTED] ?: false

    fun loadMemo(memoId: Long) {
        viewModelScope.launch {
            _memo.value = repository.getMemoById(memoId)
        }
    }

    fun save(title: String, description: String) {
        if (title.isBlank() || description.isBlank() || !locationSelected) {
            _saveResult.value = SaveResult.ValidationError(
                titleEmpty = title.isBlank(),
                descriptionEmpty = description.isBlank(),
                locationMissing = !locationSelected
            )
            return
        }
        applicationScope.launch(Dispatchers.Default) {
            val memo = Memo(
                id = 0,
                title = title,
                description = description,
                reminderDate = 0,
                reminderLatitude = selectedLatitude,
                reminderLongitude = selectedLongitude,
                isDone = false
            )
            repository.saveMemo(memo)
            _saveResult.value = SaveResult.Success
        }
    }

    fun updateLocation(lat: Double, lng: Double) {
        savedState[KEY_LAT] = lat
        savedState[KEY_LNG] = lng
        savedState[KEY_LOCATION_SELECTED] = true
    }

    sealed interface SaveResult {
        data object Success : SaveResult
        data class ValidationError(val titleEmpty: Boolean, val descriptionEmpty: Boolean, val locationMissing: Boolean) : SaveResult
    }

    private companion object {
        const val KEY_LAT = "selectedLatitude"
        const val KEY_LNG = "selectedLongitude"
        const val KEY_LOCATION_SELECTED = "locationSelected"
    }
}
