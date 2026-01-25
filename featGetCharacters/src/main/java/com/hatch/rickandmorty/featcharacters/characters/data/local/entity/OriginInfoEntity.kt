package com.hatch.rickandmorty.featcharacters.characters.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "origin_info")
data class OriginInfoEntity(
    @PrimaryKey
    val id: String,
    val name: String
)
