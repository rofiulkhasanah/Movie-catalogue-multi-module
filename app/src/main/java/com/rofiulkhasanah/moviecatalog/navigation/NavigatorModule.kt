package com.rofiulkhasanah.moviecatalog.navigation

import com.rofiulkhasanah.moviecatalog.core.ui.navigation.Navigator
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ActivityComponent

@Module
@InstallIn(ActivityComponent::class)
interface NavigatorModule {
    @Binds
    fun bindNavigator(impl: NavigatorImpl): Navigator
}