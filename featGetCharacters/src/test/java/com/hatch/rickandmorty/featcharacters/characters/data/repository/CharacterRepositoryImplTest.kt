package com.hatch.rickandmorty.featcharacters.characters.data.repository

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Error
import com.apollographql.apollo.api.Optional
import com.hatch.rickandmorty.featcharacters.characters.data.local.dao.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailWithEpisodes
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.EpisodeInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.LocationInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.OriginInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.featcharacters.characters.domain.model.EpisodeInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.LocationInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.OriginInfo
import com.hatch.rickandmorty.network.CharacterQuery
import com.hatch.rickandmorty.network.GetCharactersQuery
import com.hatch.rickandmorty.network.Result
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

class CharacterRepositoryImplTest {

    private lateinit var characterDao: CharacterDao
    private lateinit var apolloClient: ApolloClient
    private lateinit var repository: CharacterRepositoryImpl

    @BeforeEach
    fun setUp() {
        characterDao = mockk(relaxed = true)
        apolloClient = mockk()
        repository = CharacterRepositoryImpl(characterDao, apolloClient)
    }

    @Nested
    @DisplayName("Given remote characters are fetched successfully")
    inner class RemoteCharactersSuccessful {

        @Test
        @DisplayName("When getCharacters is called, Then return a list of characters and save them to the database")
        fun `When getCharacters is called, Then return a list of characters and save to db`() = runTest {
            // GIVEN
            val characters = listOf(Character("1", "Rick", "", "", ""))
            val mockResult = GetCharactersQuery.Result(
                id = "1",
                name = "Rick",
                image = "",
                status = "",
                species = ""
            )
            val mockCharacters = GetCharactersQuery.Characters(
                results = listOf(mockResult),
                info = GetCharactersQuery.Info(
                    count = 1
                )
            )
            val mockData = GetCharactersQuery.Data(characters = mockCharacters)
            val response: ApolloResponse<GetCharactersQuery.Data> = ApolloResponse.Builder(
                operation = GetCharactersQuery(Optional.present(1)),
                requestUuid = UUID.randomUUID(),
                data = mockData
            ).build()

            coEvery { apolloClient.query(GetCharactersQuery(Optional.present(1))).execute() } returns response

            // WHEN
            val result = repository.getCharacters(1)

            // THEN
            coVerify { characterDao.insertCharacters(characters) }
            assertEquals(Result.Success(characters), result)
        }
    }

    @Nested
    @DisplayName("Given fetching remote characters fails")
    inner class RemoteCharactersFail {

        @Test
        @DisplayName("When getCharacters is called and it is the first page, Then return characters from the local database")
        fun `When getCharacters is called and it is first page, Then return local characters`() = runTest {
            // GIVEN
            val localCharacters = listOf(Character("1", "Rick", "", "", ""))
            val operation = GetCharactersQuery(Optional.present(1))
            val response: ApolloResponse<GetCharactersQuery.Data> = ApolloResponse.Builder(
                operation = operation,
                requestUuid = UUID.randomUUID(),
                data = null
            ).errors(listOf(Error.Builder("Error").build())).build()
            coEvery { apolloClient.query(operation).execute() } returns response
            coEvery { characterDao.getCharacters() } returns localCharacters

            // WHEN
            val result = repository.getCharacters(1)

            // THEN
            assertEquals(Result.Success(localCharacters), result)
        }

        @Test
        @DisplayName("When getCharacters is called and it is not the first page, Then return an error")
        fun `When getCharacters is called and it is not first page, Then return error`() = runTest {
            // GIVEN
            val operation = GetCharactersQuery(Optional.present(2))
            val response: ApolloResponse<GetCharactersQuery.Data> = ApolloResponse.Builder(
                operation = operation,
                requestUuid = UUID.randomUUID(),
                data = null
            ).errors(listOf(Error.Builder("Error").build())).build()
            coEvery { apolloClient.query(operation).execute() } returns response

            // WHEN
            val result = repository.getCharacters(2)

            // THEN
            assertEquals(Result.Error("Error"), result)
        }
    }

    @Nested
    @DisplayName("GetCharacterDetail")
    inner class GetCharacterDetail {
        @Test
        @DisplayName("When getCharacterDetail is called, Then return character details and save to db")
        fun `When getCharacterDetail is called, Then return character details and save to db`() = runTest {
            // GIVEN
            val characterDetail = CharacterDetail(
                id = "1",
                name = "Rick",
                image = "image_url",
                status = "Alive",
                species = "Human",
                location = LocationInfo("1", "Citadel of Ricks", "Dimension C-137"),
                origin = OriginInfo("1", "Earth (C-137)"),
                episode = listOf(EpisodeInfo("1", "Pilot"))
            )

            val mockCharacter = CharacterQuery.Character(
                id = "1",
                name = "Rick",
                image = "image_url",
                status = "Alive",
                species = "Human",
                location = CharacterQuery.Location(
                    id = "1",
                    name = "Citadel of Ricks",
                    dimension = "Dimension C-137"
                ),
                origin = CharacterQuery.Origin(
                    id = "1",
                    name = "Earth (C-137)"
                ),
                episode = listOf(
                    CharacterQuery.Episode(
                        id = "1",
                        name = "Pilot"
                    )
                )
            )

            val mockData = CharacterQuery.Data(character = mockCharacter)
            val response: ApolloResponse<CharacterQuery.Data> = ApolloResponse.Builder(
                operation = CharacterQuery("1"),
                requestUuid = UUID.randomUUID(),
                data = mockData
            ).build()

            coEvery { apolloClient.query(CharacterQuery("1")).execute() } returns response

            // WHEN
            val result = repository.getCharacterDetail("1")

            // THEN
            coVerify { characterDao.insertCharacterDetail(any()) }
            coVerify { characterDao.insertLocationInfo(any()) }
            coVerify { characterDao.insertOriginInfo(any()) }
            coVerify { characterDao.insertEpisodeInfos(any()) }
            coVerify { characterDao.insertCharacterEpisodeCrossRefs(any()) }
            assertEquals(Result.Success(characterDetail), result)
        }

        @Test
        @DisplayName("When getCharacterDetail is called and remote fails, Then return character details from local database")
        fun `When getCharacterDetail is called and remote fails, Then return character details from db`() = runTest {
            // GIVEN
            val characterId = "1"
            val characterDetailWithEpisodes = CharacterDetailWithEpisodes(
                characterDetail = CharacterDetailEntity(
                    id = "1",
                    name = "Rick",
                    image = "image_url",
                    status = "Alive",
                    species = "Human",
                    locationId = "1",
                    originId = "1"
                ),
                location = LocationInfoEntity("1", "Citadel of Ricks", "Dimension C-137"),
                origin = OriginInfoEntity("1", "Earth (C-137)"),
                episodes = listOf(EpisodeInfoEntity("1", "Pilot"))
            )
            val operation = CharacterQuery(characterId)
            val response: ApolloResponse<CharacterQuery.Data> = ApolloResponse.Builder(
                operation = operation,
                requestUuid = UUID.randomUUID(),
                data = null
            ).errors(listOf(Error.Builder("Error").build())).build()
            coEvery { apolloClient.query(operation).execute() } returns response
            coEvery { characterDao.getCharacterDetailWithEpisodes(characterId) } returns characterDetailWithEpisodes

            // WHEN
            val result = repository.getCharacterDetail(characterId)

            // THEN
            assertEquals(Result.Success(characterDetailWithEpisodes.toCharacterDetail()), result)
        }

        @Test
        @DisplayName("When getCharacterDetail is called and remote fails and not in db, Then return error")
        fun `When getCharacterDetail is called and remote fails and not in db, Then return error`() = runTest {
            // GIVEN
            val characterId = "1"
            val operation = CharacterQuery(characterId)
            val error = "Network Error"
            val response: ApolloResponse<CharacterQuery.Data> = ApolloResponse.Builder(
                operation = operation,
                requestUuid = UUID.randomUUID(),
                data = null
            ).errors(listOf(Error.Builder(error).build())).build()
            coEvery { apolloClient.query(operation).execute() } returns response
            coEvery { characterDao.getCharacterDetailWithEpisodes(characterId) } returns null

            // WHEN
            val result = repository.getCharacterDetail(characterId)

            // THEN
            assertEquals(Result.Error(error), result)
        }
    }
}

private fun CharacterDetailWithEpisodes.toCharacterDetail(): CharacterDetail {
    return CharacterDetail(
        id = characterDetail.id,
        name = characterDetail.name,
        image = characterDetail.image,
        status = characterDetail.status,
        species = characterDetail.species,
        location = LocationInfo(
            id = location.id,
            name = location.name,
            dimension = location.dimension
        ),
        origin = OriginInfo(
            id = origin.id,
            name = origin.name
        ),
        episode = episodes.map { EpisodeInfo(it.id, it.name) }
    )
}
