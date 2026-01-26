package com.hatch.rickandmorty.featcharacters.characters.domain.usecase

import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class GetCharactersUseCaseTest {

    private lateinit var repository: CharacterRepository
    private lateinit var useCase: GetCharactersUseCase

    @BeforeEach
    fun setUp() {
        repository = mockk()
        useCase = GetCharactersUseCase(repository)
    }

    @Nested
    @DisplayName("Given get characters is successful")
    inner class GetCharactersSuccessful {

        @Test
        @DisplayName("When use case is invoked, Then return a list of characters")
        fun `When use case is invoked, Then return a list of characters`() = runTest {
            // GIVEN
            val characters = listOf(Character("1", "Rick", "", "", ""))
            coEvery { repository.getCharacters(1) } returns Result.Success(characters)

            // WHEN
            val result = useCase(1)

            // THEN
            assertEquals(Result.Success(characters), result)
        }
    }

    @Nested
    @DisplayName("Given get characters fails")
    inner class GetCharactersFails {

        @Test
        @DisplayName("When use case is invoked, Then return an error")
        fun `When use case is invoked, Then return an error`() = runTest {
            // GIVEN
            coEvery { repository.getCharacters(1) } returns Result.Error("Error")

            // WHEN
            val result = useCase(1)

            // THEN
            assertEquals(Result.Error("Error"), result)
        }
    }
}
