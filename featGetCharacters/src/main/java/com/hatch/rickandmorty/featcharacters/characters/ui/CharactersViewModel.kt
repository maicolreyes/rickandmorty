package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterResult
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharactersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CharactersUiState {
    object Loading : CharactersUiState()
    data class Success(val characters: List<Character>) : CharactersUiState()
    data class Error(val message: String) : CharactersUiState()
}

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CharactersUiState>(CharactersUiState.Loading)
    val uiState: StateFlow<CharactersUiState> = _uiState

    init {
        getCharacters()
    }

    private fun getCharacters() {
        viewModelScope.launch {
            _uiState.value = CharactersUiState.Loading
            when (val result = getCharactersUseCase(1)) {
                is CharacterResult.Success -> {
                    _uiState.value = CharactersUiState.Success(result.characters)
                }
                is CharacterResult.Error -> {
                    _uiState.value = CharactersUiState.Error(result.message)
                }
                is CharacterResult.Loading -> {
                    // Already handled by the initial state
                }
            }
        }
    }
}
