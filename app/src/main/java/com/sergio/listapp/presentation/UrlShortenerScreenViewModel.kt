package com.sergio.listapp.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sergio.listapp.repository.UrlRepository
import com.sergio.listapp.model.ShortenedLink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class UiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val history: List<ShortenedLink> = emptyList()
)

class UrlShortenerScreenViewModel(private val repository: UrlRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    fun onUrlChanged(newUrl: String) {
        _urlInput.value = newUrl
    }

    fun shortenUrl() {
        val urlToShorten = _urlInput.value
        if (urlToShorten.isBlank()) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            val result = repository.shortenUrl(urlToShorten)

            result.onSuccess {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    history = repository.getHistory() // Refresh list
                )
                _urlInput.value = "" // Clear input on success
            }.onFailure { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }
}