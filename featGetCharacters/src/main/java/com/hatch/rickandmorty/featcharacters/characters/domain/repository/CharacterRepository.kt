package com.hatch.rickandmorty.featcharacters.characters.domain.repository

import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterResult

interface CharacterRepository {
    suspend fun getCharacters(page: Int): CharacterResult
}
