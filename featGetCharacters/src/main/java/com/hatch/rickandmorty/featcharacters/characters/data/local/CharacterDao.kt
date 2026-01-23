package com.hatch.rickandmorty.featcharacters.characters.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character

@Dao
interface CharacterDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCharacters(characters: List<Character>)

    @Query("SELECT * FROM characters")
    suspend fun getCharacters(): List<Character>
}
