package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun RickAndMortyNavGraph() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "characters") {
        composable("characters") {
            CharactersScreen(
                onCharacterClick = { characterId ->
                    navController.navigate("characterDetail/$characterId")
                }
            )
        }
        composable(
            "characterDetail/{characterId}",
            arguments = listOf(navArgument("characterId") { type = NavType.StringType })
        ) { backStackEntry ->
            val characterId = backStackEntry.arguments?.getString("characterId")
            if (characterId != null) {
                CharacterDetailScreen(
                    characterId = characterId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
