package com.hatch.rickandmorty.featcharacters.characters.data.local.entity

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class CharacterDetailWithEpisodes(
    @Embedded val characterDetail: CharacterDetailEntity,
    @Relation(
        parentColumn = "locationId",
        entityColumn = "id"
    )
    val location: LocationInfoEntity,
    @Relation(
        parentColumn = "originId",
        entityColumn = "id"
    )
    val origin: OriginInfoEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(CharacterEpisodeCrossRef::class, parentColumn = "characterId", entityColumn = "episodeId")
    )
    val episodes: List<EpisodeInfoEntity>
)
