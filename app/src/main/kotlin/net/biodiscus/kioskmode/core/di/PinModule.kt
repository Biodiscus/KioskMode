package net.biodiscus.kioskmode.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.biodiscus.kioskmode.core.pin.DataStorePinRepository
import net.biodiscus.kioskmode.core.pin.PinRepository

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PinModule {

    @Binds
    abstract fun bindPinRepository(repository: DataStorePinRepository): PinRepository
}
