package com.hatch.rickandmorty.featcharacters.characters.data.repository

import com.apollographql.apollo.api.Optional
import com.hatch.rickandmorty.featcharacters.characters.data.local.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.featcharacters.characters.domain.model.EpisodeInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.LocationInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.OriginInfo
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.network.CharacterQuery
import com.hatch.rickandmorty.network.GetCharactersQuery
import com.hatch.rickandmorty.network.apolloClient
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val characterDao: CharacterDao
) : CharacterRepository {
    override suspend fun getCharacters(page: Int): Result<List<Character>> {
        return try {
            val response = apolloClient.query(GetCharactersQuery(Optional.present(page))).execute()
            if (response.hasErrors() || response.data == null) {
                val localCharacters = characterDao.getCharacters()
                if (localCharacters.isNotEmpty()) {
                    Result.Success(localCharacters)
                } else {
                    Result.Error(response.errors?.first()?.message ?: "Unknown error")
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
                if (characters.isEmpty()) {
                    val localCharacters = characterDao.getCharacters()
                    if (localCharacters.isNotEmpty()) {
                        Result.Success(localCharacters)
                    } else {
                        Result.Error("Unknown error")
                    }
                } else {
                    characterDao.insertCharacters(characters)
                    Result.Success(characters)
                }
            }
        } catch (e: Exception) {
            val localCharacters = characterDao.getCharacters()
            if (localCharacters.isNotEmpty()) {
                Result.Success(localCharacters)
            } else {
                Result.Error(e.message ?: "Unknown error")
            }
        }
    }

    override suspend fun getCharacterDetail(characterId: String): Result<CharacterDetail> {
        return try {
            val response = apolloClient.query(CharacterQuery(characterId)).execute()
            if (response.hasErrors()) {
                Result.Error(response.errors?.first()?.message ?: "Unknown error")
            } else {
                response.data?.character?.let { characterData ->
                    val character = CharacterDetail(
                        id = characterData.id ?: "",
                        name = characterData.name ?: "",
                        image = characterData.image ?: "",
                        status = characterData.status ?: "",
                        species = characterData.species ?: "",
                        location = LocationInfo(
                            id = characterData.location?.id ?: "",
                            name = characterData.location?.name ?: "",
                            dimension = characterData.location?.dimension ?: ""
                        ),
                        origin = OriginInfo(
                            id = characterData.origin?.id ?: "",
                            name = characterData.origin?.name ?: ""
                        ),
                        episode = characterData.episode?.mapNotNull {
                            it?.let {
                                EpisodeInfo(
                                    id = it.id ?: "",
                                    name = it.name ?: ""
                                )
                            }
                        } ?: emptyList()
                    )
                    Result.Success(character)
                } ?: Result.Error("Character not found")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error")
        }
    }
}
