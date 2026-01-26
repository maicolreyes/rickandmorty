package com.hatch.rickandmorty.featcharacters.characters.di

import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.featcharacters.characters.domain.usecase.GetCharacterDetailUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent

@Module
@InstallIn(ViewModelComponent::class)
object CharacterDetailModule {
    @Provides
    fun provideGetCharacterDetailUseCase(repository: CharacterRepository): GetCharacterDetailUseCase {
        return GetCharacterDetailUseCase(repository)
    }
}
