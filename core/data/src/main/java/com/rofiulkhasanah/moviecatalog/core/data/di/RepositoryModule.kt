package com.rofiulkhasanah.moviecatalog.core.data.di

import com.rofiulkhasanah.moviecatalog.core.data.repository.GenreRepositoryImpl
import com.rofiulkhasanah.moviecatalog.core.data.repository.MovieRepositoryImpl
import com.rofiulkhasanah.moviecatalog.core.domain.repository.GenreRepository
import com.rofiulkhasanah.moviecatalog.core.domain.repository.MovieRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal interface RepositoryModule {
    @Binds
    fun bindGenreRepository(impl: GenreRepositoryImpl): GenreRepository

    @Binds
    fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository
}