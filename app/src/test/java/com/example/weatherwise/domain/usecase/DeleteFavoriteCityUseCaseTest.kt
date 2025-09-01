package com.example.weatherwise.domain.usecase

import com.example.weatherwise.domain.repository.WeatherRepository
import com.example.weatherwise.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class DeleteFavoriteCityUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var mockRepository: WeatherRepository

    private lateinit var deleteFavoriteCityUseCase: DeleteFavoriteCityUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        deleteFavoriteCityUseCase = DeleteFavoriteCityUseCase(mockRepository)
    }

    @Test
    fun `invoke calls repository deleteFavoriteCity with correct city name`() = runTest {
        val cityName = "Berlin"
        deleteFavoriteCityUseCase(cityName)
        verify(mockRepository).deleteFavoriteCity(cityName)
    }
}