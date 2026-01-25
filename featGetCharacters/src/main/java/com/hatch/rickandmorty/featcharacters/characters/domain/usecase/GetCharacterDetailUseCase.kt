package com.hatch.rickandmorty.featcharacters.characters.domain.usecase

import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository

class GetCharacterDetailUseCase(private val repository: CharacterRepository) {
    suspend operator fun invoke(characterId: String): Result<CharacterDetail> {
        return repository.getCharacterDetail(characterId)
    }
}
