package com.example.weatherwise.presentation.home

import com.example.weatherwise.data.local.FavoriteCityEntity
import com.example.weatherwise.domain.usecase.DeleteFavoriteCityUseCase
import com.example.weatherwise.domain.usecase.GetFavoriteCitiesUseCase
import com.example.weatherwise.domain.usecase.SaveFavoriteCityUseCase
import com.example.weatherwise.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.ArgumentMatchers.anyString
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var getFavoriteCitiesUseCase: GetFavoriteCitiesUseCase

    @Mock
    private lateinit var saveFavoriteCityUseCase: SaveFavoriteCityUseCase

    @Mock
    private lateinit var deleteFavoriteCityUseCase: DeleteFavoriteCityUseCase

    private lateinit var viewModel: HomeViewModel

    private val favoriteCitiesFlow = MutableStateFlow(emptyList<FavoriteCityEntity>())

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        `when`(getFavoriteCitiesUseCase.invoke()).thenReturn(favoriteCitiesFlow)

        viewModel = HomeViewModel(
            getFavoriteCitiesUseCase,
            saveFavoriteCityUseCase,
            deleteFavoriteCityUseCase
        )
    }

    @Test
    fun `onCityInputChange updates cityInput correctly`() {
        val newCity = "Paris"
        viewModel.onCityInputChange(newCity)
        assertEquals(newCity, viewModel.cityInput)
    }

    @Test
    fun `saveFavoriteCity adds new city to favorites and shows snackbar`() = runTest {
        val newCity = "London"
        viewModel.onCityInputChange(newCity)
        viewModel.saveFavoriteCity()

        advanceUntilIdle()
        verify(saveFavoriteCityUseCase).invoke(newCity)
        assertTrue(viewModel.showFavoriteSnackbar)
    }

    @Test
    fun `saveFavoriteCity does not call use case for existing city but shows snackbar`() = runTest {
        val existingCity = "Paris"

        favoriteCitiesFlow.value = listOf(FavoriteCityEntity(existingCity))
        advanceUntilIdle()

        viewModel.onCityInputChange(existingCity)
        viewModel.saveFavoriteCity()

        advanceUntilIdle()

        verify(saveFavoriteCityUseCase, never()).invoke(existingCity)
        assertTrue(viewModel.showFavoriteSnackbar)
    }

    @Test
    fun `saveFavoriteCity does not call use case for existing city (case insensitive) but shows snackbar`() = runTest {
        val existingCityInDb = "london"
        val userTypedCity = "London"
        favoriteCitiesFlow.value = listOf(FavoriteCityEntity(existingCityInDb))
        advanceUntilIdle() 

        viewModel.onCityInputChange(userTypedCity)
        viewModel.saveFavoriteCity()

        advanceUntilIdle()

        verify(saveFavoriteCityUseCase, never()).invoke(userTypedCity)

        assertTrue(viewModel.showFavoriteSnackbar)
    }

    @Test
    fun `saveFavoriteCity does nothing if city input is blank`() = runTest {
        viewModel.onCityInputChange("")
        viewModel.saveFavoriteCity()

        advanceUntilIdle()

        verify(saveFavoriteCityUseCase, never()).invoke(anyString())
        assertFalse(viewModel.showFavoriteSnackbar)
    }

    @Test
    fun `onFavoriteCitySelected updates cityInput`() {
        val selectedCity = "Delta"
        viewModel.onFavoriteCitySelected(selectedCity)
        assertEquals(selectedCity, viewModel.cityInput)
    }

    @Test
    fun `deleteFavoriteCity calls use case with correct city name`() = runTest {
        val cityToDelete = "Uyo"
        viewModel.deleteFavoriteCity(cityToDelete)
        advanceUntilIdle()
        verify(deleteFavoriteCityUseCase).invoke(cityToDelete)
    }

    @Test
    fun `initial favorite cities populate cityInput if empty`() = runTest {
        val initialCities = listOf(FavoriteCityEntity("FirstCity"), FavoriteCityEntity("SecondCity"))
        favoriteCitiesFlow.value = initialCities
        advanceUntilIdle()

        assertEquals(initialCities.first().cityName, viewModel.cityInput)
        assertEquals(initialCities, viewModel.favoriteCities)
    }

    @Test
    fun `initial favorite cities do not populate cityInput if already set by user`() = runTest {
        val userTypedCity = "UserTypedCity"
        viewModel.onCityInputChange(userTypedCity)

        val initialCities = listOf(FavoriteCityEntity("FirstCity"))
        favoriteCitiesFlow.value = initialCities
        advanceUntilIdle()

        assertEquals(userTypedCity, viewModel.cityInput)
        assertEquals(initialCities, viewModel.favoriteCities)
    }

    @Test
    fun `favoriteCities state updates when flow emits new values`() = runTest {
        val cities1 = listOf(FavoriteCityEntity("Lagos"))
        val cities2 = listOf(FavoriteCityEntity("Lagos"), FavoriteCityEntity("Abuja"))

        favoriteCitiesFlow.value = cities1
        advanceUntilIdle()
        assertEquals(cities1, viewModel.favoriteCities)

        favoriteCitiesFlow.value = cities2
        advanceUntilIdle()
        assertEquals(cities2, viewModel.favoriteCities)
    }

    @Test
    fun `dismissFavoriteSnackbar sets showFavoriteSnackbar to false`() {
        viewModel.showFavoriteSnackbar = true
        viewModel.dismissFavoriteSnackbar()
        assertFalse(viewModel.showFavoriteSnackbar)
    }
}