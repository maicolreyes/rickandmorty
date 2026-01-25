package com.hatch.rickandmorty.featcharacters.characters.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hatch.rickandmorty.featcharacters.characters.data.local.dao.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterEpisodeCrossRef
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.EpisodeInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.LocationInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.OriginInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character

@Database(
    entities = [
        Character::class,
        CharacterDetailEntity::class,
        LocationInfoEntity::class,
        OriginInfoEntity::class,
        EpisodeInfoEntity::class,
        CharacterEpisodeCrossRef::class
    ],
    version = 1
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
}
