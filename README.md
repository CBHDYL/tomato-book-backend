
# Tomato Book – Backend

Tomato Book is a productivity-focused web application designed to help users manage tasks, focus sessions (Pomodoro), and personal productivity insights.  
This repository contains the **backend service**, built with Spring Boot and designed as a RESTful API to support a modern frontend client.

---

## 🚀 Features

- User authentication & authorization (JWT-based)
- Task management (CRUD, status tracking)
- Pomodoro session tracking
- Productivity insights & statistics
- Admin APIs for system monitoring and management
- Clean layered architecture (Controller / Service / Repository)

---

## 🛠 Tech Stack

- **Language**: Java 17
- **Framework**: Spring Boot
- **Security**: Spring Security + JWT
- **Persistence**: Spring Data JPA / Hibernate
- **Database**: MySQL (production-ready, configurable)
- **Build Tool**: Maven
- **Deployment**: Linux server (Docker-ready)

---

## 🧱 Architecture Overview

The backend follows a classic layered architecture:

```

Controller  →  Service  →  Repository  →  Database

```

- **Controller**: Handles HTTP requests and responses (REST APIs)
- **Service**: Business logic and domain rules
- **Repository**: Data access layer (JPA)
- **Security Layer**: JWT authentication & authorization filters

This separation improves maintainability, testability, and scalability.

---

## 🔐 Authentication

- Stateless authentication using **JWT**
- Login returns an access token
- Token must be included in the `Authorization` header for protected endpoints:

```

Authorization: Bearer <token>

````

---

## ⚙️ Configuration

Application configuration is managed via `application.yml`.

Key configurable properties include:

- Database connection
- JWT secret & expiration
- Active Spring profile (`dev` / `prod`)

Example (simplified):

```yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/tomato
    username: tomato
    password: ****
````

---

## ▶️ Running Locally

### Prerequisites

* Java 17+
* Maven
* MySQL (or compatible database)

### Steps

```bash
mvn clean package
java -jar target/*.jar
```

The server will start on:

```
http://localhost:8080
```

---

## 🔗 Related Repositories

* **Frontend**:
  👉 [https://github.com/CBHDYL/tomato-book-frontend](https://github.com/CBHDYL/tomato-book-frontend)

---

## 📌 Notes

* This project is part of a full-stack system.
* The backend is designed to be frontend-agnostic and can be integrated with web or mobile clients.
* Additional features and optimizations are continuously planned.

---

## 👤 Author

Developed by **Bohong Chen**
Backend-focused full-stack project for learning, practice, and real-world deployment.

````



