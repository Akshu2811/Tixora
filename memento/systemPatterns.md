# System Patterns: Tixora

This document describes the architectural patterns and design decisions for the Tixora application.

## Architecture: Monolithic

Tixora is designed as a classic **monolithic application**. All features and functionalities are developed and deployed as a single, self-contained unit. This architecture was chosen for its simplicity in development, testing, and deployment, making it an ideal starting point for the project.

The application follows a standard **layered architecture**, which separates concerns into distinct layers:

```mermaid
graph TD
    A[Client] --> B(Controller Layer);
    B -- DTOs --> C(Service Layer);
    C --> D(Repository Layer);
    D --> E(Database);
```

### Layers

1.  **Controller Layer (`com.tixora.controller`)**
    -   **Responsibility**: Handles incoming HTTP requests, parses request bodies into DTOs, and delegates business logic to the Service Layer. It also maps domain objects to DTOs for the response.
    -   **Components**: Spring MVC REST Controllers (`@RestController`).
    -   **Example**: `BookingController.java` handles API endpoints related to creating and managing bookings using `BookingRequestDTO` and `BookingResponseDTO`.

2.  **DTO Layer (`com.tixora.dto`)**
    -   **Responsibility**: Provides Data Transfer Objects to decouple the API layer from the domain models. This prevents exposing internal entities directly to the client.
    -   **Components**: Plain Old Java Objects (POJOs).
    -   **Example**: `BookingRequestDTO.java`, `BookingResponseDTO.java`.

3.  **Service Layer (`com.tixora.service`)**
    -   **Responsibility**: Contains the core business logic of the application. It orchestrates calls to the Repository Layer to perform operations.
    -   **Components**: Spring Services (`@Service`).
    -   **Example**: `BookingService.java` implements the logic for booking seats, calculating prices, and handling concurrency. `PaymentService.java` handles payment processing. `NotificationService.java` handles sending notifications (e.g., email confirmations).

4.  **Repository Layer (`com.tixora.repository`)**
    -   **Responsibility**: Manages data access and persistence. It provides an abstraction over the database.
    -   **Components**: Spring Data JPA Repositories (interfaces extending `JpaRepository`).
    -   **Example**: `BookingRepository.java` handles all database operations related to the `Booking` entity.

5.  **Model/Domain Layer (`com.tixora.model`)**
    -   **Responsibility**: Represents the data structures and entities of the application. These are plain old Java objects (POJOs) annotated as JPA entities.
    -   **Components**: JPA Entities (`@Entity`).
    -   **Example**: `Booking.java`, `User.java`, `MovieShow.java`.

6.  **Exception Handling (`com.tixora.exception`)**
    -   **Responsibility**: Provides centralized exception handling for the application. It uses a `@ControllerAdvice` class to intercept exceptions thrown from any controller and translate them into consistent, user-friendly JSON error responses.
    -   **Components**: `GlobalExceptionHandler.java` handles custom exceptions like `UserNotFoundException` and `SeatUnavailableException`, mapping them to appropriate HTTP status codes (e.g., 404, 409).

## Future Evolution: Microservices

In the planned microservices architecture, the monolith will be decomposed into distinct services such as:

- **User Service**: Manage user registration, authentication, and profiles.
- **Movie Service**: Manage movie metadata, theaters, and showtimes.
- **Booking Service**: Handle seat reservations and booking lifecycle.
- **Payment Service**: Process payments and manage refunds.
- **Notification Service**: Manage and send all user notifications (email, SMS, etc.).

Each service will own its own database (Database-per-service pattern) and communicate via REST APIs or asynchronous messaging (RabbitMQ/Kafka).
