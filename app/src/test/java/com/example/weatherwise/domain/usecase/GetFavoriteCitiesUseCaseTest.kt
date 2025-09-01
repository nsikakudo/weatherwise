package com.example.weatherwise.domain.usecase

import com.example.weatherwise.data.local.FavoriteCityEntity
import com.example.weatherwise.domain.repository.WeatherRepository
import com.example.weatherwise.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.junit.Assert.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class GetFavoriteCitiesUseCaseTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Mock
    private lateinit var mockRepository: WeatherRepository

    private lateinit var getFavoriteCitiesUseCase: GetFavoriteCitiesUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        getFavoriteCitiesUseCase = GetFavoriteCitiesUseCase(mockRepository)
    }

    @Test
    fun `invoke returns flow of favorite cities from repository`() = runTest {
        val favoriteCities = listOf(
            FavoriteCityEntity("London"),
            FavoriteCityEntity("Paris")
        )
        `when`(mockRepository.getFavoriteCities()).thenReturn(flowOf(favoriteCities))

        val result = getFavoriteCitiesUseCase().first()

        assertEquals(favoriteCities, result)
    }

    @Test
    fun `invoke returns empty flow when no favorite cities`() = runTest {
        val emptyCities = emptyList<FavoriteCityEntity>()
        `when`(mockRepository.getFavoriteCities()).thenReturn(flowOf(emptyCities))

        val result = getFavoriteCitiesUseCase().first()

        assertEquals(emptyCities, result)
    }
}