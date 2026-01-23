package com.hatch.rickandmorty.featcharacters.characters.domain.model

sealed class CharacterResult {
    data class Success(val characters: List<Character>) : CharacterResult()
    data class Error(val message: String) : CharacterResult()
    object Loading : CharacterResult()
}
