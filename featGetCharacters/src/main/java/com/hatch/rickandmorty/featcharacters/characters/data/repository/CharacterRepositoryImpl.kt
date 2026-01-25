package com.hatch.rickandmorty.featcharacters.characters.data.repository

import com.apollographql.apollo.api.Optional
import com.hatch.rickandmorty.featcharacters.characters.data.local.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterResult
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.network.GetCharactersQuery
import com.hatch.rickandmorty.network.apolloClient
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val characterDao: CharacterDao
) : CharacterRepository {
    override suspend fun getCharacters(page: Int): CharacterResult {
        return try {
            val response = apolloClient.query(GetCharactersQuery(Optional.present(page))).execute()
            if (response.hasErrors() || response.data == null) {
                val localCharacters = characterDao.getCharacters()
                if (localCharacters.isNotEmpty()) {
                    CharacterResult.Success(localCharacters)
                } else {
                    CharacterResult.Error(response.exception?.message ?: "Unknown error")
                }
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
                characterDao.insertCharacters(characters)
                CharacterResult.Success(characters)
            }
        } catch (e: Exception) {
            val localCharacters = characterDao.getCharacters()
            if (localCharacters.isNotEmpty()) {
                CharacterResult.Success(localCharacters)
            } else {
                CharacterResult.Error(e.message ?: "Unknown error")
            }
        }
    }
}
