package com.example.weatherwise.presentation.weatherDetail

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.example.weatherwise.domain.model.WeatherInfo
import com.example.weatherwise.domain.usecase.GetWeatherUseCase
import com.example.weatherwise.presentation.weatherdetail.WeatherDetailViewModel
import com.example.weatherwise.presentation.weatherdetail.WeatherUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class WeatherDetailViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getWeatherUseCase: GetWeatherUseCase
    private lateinit var savedStateHandle: SavedStateHandle

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getWeatherUseCase = mock()
        savedStateHandle = SavedStateHandle(mapOf("cityName" to "London"))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `fetchWeather sets uiState to Success when use case returns Success`() = runTest {
        val fakeWeatherInfo = WeatherInfo(
            cityName = "London",
            description = "Clear sky",
            temperature = 25.0
        )
        whenever(getWeatherUseCase("London")).thenReturn(WeatherUiState.Success(fakeWeatherInfo))

        val viewModel = WeatherDetailViewModel(getWeatherUseCase, savedStateHandle)

        advanceUntilIdle()

        assert(viewModel.uiState is WeatherUiState.Success)
        val successState = viewModel.uiState as WeatherUiState.Success
        assert(successState.data.cityName == "London")
        assert(successState.data.description == "Clear sky")
    }

    @Test
    fun `fetchWeather sets uiState to Error when use case returns Error`() = runTest {
        whenever(getWeatherUseCase("London")).thenReturn(WeatherUiState.Error("City not found"))

        val viewModel = WeatherDetailViewModel(getWeatherUseCase, savedStateHandle)

        advanceUntilIdle()

        assert(viewModel.uiState is WeatherUiState.Error)
        val errorState = viewModel.uiState as WeatherUiState.Error
        assert(errorState.message == "City not found")
    }

    @Test
    fun `invalid city name sets uiState to Error immediately`() = runTest {
        val invalidSavedState = SavedStateHandle(mapOf("cityName" to ""))

        val viewModel = WeatherDetailViewModel(getWeatherUseCase, invalidSavedState)

        assert(viewModel.uiState is WeatherUiState.Error)
        val errorState = viewModel.uiState as WeatherUiState.Error
        assert(errorState.message == "Invalid or missing city name.")
    }
}
