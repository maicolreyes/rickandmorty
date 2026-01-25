package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharactersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharactersUiState(
    val isLoading: Boolean = false,
    val characters: List<Character> = emptyList(),
    val error: String? = null,
    val endReached: Boolean = false,
    val page: Int = 1
)

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharactersUiState())
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    init {
        loadNextPage()
    }

    fun loadNextPage() {
        viewModelScope.launch {
            if (_uiState.value.isLoading || _uiState.value.endReached) {
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, error = null) }

            when (val result = getCharactersUseCase(_uiState.value.page)) {
                is Result.Success -> {
                    _uiState.update { currentState ->
                        currentState.copy(
                            isLoading = false,
                            characters = currentState.characters + result.data,
                            page = if (result.data.isNotEmpty()) currentState.page + 1 else currentState.page,
                            endReached = result.data.isEmpty()
                        )
                    }
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Result.Loading -> { /* Handled by isLoading state */ }
            }
        }
    }
}
