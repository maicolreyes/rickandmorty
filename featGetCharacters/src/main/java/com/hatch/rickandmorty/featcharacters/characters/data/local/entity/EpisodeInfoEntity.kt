package com.hatch.rickandmorty.featcharacters.characters.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "episode_info")
data class EpisodeInfoEntity(
    @PrimaryKey
    val id: String,
    val name: String
)
