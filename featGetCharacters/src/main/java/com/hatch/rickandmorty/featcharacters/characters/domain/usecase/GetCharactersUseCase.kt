package com.hatch.rickandmorty.featcharacters.characters.domain.usecase

import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterResult
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository

class GetCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(page: Int): CharacterResult {
        return repository.getCharacters(page)
    }
}
