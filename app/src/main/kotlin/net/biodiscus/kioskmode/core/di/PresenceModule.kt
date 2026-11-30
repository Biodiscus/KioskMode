package net.biodiscus.kioskmode.core.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import net.biodiscus.kioskmode.core.presence.CameraPresenceDetector
import net.biodiscus.kioskmode.core.presence.PresenceDetector

@Module
@InstallIn(SingletonComponent::class)
internal abstract class PresenceModule {

    @Binds
    abstract fun bindPresenceDetector(detector: CameraPresenceDetector): PresenceDetector
}
