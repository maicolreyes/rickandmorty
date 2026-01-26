package com.hatch.rickandmorty.featcharacters.characters.ui

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.rememberAsyncImagePainter
import com.hatch.rickandmorty.featcharacters.characters.domain.model.CharacterDetail
import com.hatch.rickandmorty.featcharacters.characters.domain.model.EpisodeInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.LocationInfo
import com.hatch.rickandmorty.featcharacters.characters.domain.model.OriginInfo
import com.hatch.rickandmorty.featcharacters.characters.ui.theme.RickAndMortyTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailScreen(
    characterId: String,
    onBack: () -> Unit
) {
    val viewModel: CharacterDetailViewModel = hiltViewModel<CharacterDetailViewModel>()
    val uiState by viewModel.uiState.collectAsState()
    viewModel.getCharacterDetail(characterId)

    RickAndMortyTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        if (uiState is CharacterDetailUiState.Success) {
                            Text(text = (uiState as CharacterDetailUiState.Success).character.name)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (uiState is CharacterDetailUiState.Success) {
                            val character = (uiState as CharacterDetailUiState.Success).character
                            val context = LocalContext.current
                            IconButton(onClick = {
                                val sendIntent: Intent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(
                                        Intent.EXTRA_TEXT,
                                        "Character: ${character.name}\n" +
                                                "Status: ${character.status}\n" +
                                                "Species: ${character.species}\n" +
                                                "Origin: ${character.origin.name}\n" +
                                                "Location: ${character.location.name}\n" +
                                                "Number of episodes: ${character.episode.size}"
                                    )
                                    type = "text/plain"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, null)
                                context.startActivity(shareIntent)
                            }) {
                                Icon(Icons.Default.Share, contentDescription = "Share")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF212121),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            },
            containerColor = Color(0xFF212121)
        ) { paddingValues ->
            Box(modifier = Modifier.padding(paddingValues)) {
                when (uiState) {
                    is CharacterDetailUiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center).testTag("loadingIndicator"))
                    }
                    is CharacterDetailUiState.Success -> {
                        val character = (uiState as CharacterDetailUiState.Success).character
                        CharacterDetailContent(character, modifier = Modifier.testTag("characterContent"))
                    }
                    is CharacterDetailUiState.Error -> {
                        val message = (uiState as CharacterDetailUiState.Error).message
                        Text(text = message, color = Color.White, modifier = Modifier.align(Alignment.Center))
                    }
                }
            }
        }
    }
}

@Composable
fun CharacterDetailContent(character: CharacterDetail, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(shape = RoundedCornerShape(16.dp)) {
                    Image(
                        painter = rememberAsyncImagePainter(character.image),
                        contentDescription = character.name,
                        modifier = Modifier.size(300.dp),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("characterName")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (character.status) {
                                    "Alive" -> Color.Green
                                    "Dead" -> Color.Red
                                    else -> Color.Gray
                                }
                            )
                    )
                    Text(
                        text = character.status,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                InfoCard("Species", character.species)
                Spacer(modifier = Modifier.height(16.dp))
                InfoCard("Origin", character.origin.name)
                Spacer(modifier = Modifier.height(16.dp))
                InfoCard("Location", character.location.name)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Episodes (${character.episode.size})",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        items(character.episode) {
            EpisodeItem(it)
        }
    }
}

@Composable
fun InfoCard(title: String, value: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF424242))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title.uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
            Text(text = value, style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun EpisodeItem(episode: EpisodeInfo) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(text = "${episode.id} ${episode.name}", style = MaterialTheme.typography.bodyLarge, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF212121)
@Composable
fun CharacterDetailContentPreview() {
    RickAndMortyTheme {
        CharacterDetailContent(
            character = CharacterDetail(
                id = "1",
                name = "Rick Sanchez",
                image = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                status = "Alive",
                species = "Human",
                location = LocationInfo(id = "20", name = "Earth (Replacement Dimension)", dimension = "Replacement Dimension"),
                origin = OriginInfo(id = "1", name = "Earth (C-137)"),
                episode = listOf(
                    EpisodeInfo(id = "1", name = "Pilot"),
                    EpisodeInfo(id = "2", name = "Lawnmower Dog")
                )
            )
        )
    }
}
