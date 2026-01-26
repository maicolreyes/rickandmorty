package com.hatch.rickandmorty.featcharacters.characters.ui

import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.network.Result
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharactersUseCase
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

@ExperimentalCoroutinesApi
class CharactersViewModelTest {

    private lateinit var getCharactersUseCase: GetCharactersUseCase
    private lateinit var viewModel: CharactersViewModel
    private val testDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getCharactersUseCase = mockk()
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Nested
    @DisplayName("Given characters are loaded successfully")
    inner class LoadCharactersSuccessful {

        @Test
        @DisplayName("When view model is created, Then update state with characters")
        fun `When view model is created, Then update state with characters`() = runTest {
            // GIVEN
            val characters = listOf(Character("1", "Rick", "", "", ""))
            coEvery { getCharactersUseCase(1) } returns Result.Success(characters)

            // WHEN
            viewModel = CharactersViewModel(getCharactersUseCase)
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN
            val state = viewModel.uiState.value
            assertEquals(characters, state.characters)
            assertEquals(false, state.isLoading)
        }
    }

    @Nested
    @DisplayName("Given loading characters fails")
    inner class LoadCharactersFail {

        @Test
        @DisplayName("When view model is created, Then update state with error")
        fun `When view model is created, Then update state with error`() = runTest {
            // GIVEN
            coEvery { getCharactersUseCase(1) } returns Result.Error("Error")

            // WHEN
            viewModel = CharactersViewModel(getCharactersUseCase)
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN
            val state = viewModel.uiState.value
            assertEquals("Error", state.error)
            assertEquals(false, state.isLoading)
        }
    }
}
