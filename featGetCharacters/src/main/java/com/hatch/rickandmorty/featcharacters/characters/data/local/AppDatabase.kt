package com.hatch.rickandmorty.featcharacters.characters.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character

@Database(entities = [Character::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun characterDao(): CharacterDao
}
