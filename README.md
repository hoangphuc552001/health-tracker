# Health Tracker REST API

A professional Kotlin backend application built with **Javalin** framework for comprehensive health tracking functionality. This REST API manages users, activities, campaigns, and runner body metrics with JWT-based authentication.

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API Endpoints](#api-endpoints)
- [CORS Configuration](#cors-configuration)
- [Database](#database)
- [Authentication](#authentication)
- [Testing](#testing)
- [Project Structure](#project-structure)
- [License](#license)

## ✨ Features

- **User Management**: Create, read, update, and delete user accounts
- **Activity Tracking**: Log and manage user activities
- **Health Metrics**: Track runner body metrics (height, weight, body fat, heart rate, etc.)
- **JWT Authentication**: Secure API endpoints with token-based authentication
- **Campaign Management**: Create and manage fitness campaigns with leaderboards
- **Plan Management**: User fitness plan tracking
- **Database Migrations**: Automated schema management with Flyway
- **API Documentation**: Interactive Swagger/OpenAPI documentation
- **Comprehensive Testing**: Unit and integration tests with JUnit 5

## 🛠️ Tech Stack

- **Language**: Kotlin 2.2.20
- **Framework**: Javalin 6.7.0
- **Database**: PostgreSQL 14+ / H2 (for testing)
- **Build Tool**: Maven 3.6+
- **ORM**: Exposed 0.61.0
- **Authentication**: Java JWT (Auth0), jBCrypt
- **Logging**: SLF4J 2.0.17, kotlin-logging
- **Testing**: JUnit 5, Mockito
- **API Documentation**: Swagger/OpenAPI 3.0.3
- **Date/Time**: Joda-Time

## 📦 Prerequisites

- **Java**: JDK 17 or higher
- **Maven**: 3.6 or higher
- **PostgreSQL**: 14 or higher (for production)
- **Node.js**: 16+ (optional, for Vue.js frontend)

## 🚀 Getting Started

### 1. Clone the Repository

```bash
git clone <repository-url>
cd health-tracker-rest
```

### 2. Environment Setup

Create a `.env` file in the project root with the following variables:

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=health_tracker
DB_USER=postgres
DB_PASSWORD=your_password

# Server Configuration
APP_PORT=8080
APP_NAME=Health Tracker REST API

# JWT Configuration
JWT_SECRET=your_secret_key_here_min_32_chars
JWT_EXPIRATION=86400

# CORS Configuration
CORS_ALLOWED_ORIGINS=http://localhost:5173,http://localhost:3000
```

### 3. Build the Project

```bash
mvn clean package
```

### 4. Run the Application

```bash
# Using Maven
mvn spring-boot:run

# Or using the JAR directly
java -jar target/health-tracker-rest-1.0.jar
```

The API will be available at `http://localhost:8080`

## ⚙️ Configuration

### Database Configuration

Update `src/main/resources/application.properties` or use environment variables:

```properties
db.host=localhost
db.port=5432
db.name=health_tracker
db.user=postgres
db.password=your_password
db.driver=org.postgresql.Driver
```

### CORS Configuration

To fix CORS issues, ensure your `JavalinConfig.kt` includes proper CORS setup:

```kotlin
app.config.plugins.enableCors { cors ->
    cors.add { conf ->
        conf.allowHost("http://localhost:5173")  // Vue dev server
        conf.allowHost("http://localhost:3000")  // React dev server
        conf.allowCredentials = true
        conf.allowedMethods = listOf("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
        conf.allowedHeaders = listOf("Content-Type", "Authorization")
        conf.exposedHeaders = listOf("Authorization")
    }
}
```

**Common CORS Error & Fix:**
If you receive `Access to fetch has been blocked by CORS policy: Response to preflight request doesn't pass access control check`:

1. Ensure the frontend origin is listed in allowed hosts
2. Verify `OPTIONS` method is enabled
3. Check that `Authorization` header is in allowed headers
4. Verify your backend is returning `200 OK` for preflight requests

## 📡 API Endpoints

### Base URL

```
http://localhost:8080/api/v1
```

### Authentication Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| POST | `/auth/signup` | Register a new user | ❌ |
| POST | `/auth/login` | Login and get JWT token | ❌ |
| POST | `/auth/logout` | Logout (invalidate token) | ✅ |

### User Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| GET | `/me` | Get current authenticated user with metrics | ✅ |
| GET | `/users/{id}` | Get user by ID | ✅ |
| PUT | `/users/{id}` | Update user profile | ✅ |
| DELETE | `/users/{id}` | Delete user account | ✅ |

### Activity Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| GET | `/activities` | List all activities | ✅ |
| GET | `/activities/{id}` | Get activity by ID | ✅ |
| POST | `/activities` | Create a new activity | ✅ |
| PUT | `/activities/{id}` | Update activity | ✅ |
| DELETE | `/activities/{id}` | Delete activity | ✅ |

### Campaign Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|----------------|
| GET | `/campaigns` | List all campaigns | ✅ |
| POST | `/campaigns` | Create a campaign | ✅ |
| GET | `/campaigns/{id}/leaderboard` | Get campaign leaderboard | ✅ |

### Runner Metrics Endpoint

| Method | Endpoint | Description | Response |
|--------|----------|-------------|----------|
| GET | `/me` | Get current user runner metrics | `RunnerMetricsResponseDto` |

**RunnerMetricsResponseDto Example:**

```json
{
  "heightCm": 180.5,
  "weightKg": 75.2,
  "bodyFatPct": 15.3,
  "gender": "M",
  "dateOfBirth": "1995-06-15T00:00:00",
  "profileBio": "Marathon runner",
  "primaryClub": "Running Club XYZ",
  "heartRate": 65
}
```

## 🔐 Authentication

### JWT Token Usage

Include the JWT token in the `Authorization` header for authenticated requests:

```bash
curl -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  http://localhost:8080/api/v1/me
```

### Token Structure

Tokens are issued with:
- **Algorithm**: HS256
- **Expiration**: Configurable (default 24 hours)
- **Claims**: User ID, email, roles

## 🗄️ Database

### Migrations

Database migrations are automatically applied on startup using **Flyway**. Migration files are located in:

```
src/main/resources/db/migration/
```

Create new migrations following the naming convention: `V1__init.sql`, `V2__add_users.sql`, etc.

### Database Schema

Key tables:
- `users` - User accounts
- `activities` - Activity records
- `runner_body_metrics` - Runner health metrics
- `campaigns` - Campaign management
- `user_plans` - User fitness plans
- `auth_users` - Authentication credentials

## 🧪 Testing

Run tests using Maven:

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserControllerTest

# Generate code coverage report
mvn test jacoco:report
```

Coverage reports are available at: `target/site/jacoco/index.html`

## 📚 API Documentation

Interactive API documentation is available via Swagger UI:

```
http://localhost:8080/swagger-ui
```

The OpenAPI specification file is located at:
```
src/main/resources/healthtrackerapi.yaml
```

## 📁 Project Structure

```
health-tracker-rest/
├── src/
│   ├── main/
│   │   ├── kotlin/ie/setu/
│   │   │   ├── App.kt                 # Main entry point
│   │   │   ├── controller/            # REST controllers
│   │   │   ├── service/               # Business logic
│   │   │   ├── domain/                # Domain models
│   │   │   ├── dto/                   # Request/Response DTOs
│   │   │   ├── repository/            # Data access layer
│   │   │   ├── exception/             # Custom exceptions
│   │   │   └── config/                # Configuration classes
│   │   └── resources/
│   │       ├── healthtrackerapi.yaml  # OpenAPI spec
│   │       ├── db/migration/          # Flyway migrations
│   │       └── application.properties # Configuration
│   └── test/
│       └── kotlin/ie/setu/            # Test classes
├── pom.xml                            # Maven configuration
├── flyway.conf                        # Flyway config
└── README.md                          # This file
```

## 🔧 Troubleshooting

### CORS Issues

**Problem**: `Access to fetch has been blocked by CORS policy`

**Solution**:
1. Verify frontend origin in `CORS_ALLOWED_ORIGINS`
2. Ensure backend is running on correct port (8080)
3. Check preflight requests return 200 OK
4. Clear browser cache and restart dev server

### Database Connection Errors

**Problem**: `Failed to connect to database`

**Solution**:
1. Verify PostgreSQL is running
2. Check database credentials in `.env`
3. Ensure database exists: `createdb health_tracker`
4. Check firewall settings for port 5432

### JWT Token Invalid

**Problem**: `Invalid or expired JWT token`

**Solution**:
1. Verify `JWT_SECRET` is set correctly
2. Check token expiration time
3. Ensure token format is correct: `Bearer <token>`
4. Login again to get a new token

## 📖 Documentation

- **Kotlin Docs**: Generated at `target/dokka/`
- **API Docs**: Swagger UI at `/swagger-ui`
- **OpenAPI Spec**: `healthtrackerapi.yaml`

## 🤝 Contributing

1. Create a feature branch
2. Make your changes
3. Run tests: `mvn test`
4. Submit a pull request

## 📄 License

This project is licensed under the MIT License.

---

**Last Updated**: December 2025
**Version**: 1.0
