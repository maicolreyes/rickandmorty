# Rick and Morty App

This is a simple Android application that displays a list of characters from the Rick and Morty API. It's built using modern Android development practices and showcases a clean, scalable architecture.

## Installation

To build and run the project, follow these steps:

1.  Clone the repository: `git clone https://github.com/your-username/rick-and-morty.git`
2.  Open the project in Android Studio.
3.  Build the project. This will automatically download all the necessary dependencies.
4.  Run the app on an emulator or a physical device.

## Technologies Used

*   **Kotlin**: The primary programming language for the project.
*   **Jetpack Compose**: For building the UI of the application.
*   **Hilt**: For dependency injection.
*   **Room**: For local data persistence.
*   **Apollo (GraphQL)**: For fetching data from the Rick and Morty API.
*   **Coil**: For image loading.
*   **MockK**: For mocking dependencies in tests.
*   **JUnit 5**: For unit testing.

## Architecture

The project follows a clean architecture pattern, with the following layers:

*   **Data**: This layer is responsible for fetching data from the network and the local database. It includes the Apollo client for network requests, the Room database for local storage, and the repository implementation.
*   **Domain**: This layer contains the business logic of the application. It includes the use cases that orchestrate the data flow between the data and presentation layers.
*   **Presentation (UI)**: This layer is responsible for displaying the data to the user. It includes the Composable screens and the view models that manage the UI state.

## Modularization

The project is divided into the following modules:

*   **app**: The main application module, which is responsible for launching the application.
*   **featGetCharacters**: A feature module that contains all the code related to the "get characters" feature. This includes the data, domain, and presentation layers for this feature.
*   **network**: A library module that provides the Apollo (GraphQL) client to the rest of the application.

## Important Frameworks

*   **Hilt**: Hilt is used for dependency injection throughout the application. It simplifies the process of providing dependencies to the different layers of the app.
*   **Apollo (GraphQL)**: Apollo is used to fetch data from the Rick and Morty GraphQL API. It provides a type-safe and efficient way to interact with the API.
*   **Room**: Room is used for local data persistence. It provides a simple and powerful way to store and query data on the device.

## Unit Tests

Unit tests have been added for the following classes:

*   `CharacterRepositoryImpl`: To verify that the repository correctly fetches data from the network and the local database.
*   `GetCharacterDetailUseCase`: To verify that the use case correctly orchestrates the data flow for fetching character details.
*   `CharacterDetailViewModel`: To verify that the view model correctly manages the UI state for the character detail screen.

## Automation Tests

Automation tests have been added for the following screens:

*   `CharactersScreen`: To verify that the screen correctly displays the list of characters and handles user interactions.
