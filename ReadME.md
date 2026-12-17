# PayFlow

## 1. Project Overview

PayFlow is a Java Spring Boot application designed to simulate a digital payment processing system.

It allows administrators to create payment requests and users to view and manage their payment requests through a web interface. The application also provides REST API endpoints for accessing application data.

The project focuses on backend development, database management, authentication, REST API design, and payment lifecycle management.

**Educational project – no real money or transactions are processed.**

## 2. Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Main programming language |
| Spring Boot | Application framework |
| Spring MVC | Web request handling and routing |
| Thymeleaf | Server-side HTML rendering |
| Spring Security | Authentication and authorization |
| OAuth2 | Google and GitHub authentication |
| Spring Data JPA | Database access and persistence |
| Hibernate | ORM (Object-Relational Mapping) |
| PostgreSQL | Relational database |
| Flyway | Database schema migrations |
| Docker | Containerization |
| Docker Compose | Managing application services |

## 3. Prerequisites

Before running the application, make sure you have installed:

- Git
- Docker Desktop or Docker Engine with Docker Compose
- A database client such as DBeaver (optional)
- Google and GitHub OAuth2 credentials

## 4. Installation and Setup

### 4.1 Clone the repository

```bash
git clone <REPOSITORY_URL>
cd paymentflow
```

### 4.2 Configure environment variables

The repository includes an `.env.example` file containing the required environment variables.

Create your own `.env` file based on the example:

```bash
cp .env.example .env
```

Configure the required values, including:

- PostgreSQL database credentials
- Google OAuth2 Client ID and Client Secret
- GitHub OAuth2 Client ID and Client Secret

Never commit your actual `.env` file or expose private credentials.

### 4.3 Configure OAuth2

Create your Google and GitHub OAuth2 credentials by following their official documentation.

### 4.4 Start the application

Build and start the application using Docker Compose:

```bash
docker compose up --build
```

To stop the application:

```bash
docker compose down
```

## 5. Application URLs

The application runs locally on:

- Web application: http://localhost:8080

### 5.1 Web Interface

The web interface provides:

- User registration and authentication.
- Google and GitHub login.
- Administrator dashboard.
- Creation and management of payment requests.
- User dashboard for viewing payment requests.
- Payment status management.

### 5.2 REST API – Payment Requests

PayFlow provides a REST API for managing payment requests.

The API follows REST principles and supports CRUD operations (Create, Read, Update, Delete).

**Base URL:** `http://localhost:8080/api/payment-request`

| HTTP Method | Endpoint | Description | Expected Response |
|---|---|---|---|
| GET | `/api/payment-request` | Retrieve all payment requests | 200 OK |
| GET | `/api/payment-request/{id}` | Retrieve a payment request by ID | 200 OK |
| POST | `/api/payment-request` | Create a new payment request | 201 Created |
| PUT | `/api/payment-request/{id}` | Update an existing payment request | 200 OK |
| DELETE | `/api/payment-request/{id}` | Delete a payment request | 204 No Content |

#### Example: Create a Payment Request

A POST request sends a JSON payload containing the receiver ID, amount, and description.

```json
{
  "receiverId": 41,
  "amount": 250.00,
  "description": "Monthly subscription"
}
```

The server validates the incoming request using Jakarta Bean Validation and delegates the operation to the service layer.

If successful, the API returns `201 Created`, including the created resource and its location.

#### Testing

The REST API can be tested using Postman or IntelliJ HTTP Client.

HTTP methods define the operation performed on a resource. JSON is used as the request and response data format.
Use a REST client such as Postman or IntelliJ HTTP Client to test the endpoints.

## 6. Application Architecture

PayFlow follows a layered architecture based on Spring Boot.

### Controller Layer

Controllers handle incoming HTTP requests and determine which application operation should be executed.

They communicate with services and return either HTML views or REST responses.

### Service Layer

Services contain the application's business logic.

They coordinate operations such as creating payment requests, validating data, and managing payment statuses.

### Repository Layer

Repositories handle database access using Spring Data JPA.

They provide methods for retrieving, saving, updating, and deleting entities without requiring manually written SQL for every operation.

### Model Layer

The model contains the application's entities and enums.

The main entities include:

- User
- PaymentRequest
- Payment

### Database Layer

PostgreSQL stores application data. Flyway manages database schema changes through versioned migrations.

### Dependency Injection

Dependency Injection is a Spring mechanism that provides objects with the dependencies they need instead of having them create those dependencies themselves.

PayFlow uses constructor injection to connect controllers and services with their required components.

## 7. Database and Technology Choices

**Java and Spring Boot**

Spring Boot provides a structured environment for developing Java applications and integrates well with Spring MVC, Spring Security, and Spring Data JPA.

**PostgreSQL**

PostgreSQL was selected because it is a reliable relational database that supports structured data, relationships, constraints, and transactions.

This makes it suitable for managing users, payment requests, and payment records.

**Spring Data JPA and Hibernate**

These technologies simplify database operations and object-relational mapping, allowing Java entities to be mapped to database tables.

**Flyway**

Flyway provides version-controlled database migrations, making schema changes easier to track and reproduce.

**Thymeleaf**

Thymeleaf integrates with Spring MVC and allows dynamic HTML pages to be rendered on the server.

**Docker and Docker Compose**

Docker provides isolated containers through container images. Docker Compose makes it possible to configure and run multiple services together.

## 8. AI Usage

AI tools were used as supporting tools throughout the development of this project.

Their use included:

- **Learning and explanations:** Understanding Java, Spring Boot, configuration, database relationships, and Spring Security.
- **Problem solving:** Investigating errors and exploring alternative implementations.
- **UI development:** Getting suggestions for HTML structure and styling, allowing AI to handle some repetitive UI work while I focused on application logic and backend development.

AI-generated suggestions were reviewed, tested, and adapted during development.

I remain responsible for understanding the implementation, architectural decisions, and final code.

## 9. Code Review Process

Code review was an important part of the development process.

The process included:

- Reviewing generated and manually written code to understand its purpose.
- Checking whether controllers, services, and repositories had clearly separated responsibilities.
- Verifying database relationships and entity constraints.
- Testing authentication and authorization for different user roles.
- Checking error messages and application logs.
- Testing changes after implementation to identify regressions.

When AI suggestions were used, the proposed code was reviewed and adapted rather than accepted without verification.

## 10. Technical Decisions and Limitations

PayFlow is an educational simulation and does not integrate with real payment providers or process actual financial transactions.

Payment statuses are managed within the application to demonstrate a payment lifecycle.

The project uses server-side rendering with Thymeleaf instead of a separate frontend framework. This keeps the architecture relatively simple and allows Spring MVC to handle both the web interface and application logic.

OAuth2 authentication is implemented using Google and GitHub. Local registration and authentication are also supported.

These choices were made to focus on backend development, security, database management, and application architecture.