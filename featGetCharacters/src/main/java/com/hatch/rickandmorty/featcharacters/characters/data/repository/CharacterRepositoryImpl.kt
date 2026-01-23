package com.hatch.rickandmorty.featcharacters.characters.data.repository

import com.apollographql.apollo.api.Optional
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterResult
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.network.GetCharactersQuery
import com.hatch.rickandmorty.network.apolloClient

class CharacterRepositoryImpl : CharacterRepository {
    override suspend fun getCharacters(page: Int): CharacterResult {
        return try {
            val response = apolloClient.query(GetCharactersQuery(Optional.present(page))).execute()
            if (response.hasErrors()) {
                CharacterResult.Error(response.errors?.first()?.message ?: "Unknown error")
            } else {
                val characters = response.data?.characters?.results?.mapNotNull {
                    it?.let {
                        Character(
                            id = it.id ?: "",
                            name = it.name ?: "",
                            image = it.image ?: "",
                            status = it.status ?: "",
                            species = it.species ?: ""
                        )
                    }
                } ?: emptyList()
                CharacterResult.Success(characters)
            }
        } catch (e: Exception) {
            CharacterResult.Error(e.message ?: "Unknown error")
        }
    }
}
