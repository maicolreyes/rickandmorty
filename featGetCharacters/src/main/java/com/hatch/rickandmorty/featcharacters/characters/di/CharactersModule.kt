package com.hatch.rickandmorty.featcharacters.characters.di

import com.hatch.rickandmorty.featcharacters.characters.data.local.dao.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.data.repository.CharacterRepositoryImpl
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharacterDetailUseCase
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharactersUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object CharactersModule {

    @Provides
    fun provideGetCharactersUseCase(repository: CharacterRepository): GetCharactersUseCase {
        return GetCharactersUseCase(repository)
    }

    @Provides
    fun provideGetCharacterDetailUseCase(repository: CharacterRepository): GetCharacterDetailUseCase {
        return GetCharacterDetailUseCase(repository)
    }

    @Provides
    fun provideCharacterRepository(characterDao: CharacterDao): CharacterRepository {
        return CharacterRepositoryImpl(characterDao)
    }
}
