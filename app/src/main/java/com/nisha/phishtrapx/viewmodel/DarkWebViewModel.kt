package com.nisha.phishtrapx.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nisha.phishtrapx.data.repository.DarkWebRepository
import com.nisha.phishtrapx.data.remote.model.DarkWebResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class DarkWebViewModel : ViewModel() {

    private val repo = DarkWebRepository()

    private val _state = MutableStateFlow<DarkWebState>(DarkWebState.Empty)
    val state: StateFlow<DarkWebState> = _state

    fun search(query: String) {
        viewModelScope.launch {
            try {
                _state.value = DarkWebState.Loading
                val response: DarkWebResponse = repo.search(query)
                _state.value = DarkWebState.Success(response)
            } catch (e: Exception) {
                _state.value = DarkWebState.Error(e.localizedMessage ?: "Request Failed")
            }
        }
    }
}

sealed class DarkWebState {
    object Empty : DarkWebState()
    object Loading : DarkWebState()
    data class Success(val data: DarkWebResponse) : DarkWebState()
    data class Error(val message: String) : DarkWebState()
}