package com.hatch.rickandmorty.featcharacters.characters.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterDetailWithEpisodes
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.CharacterEpisodeCrossRef
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.EpisodeInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.LocationInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.data.local.entity.OriginInfoEntity
import com.hatch.rickandmorty.featcharacters.characters.domain.model.Character

@Dao
interface CharacterDao {

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertCharacters(characters: List<Character>)

    @Query("SELECT * FROM characters")
    suspend fun getCharacters(): List<Character>

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertCharacterDetail(characterDetail: CharacterDetailEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertLocationInfo(locationInfo: LocationInfoEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertOriginInfo(originInfo: OriginInfoEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertEpisodeInfos(episodeInfos: List<EpisodeInfoEntity>)

    @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
    suspend fun insertCharacterEpisodeCrossRefs(crossRefs: List<CharacterEpisodeCrossRef>)

    @Transaction
    @Query("SELECT * FROM character_detail WHERE id = :characterId")
    suspend fun getCharacterDetailWithEpisodes(characterId: String): CharacterDetailWithEpisodes?
}
