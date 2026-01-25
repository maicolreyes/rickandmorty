package com.hatch.rickandmorty.featcharacters.characters.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "location_info")
data class LocationInfoEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val dimension: String
)
