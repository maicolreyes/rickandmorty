package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character

@Composable
fun CharactersScreen() {
    val viewModel: CharactersViewModel = hiltViewModel<CharactersViewModel>()
    val characters = viewModel.characters.collectAsState().value
    CharactersList(characters = characters)
}

@Composable
private fun CharactersList(characters: List<Character>) {
    LazyColumn (
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        items(items = characters) { character ->
            Text(text = character.name)
        }
    }
}
