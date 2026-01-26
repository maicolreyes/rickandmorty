package com.hatch.rickandmorty.featcharacters.characters.ui

import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.featcharacters.characters.domain.model.EpisodeInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.LocationInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.OriginInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharacterDetailUseCase
import com.hatch.rickandmorty.network.Result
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
class CharacterDetailViewModelTest {

    private lateinit var getCharacterDetailUseCase: GetCharacterDetailUseCase
    private lateinit var viewModel: CharacterDetailViewModel
    private val testDispatcher = StandardTestDispatcher()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getCharacterDetailUseCase = mockk()
        viewModel = CharacterDetailViewModel(getCharacterDetailUseCase)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    @DisplayName("Given the ViewModel is initialized, Then the initial UI state should be Loading")
    fun `Given ViewModel is initialized, Then initial UI state is Loading`() {
        // THEN
        assertEquals(CharacterDetailUiState.Loading, viewModel.uiState.value)
    }

    @Nested
    @DisplayName("Given the use case returns a successful result")
    inner class UseCaseSuccess {

        @Test
        @DisplayName("When getCharacterDetail is called, Then the UI state should be Success")
        fun `When getCharacterDetail is called, Then UI state should be Success`() = runTest {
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
            coEvery { getCharacterDetailUseCase(characterId) } returns Result.Success(characterDetail)

            // WHEN
            viewModel.getCharacterDetail(characterId)
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN
            assertEquals(CharacterDetailUiState.Success(characterDetail), viewModel.uiState.value)
        }
    }

    @Nested
    @DisplayName("Given the use case returns an error")
    inner class UseCaseError {

        @Test
        @DisplayName("When getCharacterDetail is called, Then the UI state should be Error")
        fun `When getCharacterDetail is called, Then UI state should be Error`() = runTest {
            // GIVEN
            val characterId = "1"
            val errorMessage = "Network Error"
            coEvery { getCharacterDetailUseCase(characterId) } returns Result.Error(errorMessage)

            // WHEN
            viewModel.getCharacterDetail(characterId)
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN
            assertEquals(CharacterDetailUiState.Error(errorMessage), viewModel.uiState.value)
        }
    }

    @Nested
    @DisplayName("Given the use case is in a loading state")
    inner class UseCaseLoading {

        @Test
        @DisplayName("When getCharacterDetail is called, Then the UI state should be Loading")
        fun `When getCharacterDetail is called, Then UI state should be Loading`() = runTest {
            // GIVEN
            val characterId = "1"
            coEvery { getCharacterDetailUseCase(characterId) } returns Result.Loading

            // WHEN
            viewModel.getCharacterDetail(characterId)
            testDispatcher.scheduler.advanceUntilIdle()

            // THEN
            assertEquals(CharacterDetailUiState.Loading, viewModel.uiState.value)
        }
    }
}
