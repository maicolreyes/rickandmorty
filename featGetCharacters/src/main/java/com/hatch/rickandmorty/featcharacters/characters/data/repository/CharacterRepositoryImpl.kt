package com.hatch.rickandmorty.featcharacters.characters.data.repository

import com.apollographql.apollo.api.Optional
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.network.GetCharactersQuery
import com.hatch.rickandmorty.network.apolloClient

class CharacterRepositoryImpl : CharacterRepository {
    override suspend fun getCharacters(page: Int): List<Character> {
        val response = apolloClient.query(GetCharactersQuery(Optional.present(page))).execute()
        return response.data?.characters?.results?.mapNotNull {
            it?.let { Character(it.name ?: "", it.image ?: "") }
        } ?: emptyList()
    }
}
