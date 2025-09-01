package com.example.weatherwise.di

import android.app.Application
import androidx.room.Room
import com.example.weatherwise.data.local.AppDatabase
import com.example.weatherwise.data.local.FavoriteCityDao
import com.example.weatherwise.core.services.WeatherApiService
import com.example.weatherwise.domain.usecase.GetWeatherUseCase
import com.example.weatherwise.domain.usecase.SaveFavoriteCityUseCase
import com.example.weatherwise.BuildConfig
import com.example.weatherwise.core.network.ConnectivityNetworkMonitor
import com.example.weatherwise.core.network.NetworkMonitor
import com.example.weatherwise.core.services.interceptor.AuthInterceptor
import com.example.weatherwise.data.repository.WeatherRepositoryImpl
import com.example.weatherwise.domain.repository.WeatherRepository
import com.example.weatherwise.domain.usecase.DeleteFavoriteCityUseCase
import com.example.weatherwise.domain.usecase.GetFavoriteCitiesUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @LoggingInterceptorOkHttp
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        @LoggingInterceptorOkHttp loggingInterceptor: HttpLoggingInterceptor,
        apiKeyInterceptor: AuthInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(apiKeyInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideWeatherApiService(okHttpClient: OkHttpClient, @BaseUrl baseUrl: String): WeatherApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideAppDatabase(app: Application): AppDatabase =
        Room.databaseBuilder(app, AppDatabase::class.java, "weather_db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideFavoriteCityDao(db: AppDatabase): FavoriteCityDao = db.favoriteCityDao()

    @Provides
    @Singleton
    fun provideWeatherRepository(
        apiService: WeatherApiService,
        favoriteCityDao: FavoriteCityDao,
        networkMonitor: NetworkMonitor
    ): WeatherRepository = WeatherRepositoryImpl(apiService, favoriteCityDao, networkMonitor)

    @Provides
    @Singleton
    fun provideNetworkMonitor(app: Application): NetworkMonitor {
        return ConnectivityNetworkMonitor(app.applicationContext)
    }

    @Provides fun provideGetWeatherUseCase(repository: WeatherRepository) = GetWeatherUseCase(repository)
    @Provides fun provideSaveFavoriteCityUseCase(repository: WeatherRepository) = SaveFavoriteCityUseCase(repository)
    @Provides fun provideGetFavoriteCitiesUseCase(repository: WeatherRepository) = GetFavoriteCitiesUseCase(repository)
    @Provides fun provideDeleteFavoriteCityUseCase(repository: WeatherRepository) = DeleteFavoriteCityUseCase(repository)

    @Provides
    @Singleton
    @ApiKey
    fun provideApiKey(): String = BuildConfig.API_KEY

    @Provides
    @Singleton
    @BaseUrl
    fun provideBaseUrl(): String = BuildConfig.BASE_URL
}