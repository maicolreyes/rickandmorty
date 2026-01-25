package com.hatch.rickandmorty.featcharacters.characters.domain.repository

import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.network.Result

interface CharacterRepository {
    suspend fun getCharacters(page: Int): Result<List<Character>>
    suspend fun getCharacterDetail(characterId: String): Result<CharacterDetail>
}
