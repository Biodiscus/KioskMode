package net.biodiscus.kioskmode.core.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import net.biodiscus.kioskmode.core.settings.ApiTokenRepository
import net.biodiscus.kioskmode.core.settings.DataStoreApiTokenRepository
import net.biodiscus.kioskmode.core.settings.DataStoreSettingsRepository
import net.biodiscus.kioskmode.core.settings.SettingsRepository

private const val SETTINGS_DATA_STORE_NAME = "settings"

@Module
@InstallIn(SingletonComponent::class)
internal abstract class SettingsModule {

    @Binds
    abstract fun bindSettingsRepository(repository: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindApiTokenRepository(repository: DataStoreApiTokenRepository): ApiTokenRepository

    companion object {
        @Provides
        @Singleton
        fun provideSettingsDataStore(@ApplicationContext context: Context): DataStore<Preferences> =
            PreferenceDataStoreFactory.create(
                produceFile = { context.preferencesDataStoreFile(SETTINGS_DATA_STORE_NAME) },
            )
    }
}
