package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onChildAt
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.hatch.rickandmorty.featcharacters.HiltTestActivity
import com.hatch.rickandmorty.featcharacters.characters.di.CharactersModule
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharactersUseCase
import com.hatch.rickandmorty.network.Result
import dagger.hilt.android.testing.BindValue
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.UninstallModules
import io.mockk.coEvery
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@HiltAndroidTest
@UninstallModules(CharactersModule::class)
class CharactersScreenTest {

    @get:Rule(order = 0)
    val hiltRule = HiltAndroidRule(this)

    @get:Rule(order = 1)
    val composeTestRule = createAndroidComposeRule<HiltTestActivity>()

    @BindValue @JvmField
    val mockUseCase: GetCharactersUseCase = mockk()

    @Before
    fun setUp() {
        hiltRule.inject()
    }

    @Test
    fun testLoadingStateIsDisplayed() = runTest {
        // GIVEN
        coEvery { mockUseCase.invoke(any()) } returns Result.Loading

        // WHEN
        composeTestRule.setContent {
            CharactersScreen(onCharacterClick = { })
        }

        // THEN
        composeTestRule.onNodeWithTag("loadingIndicator").assertIsDisplayed()
    }

    @Test
    fun testSuccessStateIsDisplayed() = runTest {
        // GIVEN
        val characters = listOf(
            Character("1", "Rick Sanchez", "", "Alive", "Human"),
            Character("2", "Morty Smith", "", "Alive", "Human")
        )
        coEvery { mockUseCase(any()) } returns Result.Success(characters)

        // WHEN
        composeTestRule.setContent {
            CharactersScreen(onCharacterClick = { })
        }

        // THEN
        composeTestRule.onNodeWithTag("charactersList").onChildAt(0).assertExists()
        composeTestRule.onNodeWithTag("charactersList").onChildAt(0).assert(hasText("Rick Sanchez"))
        composeTestRule.onNodeWithTag("charactersList").onChildAt(1).assertExists()
        composeTestRule.onNodeWithTag("charactersList").onChildAt(1).assert(hasText("Morty Smith"))
    }

    @Test
    fun testErrorStateIsDisplayed() = runTest {
        // GIVEN
        val errorMessage = "Network Error"
        coEvery { mockUseCase(any()) } returns Result.Error(errorMessage)

        // WHEN
        composeTestRule.setContent {
            CharactersScreen(onCharacterClick = { })
        }

        // THEN
        composeTestRule.onNodeWithText("Network Error").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").assertIsDisplayed()
    }

    @Test
    fun testOnCharacterClickIsCalled() = runTest {
        // GIVEN
        val characters = listOf(Character("1", "Rick Sanchez", "", "Alive", "Human"))
        val onCharacterClick: (String) -> Unit = mockk(relaxed = true)
        coEvery { mockUseCase(any()) } returns Result.Success(characters)

        // WHEN
        composeTestRule.setContent {
            CharactersScreen(onCharacterClick = onCharacterClick)
        }
        composeTestRule.onNodeWithTag("charactersList").onChildAt(0).performClick()

        // THEN
        verify { onCharacterClick("1") }
    }
}
