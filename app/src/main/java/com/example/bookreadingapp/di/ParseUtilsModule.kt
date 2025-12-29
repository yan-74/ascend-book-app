package com.example.bookreadingapp.di

import com.example.bookreadingapp.data.utils.IParseUtils
import com.example.bookreadingapp.data.utils.ParseUtils
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ParseUtilsModule {

    @Binds
    @Singleton
    abstract fun bindParseUtils(parseUtils: ParseUtils): IParseUtils
}