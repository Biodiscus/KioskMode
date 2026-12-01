package net.biodiscus.kioskmode.core.di

import android.content.Context
import android.net.ConnectivityManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import net.biodiscus.kioskmode.core.network.ConnectivityDeviceAddressProvider
import net.biodiscus.kioskmode.core.network.DeviceAddressProvider

@Module
@InstallIn(SingletonComponent::class)
internal abstract class NetworkModule {

    @Binds
    abstract fun bindDeviceAddressProvider(provider: ConnectivityDeviceAddressProvider): DeviceAddressProvider

    companion object {
        @Provides
        fun provideConnectivityManager(@ApplicationContext context: Context): ConnectivityManager =
            context.getSystemService(ConnectivityManager::class.java)
    }
}
