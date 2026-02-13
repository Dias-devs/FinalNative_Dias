package com.example.lovewall.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lovewall.domain.repo.MessageRepo
import com.example.lovewall.domain.usecase.ValidateMessage
import com.example.lovewall.util.userMessage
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

    private fun sanitizeTags(raw: String): List<String> =
        raw.split(",")
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .map { it.lowercase() }
            .map { it.replace(Regex("[^a-z0-9 _-]"), "") }
            .map { it.replace(Regex("\\s+"), " ").trim() }
            .filter { it.isNotBlank() }
            .map { it.take(24) }
            .distinct()
            .take(5)
            .toList()

    fun onText(v: String) { _state.value = _state.value.copy(text = v, error = null) }
    fun onTags(v: String) { _state.value = _state.value.copy(tags = v, error = null) }
    fun submit(onDone: () -> Unit) {
        if (_state.value.isLoading) return

        val text = _state.value.text.trim().replace(Regex("\\s+"), " ")

        val err = validate.validate(text)
        if (err != null) {
            _state.value = _state.value.copy(error = err)
            return
        }

        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                if (_state.value.tags.length > 200) {
                    _state.value = _state.value.copy(isLoading = false, error = "Tags are too long.")
                    return@launch
                }

                val tags = sanitizeTags(_state.value.tags)

                repo.create(text, tags)

                _state.value = _state.value.copy(isLoading = false)
                onDone()
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.userMessage())
            }
        }
    }
}