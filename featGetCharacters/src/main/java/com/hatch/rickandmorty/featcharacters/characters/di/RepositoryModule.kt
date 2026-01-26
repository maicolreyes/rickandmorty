package com.hatch.rickandmorty.featcharacters.characters.di

import com.apollographql.apollo.ApolloClient
import com.hatch.rickandmorty.featcharacters.characters.data.local.dao.CharacterDao
import com.hatch.rickandmorty.featcharacters.characters.data.repository.CharacterRepositoryImpl
import com.hatch.rickandmorty.featcharacters.characters.domain.repository.CharacterRepository
import com.hatch.rickandmorty.network.apolloClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideCharacterRepository(
        characterDao: CharacterDao,
        apolloClient: ApolloClient
    ): CharacterRepository {
        return CharacterRepositoryImpl(characterDao, apolloClient)
    }

    @Provides
    @Singleton
    fun provideApolloClient(): ApolloClient {
        return apolloClient
    }
}