package com.hatch.rickandmorty.featcharacters.characters.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character
import com.hatch.rickandmorty.featcharacters.characters.ui.theme.RickAndMortyTheme

@Composable
fun CharactersScreen(onCharacterClick: (String) -> Unit) {
    val viewModel: CharactersViewModel = hiltViewModel<CharactersViewModel>()
    val uiState by viewModel.uiState.collectAsState()

    RickAndMortyTheme {
        Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            if (uiState.characters.isEmpty() && uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center).testTag("loadingIndicator"))
            } else if (uiState.error != null) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = uiState.error ?: "Unknown Error",
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { viewModel.loadNextPage() }) {
                        Text(text = "Retry")
                    }
                }
            } else {
                CharactersList(
                    characters = uiState.characters,
                    onCharacterClick = onCharacterClick,
                    onLoadMore = viewModel::loadNextPage,
                    isLoading = uiState.isLoading,
                    endReached = uiState.endReached
                )
            }
        }
    }
}

@Composable
private fun CharactersList(
    characters: List<Character>,
    onCharacterClick: (String) -> Unit,
    onLoadMore: () -> Unit,
    isLoading: Boolean,
    endReached: Boolean
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("charactersList"),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        itemsIndexed(items = characters) { index, character ->
            if (index == characters.size - 1 && !endReached && !isLoading) {
                onLoadMore()
            }
            CharacterCard(character = character, onCharacterClick = onCharacterClick)
        }
        if (isLoading) {
            item {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }
        }
    }
}

@Composable
private fun CharacterCard(
    character: Character,
    onCharacterClick: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onCharacterClick(character.id) },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Image(
                    painter = rememberAsyncImagePainter(character.image),
                    contentDescription = null,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                StatusDot(status = character.status)
            }
            Column(
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${character.species} • ${character.status}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun StatusDot(status: String) {
    val color = when (status.lowercase()) {
        "alive" -> Color.Green
        "dead" -> Color.Red
        else -> Color.Black
    }
    Box(
        modifier = Modifier
            .padding(4.dp)
            .size(12.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Preview(showBackground = true)
@Composable
fun CharactersListPreview() {
    RickAndMortyTheme {
        CharactersList(
            characters = listOf(
                Character(
                    id = "1",
                    name = "Rick Sanchez",
                    image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                    status = "Alive",
                    species = "Human"
                ),
                Character(
                    id = "2",
                    name = "Morty Smith",
                    image = "https://rickandmortyapi.com/api/character/avatar/2.jpeg",
                    status = "Alive",
                    species = "Human"
                )
            ),
            onCharacterClick = {},
            onLoadMore = {},
            isLoading = false,
            endReached = false
        )
    }
}
