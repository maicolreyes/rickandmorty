package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharacterDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class CharacterDetailUiState {
    object Loading : CharacterDetailUiState()
    data class Success(val character: CharacterDetail) : CharacterDetailUiState()
    data class Error(val message: String) : CharacterDetailUiState()
}

@HiltViewModel
class CharacterDetailViewModel @Inject constructor(
    private val getCharacterDetailUseCase: GetCharacterDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CharacterDetailUiState>(CharacterDetailUiState.Loading)
    val uiState: StateFlow<CharacterDetailUiState> = _uiState

    fun getCharacterDetail(characterId: String) {
        viewModelScope.launch {
            _uiState.value = CharacterDetailUiState.Loading
            when (val result = getCharacterDetailUseCase(characterId)) {
                is Result.Success -> {
                    _uiState.value = CharacterDetailUiState.Success(result.data)
                }
                is Result.Error -> {
                    _uiState.value = CharacterDetailUiState.Error(result.message)
                }
                is Result.Loading -> {
                    _uiState.value = CharacterDetailUiState.Loading
                }
            }
        }
    }
}
