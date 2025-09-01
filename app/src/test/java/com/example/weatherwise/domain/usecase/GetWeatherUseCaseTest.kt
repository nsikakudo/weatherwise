package com.example.weatherwise.domain.usecase

import com.example.weatherwise.core.util.Resource
import com.example.weatherwise.domain.model.WeatherInfo
import com.example.weatherwise.domain.repository.WeatherRepository
import com.example.weatherwise.presentation.weatherdetail.WeatherUiState
import com.example.weatherwise.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class GetWeatherUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var mockRepository: WeatherRepository

    private lateinit var getWeatherUseCase: GetWeatherUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        getWeatherUseCase = GetWeatherUseCase(mockRepository)
    }

    @Test
    fun `invoke returns WeatherUiState Success when repository returns Success`() = runTest {
        val weatherInfo = WeatherInfo("London", "clear sky", 25.0)
        `when`(mockRepository.getWeatherForCity("London")).thenReturn(Resource.Success(weatherInfo))

        val result = getWeatherUseCase("London")

        assertTrue(result is WeatherUiState.Success)
        assertEquals(weatherInfo, (result as WeatherUiState.Success).data)
    }

    @Test
    fun `invoke returns WeatherUiState Error when repository returns Error with message`() = runTest {
        val errorMessage = "City not found"
        `when`(mockRepository.getWeatherForCity("Unknown")).thenReturn(Resource.Error(errorMessage))

        val result = getWeatherUseCase("Unknown")

        assertTrue(result is WeatherUiState.Error)
        assertEquals(errorMessage, (result as WeatherUiState.Error).message)
    }

    @Test
    fun `invoke returns WeatherUiState Error when repository returns Error with null message`() = runTest {
        `when`(mockRepository.getWeatherForCity("Unknown")).thenReturn(Resource.Error(null))

        val result = getWeatherUseCase("Unknown")

        assertTrue(result is WeatherUiState.Error)
        assertEquals("Unknown error", (result as WeatherUiState.Error).message)
    }

    @Test
    fun `invoke returns WeatherUiState Error when repository returns Success with null data`() = runTest {
        `when`(mockRepository.getWeatherForCity("CityWithNoData")).thenReturn(Resource.Success(null))

        val result = getWeatherUseCase("CityWithNoData")

        assertTrue(result is WeatherUiState.Error)
        assertEquals("No weather data for CityWithNoData", (result as WeatherUiState.Error).message)
    }
}