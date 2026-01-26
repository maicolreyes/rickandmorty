package com.hatch.rickandmorty.featcharacters.characters.domain.usecase

import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.featcharacters.characters.domain.model.EpisodeInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.LocationInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.OriginInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.network.Result
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class GetCharacterDetailUseCaseTest {

    private lateinit var repository: CharacterRepository
    private lateinit var useCase: GetCharacterDetailUseCase

    @BeforeEach
    fun setUp() {
        repository = mockk()
        useCase = GetCharacterDetailUseCase(repository)
    }

    @Nested
    @DisplayName("Given the repository returns a successful result")
    inner class RepositorySuccess {

        @Test
        @DisplayName("When the use case is invoked, Then return a success result with the character detail")
        fun `When use case is invoked, Then return success with character detail`() = runTest {
            // GIVEN
            val characterId = "1"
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
            coEvery { repository.getCharacterDetail(characterId) } returns Result.Success(characterDetail)

            // WHEN
            val result = useCase(characterId)

            // THEN
            assertEquals(Result.Success(characterDetail), result)
        }
    }

    @Nested
    @DisplayName("Given the repository returns an error")
    inner class RepositoryError {

        @Test
        @DisplayName("When the use case is invoked, Then return an error result")
        fun `When use case is invoked, Then return error`() = runTest {
            // GIVEN
            val characterId = "1"
            val errorMessage = "Network Error"
            coEvery { repository.getCharacterDetail(characterId) } returns Result.Error(errorMessage)

            // WHEN
            val result = useCase(characterId)

            // THEN
            assertEquals(Result.Error(errorMessage), result)
        }
    }
}
