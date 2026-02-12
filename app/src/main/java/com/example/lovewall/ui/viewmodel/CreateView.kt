package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.repo.MessageRepo
import com.example.lovewall.domain.usecase.ValidateMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CreateUiState(
    val text: String = "",
    val tags: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class CreateEditView @Inject constructor(
    private val repo: MessageRepo,
    private val validate: ValidateMessage
) : ViewModel() {

    private val _state = MutableStateFlow(CreateUiState())
    val state: StateFlow<CreateUiState> = _state

    fun onText(v: String) { _state.value = _state.value.copy(text = v, error = null) }
    fun onTags(v: String) { _state.value = _state.value.copy(tags = v, error = null) }

    fun submit(onDone: () -> Unit) {
        val err = validate.validate(_state.value.text)
        if (err != null) {
            _state.value = _state.value.copy(error = err)
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val tags = _state.value.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(5)
                repo.create(_state.value.text.trim(), tags)
                _state.value = _state.value.copy(isLoading = false)
                onDone()
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message ?: "Failed to post")
            }
        }
    }
}