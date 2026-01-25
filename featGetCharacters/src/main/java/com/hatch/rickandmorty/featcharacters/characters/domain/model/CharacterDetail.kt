package com.hatch.rickandmorty.featcharacters.characters.domain.model

data class CharacterDetail(
    val id: String,
    val name: String,
    val image: String,
    val status: String,
    val species: String,
    val location: LocationInfo,
    val origin: OriginInfo,
    val episode: List<EpisodeInfo>
)

data class LocationInfo(
    val id: String,
    val name: String,
    val dimension: String
)

data class OriginInfo(
    val id: String,
    val name: String
)

data class EpisodeInfo(
    val id: String,
    val name: String
)
