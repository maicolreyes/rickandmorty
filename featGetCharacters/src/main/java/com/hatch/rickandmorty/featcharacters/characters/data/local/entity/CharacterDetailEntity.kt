package com.hatch.rickandmorty.featcharacters.characters.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "character_detail",
)
data class CharacterDetailEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val image: String,
    val status: String,
    val species: String,
    val locationId: String,
    val originId: String
)
