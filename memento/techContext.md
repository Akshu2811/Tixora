# Technical Context: Tixora

This document outlines the technology stack, dependencies, and technical configuration for the Tixora project.

## Core Technologies
- **Language**: Java 17
- **Framework**: Spring Boot 3.2.12
- **Build Tool**: Apache Maven

## Key Dependencies
- **`spring-boot-starter-web`**: Provides support for building web applications and RESTful services using Spring MVC. It includes an embedded Tomcat server by default.
- **`spring-boot-starter-data-jpa`**: Simplifies data access layers by using the Java Persistence API (JPA) with Hibernate as the default implementation.
- **`mysql-connector-j`**: The official JDBC driver for connecting to a MySQL database.
- **`lombok`**: A library that reduces boilerplate code for model and entity classes by automatically generating getters, setters, constructors, and more via annotations.
- **`org.eclipse.jdt.annotation`**: Provides annotations for null analysis, helping to prevent `NullPointerException`s at compile time.

## Build Configuration
- **Null Analysis**: The `maven-compiler-plugin` is configured to enable null analysis by default, treating all parameters and return values as non-null unless explicitly annotated with `@Nullable`.

## Database
- **Database**: MySQL (latest stable version)
- **Connection Method**: Spring Data JPA
- **Configuration**: The application is configured in `src/main/resources/application.properties` to connect to a local MySQL database with the following details:
  - **URL**: `jdbc:mysql://localhost:3306/tixora`
  - **Username**: `root`
  - **Password**: `root`
- **Schema Management**: `spring.jpa.hibernate.ddl-auto` is set to `update`, which means Hibernate will automatically update the database schema based on the entity models when the application starts.

## Development Environment
- The project is set up as a standard Maven project.
- It can be run as a Spring Boot application from any IDE that supports Java and Maven.
- The `spring-boot-maven-plugin` is configured to package the application as an executable JAR.
