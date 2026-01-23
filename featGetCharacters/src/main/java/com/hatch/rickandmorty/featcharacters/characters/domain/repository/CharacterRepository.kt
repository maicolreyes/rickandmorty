package com.hatch.rickandmorty.featcharacters.characters.domain.repository

import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character

interface CharacterRepository {
    suspend fun getCharacters(page: Int): List<Character>
}
