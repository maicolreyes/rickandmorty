package com.hatch.rickandmorty.featcharacters.characters.domain.usecase

import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository

class GetCharactersUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(page: Int): Result<List<Character>> {
        return repository.getCharacters(page)
    }
}
