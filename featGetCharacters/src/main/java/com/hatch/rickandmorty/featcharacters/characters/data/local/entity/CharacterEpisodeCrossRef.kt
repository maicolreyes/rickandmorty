package com.hatch.rickandmorty.featcharacters.characters.data.local.entity

import androidx.room.Entity

@Entity(primaryKeys = ["characterId", "episodeId"])
data class CharacterEpisodeCrossRef(
    val characterId: String,
    val episodeId: String
)
