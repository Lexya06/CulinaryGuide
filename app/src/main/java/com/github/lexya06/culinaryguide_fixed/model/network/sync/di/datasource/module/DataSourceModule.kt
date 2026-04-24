package com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.module

import com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource.RemoteDataSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.MyBackendSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.di.datasource.qualifier.SpoonacularSource
import com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource.MyBackendDataSourceImpl
import com.github.lexya06.culinaryguide_fixed.model.network.sync.datasource.SpoonacularDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataSourceModule {
    @Binds
    @SpoonacularSource
    abstract fun bindSpoonacular(impl: SpoonacularDataSourceImpl): RemoteDataSource
    @Binds @MyBackendSource
    abstract fun bindMyBackend(impl: MyBackendDataSourceImpl): RemoteDataSource
}