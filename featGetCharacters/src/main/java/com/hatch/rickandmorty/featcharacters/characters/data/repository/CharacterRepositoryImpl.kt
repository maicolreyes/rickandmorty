package com.hatch.rickandmorty.featcharacters.characters.data.repository

import com.apollographql.apollo.api.Error
import com.apollographql.apollo.api.Optional
import com.hatch.rickandmorty.featcharacters.characters.data.local.dao.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailWithEpisodes
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterEpisodeCrossRef
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.EpisodeInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.LocationInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.OriginInfoEntity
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
import com.apollographql.apollo.ApolloClient

class CharacterRepositoryImpl @Inject constructor(
    private val characterDao: CharacterDao,
    private val apolloClient: ApolloClient
) : CharacterRepository {
    override suspend fun getCharacters(page: Int): Result<List<Character>> {
        return try {
            val response = apolloClient.query(GetCharactersQuery(Optional.present(page))).execute()

            val remoteCharacters = response.data?.characters?.results?.mapNotNull { result ->
                result?.let {
                    Character(
                        id = it.id.orEmpty(),
                        name = it.name.orEmpty(),
                        image = it.image.orEmpty(),
                        status = it.status.orEmpty(),
                        species = it.species.orEmpty()
                    )
                }
            }

            if (response.hasErrors() || remoteCharacters.isNullOrEmpty()) {
                if (page == 1) {
                    fetchCharactersFromLocalDb(response.errors)
                } else {
                    Result.Error(response.errors?.firstOrNull()?.message ?: "Couldn't load more characters.")
                }
            } else {
                characterDao.insertCharacters(remoteCharacters)
                Result.Success(remoteCharacters)
            }
        } catch (e: Exception) {
            if (page == 1) {
                fetchCharactersFromLocalDb(e.message)
            } else {
                Result.Error(e.message ?: "A network error occurred.")
            }
        }
    }

    override suspend fun getCharacterDetail(characterId: String): Result<CharacterDetail> {
        return try {
            val response = apolloClient.query(CharacterQuery(characterId)).execute()
            val characterData = response.data?.character

            if (response.hasErrors() || characterData == null) {
                fetchCharacterDetailFromLocalDb(characterId, response.errors)
            } else {
                val character = mapAndSaveRemoteCharacterDetail(characterData)
                Result.Success(character)
            }
        } catch (e: Exception) {
            fetchCharacterDetailFromLocalDb(characterId, e.message)
        }
    }

    private suspend fun fetchCharactersFromLocalDb(errors: List<Error>?): Result<List<Character>> {
        val errorMessage = errors?.firstOrNull()?.message
        return fetchCharactersFromLocalDb(errorMessage)
    }
    private suspend fun fetchCharacterDetailFromLocalDb(characterId: String, errors: List<Error>?): Result<CharacterDetail> {
        val errorMessage = errors?.firstOrNull()?.message
        return fetchCharacterDetailFromLocalDb(characterId, errorMessage)
    }

    private suspend fun fetchCharactersFromLocalDb(errorMessage: String?): Result<List<Character>> {
        val localCharacters = characterDao.getCharacters()
        return if (localCharacters.isNotEmpty()) {
            Result.Success(localCharacters)
        } else {
            Result.Error(errorMessage ?: "Characters not found locally and no network available.")
        }
    }

    private suspend fun fetchCharacterDetailFromLocalDb(characterId: String, errorMessage: String?): Result<CharacterDetail> {
        val localCharacter = characterDao.getCharacterDetailWithEpisodes(characterId)
        return if (localCharacter != null) {
            Result.Success(mapLocalCharacterToDomain(localCharacter))
        } else {
            Result.Error(errorMessage ?: "Character not found locally and no network available.")
        }
    }

    private fun mapLocalCharacterToDomain(localCharacter: CharacterDetailWithEpisodes): CharacterDetail {
        return CharacterDetail(
            id = localCharacter.characterDetail.id,
            name = localCharacter.characterDetail.name,
            image = localCharacter.characterDetail.image,
            status = localCharacter.characterDetail.status,
            species = localCharacter.characterDetail.species,
            location = LocationInfo(
                id = localCharacter.location.id,
                name = localCharacter.location.name,
                dimension = localCharacter.location.dimension
            ),
            origin = OriginInfo(
                id = localCharacter.origin.id,
                name = localCharacter.origin.name
            ),
            episode = localCharacter.episodes.map { EpisodeInfo(id = it.id, name = it.name) }
        )
    }

    private suspend fun mapAndSaveRemoteCharacterDetail(characterData: CharacterQuery.Character): CharacterDetail {
        val character = CharacterDetail(
            id = characterData.id.orEmpty(),
            name = characterData.name.orEmpty(),
            image = characterData.image.orEmpty(),
            status = characterData.status.orEmpty(),
            species = characterData.species.orEmpty(),
            location = LocationInfo(
                id = characterData.location?.id.orEmpty(),
                name = characterData.location?.name.orEmpty(),
                dimension = characterData.location?.dimension.orEmpty()
            ),
            origin = OriginInfo(
                id = characterData.origin?.id.orEmpty(),
                name = characterData.origin?.name.orEmpty()
            ),
            episode = characterData.episode?.mapNotNull { episodeData ->
                episodeData?.let { EpisodeInfo(id = it.id.orEmpty(), name = it.name.orEmpty()) }
            } ?: emptyList()
        )

        characterDao.insertLocationInfo(LocationInfoEntity(character.location.id, character.location.name, character.location.dimension))
        characterDao.insertOriginInfo(OriginInfoEntity(character.origin.id, character.origin.name))
        characterDao.insertEpisodeInfos(character.episode.map { EpisodeInfoEntity(it.id, it.name) })
        characterDao.insertCharacterDetail(CharacterDetailEntity(character.id, character.name, character.image, character.status, character.species, character.location.id, character.origin.id))
        characterDao.insertCharacterEpisodeCrossRefs(character.episode.map { CharacterEpisodeCrossRef(character.id, it.id) })

        return character
    }
}
