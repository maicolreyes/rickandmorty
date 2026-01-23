package com.hatch.rickandmorty.featcharacters.characters.domain.model

data class Character(
    val id: String,
    val name: String,
    val image: String,
    val status: String,
    val species: String
)
