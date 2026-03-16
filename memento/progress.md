# Progress: Tixora

This document tracks the development progress of the Tixora application.

## Current Status: Initialization

The project is in the initial setup phase. The foundational structure and documentation are being established.

## What Works
- The basic Spring Boot project structure is in place.
- The project is configured to connect to a MySQL database.
- Core Memento documentation has been created.
- The Booking API uses DTOs for requests and responses.
- Input validation is implemented for the Booking API with clear error handling.
- Centralized exception handling is implemented for custom business exceptions, providing consistent JSON error responses.
- Unit tests are in place for core services and the booking controller, including validation failures and custom exception scenarios.
- Transactional integrity is ensured for the booking process, with proper rollback on failures.
- **Structured Logging**: SLF4J logging is implemented in `BookingService`, `PaymentService`, and `NotificationService` to provide clear, structured logs for key business events and errors.
- **Null Safety**: Compile-time null analysis is enabled to enforce non-null contracts throughout the application, reducing the risk of `NullPointerException`s.
- **User Registration**: Implemented user registration with password hashing, validation and membership level support.
- **User Login**: Implemented user login with credential validation and exception handling.
- **User Management**: Implemented APIs to create, view, update, and delete user accounts, with corresponding service logic and unit tests.
- **Password Management**: Implemented an API to update user passwords, including validation and hashing.
- **Movie Management**: Implemented APIs to create, read, update, and delete movies, with corresponding service logic and unit tests.
- **Show Management**: Implemented APIs to create, read, update, and delete shows, and to fetch shows by movie, with corresponding service logic and unit tests.
- **Theatre Management**: Implemented APIs to create, read, update, and delete theatres, with corresponding service logic and unit tests.
- **Screen Management**: Implemented APIs to create, read, update, and delete screens, with corresponding service logic and unit tests.
- **Seat Locking**: Implemented an API to lock seats for a show, with corresponding service logic and unit tests.
- **Booking Confirmation**: Implemented an API to confirm a booking, with corresponding service logic and unit tests.
- **Seat Lock Cleanup**: Implemented a scheduled task to automatically release expired seat locks.
- **Booking Details API Enhancement**: Enhanced the `GET /bookings/{id}` API to include `totalAmount` and `bookingStatus`.
- **API Documentation**: Integrated Swagger for API documentation.

## What's Left to Build
- **Token-Based Authentication**: Implement token-based authentication to secure the application.
- **Resolve Null-Safety Issues**: Annotate nullable fields and resolve any warnings/errors from the new null analysis configuration.
- **Service Layer**: Implement the business logic for:
  - Showtime searching
  - Membership discount logic
- **Controller Layer**: Expose additional functionality via REST APIs.
- **Admin Features**: Implement the administrative functionalities outlined in the project brief.

## Known Issues
- No known issues at this time.
