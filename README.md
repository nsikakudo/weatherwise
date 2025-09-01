# WeatherWise

WeatherWise is an Android application built with Jetpack Compose that allows users to get current weather information for any city and save their favorite cities for quick access.

## Features

*   **Splash Screen**: A welcoming splash screen on app launch.
*   **City Weather Lookup**: Enter a city name to retrieve its current weather description and temperature.
*   **Detailed Weather View**: A dedicated screen displaying comprehensive weather information, including temperature, description, "feels like" temperature, and humidity.
*   **Favorite Cities**:
    *   Save frequently searched cities as favorites.
    *   Favorite cities list is displayed on the home screen.
    *   Homepage city input field is prepopulated with the first favorite city, if available.
    *   Option to delete favorite cities.
*   **Network Connectivity Monitoring**: Provides feedback to the user if there's no internet connection.

## Technical Requirements & Implementation

This project adheres to modern Android development best practices and the specified requirements:

*   **MVVM Architecture**: The application is structured using the Model-View-ViewModel architectural pattern, ensuring separation of concerns and testability.
*   **Jetpack Compose (Android)**: The UI is entirely built using Jetpack Compose, showcasing a declarative approach to UI development.
*   **SOLID Principles**:
    *   **Single Responsibility Principle (SRP)**: Classes and functions are designed to have a single, well-defined responsibility (e.g., `WeatherApiService` for API calls, `WeatherRepository` for data operations).
    *   **Open/Closed Principle (OCP)**: Achieved through interfaces and dependency injection, allowing extensions without modification of existing code.
    *   **Liskov Substitution Principle (LSP)**: `Resource` sealed class allows interchangeable handling of `Success`, `Error`, and `Loading` states.
    *   **Interface Segregation Principle (ISP)**: `WeatherApiService` is focused solely on weather API interactions. `NetworkMonitor` is a small, specific interface.
    *   **Dependency Inversion Principle (DIP)**: High-level modules (`ViewModels`, `UseCases`) depend on abstractions (`WeatherRepository`, `NetworkMonitor`) rather than concrete implementations.
*   **Dependency Injection (Hilt)**: Dagger Hilt is used for managing dependencies, making the codebase more modular, testable, and maintainable.
    *   `AppModule` provides all necessary dependencies like `OkHttpClient`, `Retrofit`, `Room Database`, `DAOs`, and `Repositories`.
    *   Qualifiers (`@ApiKey`, `@BaseUrl`, `@LoggingInterceptorOkHttp`) are used for distinguishing dependencies.
*   **API Integration (OpenWeatherMap)**:
    *   Uses Retrofit for making HTTP requests to the OpenWeatherMap API.
    *   OkHttp with a custom `AuthInterceptor` is used to automatically append the API key to requests.
    *   Error handling for API calls (network issues, HTTP errors) is implemented using a `safeApiCall` wrapper.
*   **Local Data Storage (Room Database)**:
    *   Room Persistence Library is used to store favorite cities locally.
    *   `FavoriteCityEntity` defines the schema for favorite cities.
    *   `FavoriteCityDao` provides methods for database interactions (insert, get, delete).
*   **Asynchronous Operations (Kotlin Coroutines & Flow)**:
    *   All asynchronous operations (network calls, database interactions) are handled using Kotlin Coroutines.
    *   `Flow` is utilized for observing changes in favorite cities and network connectivity.
*   **Navigation (Jetpack Compose Navigation)**: Manages app navigation between the Splash, Home, and Weather Detail screens.
*   **View Lifecycle**: Demonstrated through `LaunchedEffect` in `SplashScreen` and `HomeScreen` for side effects and `init` blocks in `ViewModels`.
*   **Unit Tests**: Comprehensive unit tests are provided for:
    *   `GetWeatherUseCase`
    *   `SaveFavoriteCityUseCase`
    *   `GetFavoriteCitiesUseCase`
    *   `DeleteFavoriteCityUseCase`
    *   `HomeViewModel`
    *   `WeatherDetailViewModel`
    *   Tests utilize Mockito and Coroutine Test utilities (`runTest`, `advanceUntilIdle`) for effective testing of asynchronous logic.

## Screenshots
![splash](https://github.com/user-attachments/assets/d97f0382-df88-4c45-b615-7ec563a4cde7)
![home_list](https://github.com/user-attachments/assets/b269985d-83f8-4f00-a174-6bade54d610d)
![empty](https://github.com/user-attachments/assets/d815faaf-4a96-4475-8b5d-4d388cfb1d96)
![details](https://github.com/user-attachments/assets/a97d3ed6-e35e-4097-9871-dc7b12252f0b)



  
