# EduLearn Backend 🎓🚀

Welcome to the backend architecture of **EduLearn**—a highly scalable, resilient, and fully containerized e-learning platform built with modern **Spring Boot 3.x**, **Spring Cloud**, and a **microservices-based architecture**.

This repository contains the complete backend infrastructure consisting of 11 distinct services coordinating seamlessly via service discovery, asynchronous messaging, and centralized API routing.

---

## 🏛️ Architecture Overview

The EduLearn backend is designed for high availability, fault tolerance, and loose coupling:

```
                  ┌──────────────────────┐
                  │   React Frontend     │
                  └──────────┬───────────┘
                             │ (Port 3000)
                             ▼
                  ┌──────────────────────┐
                  │     API Gateway      │◄──────────┐
                  │     (Port 8080)      │           │
                  └──────────┬───────────┘           │
                             │                       │ Registers /
                             ▼                       │ Discovers
                  ┌──────────────────────┐           │ Services
                  │    Eureka Server     │◄──────────┤
                  │     (Port 8761)      │           │
                  └──────────────────────┘           │
                             ▲                       │
       ┌───────────┬─────────┴─┬───────────┬─────────┼───────────┐
       ▼           ▼           ▼           ▼         ▼           ▼
┌──────────┐┌──────────┐┌──────────┐┌──────────┐┌──────────┐┌──────────┐
│   Auth   ││  Course  ││  Lesson  ││Enrollment││Payment   ││ More...  │
│ Service  ││ Service  ││ Service  ││ Service  ││ Service  ││ Services │
└────┬─────┘└────┬─────┘└────┬─────┘└────┬─────┘└────┬─────┘└────┬─────┘
     │           │           │           │           │           │
     └───────────┴───────────┼───────────┴───────────┴───────────┘
                             ▼
                ┌────────────────────────┐
                │   Shared Resources     │
                │ ────────────────────── │
                │  - MySQL Databases     │
                │  - Redis Cache         │
                │  - RabbitMQ Broker     │
                └────────────────────────┘
```

### Key Architectural Patterns
* **Service Discovery:** [Eureka Server](EurekaServe) manages registration and dynamic IP discovery.
* **API Gateway:** [Spring Cloud Gateway](gateway) serves as the unified entry point (Port `8080`), handles routing, CORS, and enforces JWT-based authentication.
* **Message Broker:** [RabbitMQ](https://www.rabbitmq.com/) coordinates asynchronous events (e.g., an enrollment publishes an event to send an automated confirmation email).
* **Caching Layer:** [Redis](https://redis.io/) is integrated across critical lookup services (like Course, Progress, and Auth) to drastically reduce database overhead and optimize dashboard loads.
* **Database Cluster:** Separate MySQL databases are defined for each microservice to enforce the **Database-per-Service** pattern, ensuring strict data boundaries.

---

## 📦 Microservices Breakdown

| Service | Port | Description | Stack / Tech Features |
| :--- | :---: | :--- | :--- |
| **[Eureka Server](EurekaServe)** | `8761` | Service Registry & Discovery | Spring Cloud Netflix Eureka |
| **[API Gateway](gateway)** | `8080` | Entry point, routing, JWT verification | Spring Cloud Gateway, Reactive Web, JWT |
| **[Auth Service](auth-service)** | `8081` | User registration, login, profile, OAuth2 | Spring Security, JWT, Google OAuth2, Redis |
| **[Course Service](course-service)** | `8082` | Course creation, management, approvals | Spring JPA, MySQL, Redis Cache, RabbitMQ |
| **[Lesson Service](lesson-service)** | `8083` | Handles video lectures, articles, course content | Spring JPA, MySQL |
| **[Enrollment Service](enrollment-service)** | `8084` | Manages course purchases and user enrollments | Spring JPA, RabbitMQ Event Publisher |
| **[Assessment Service](assessment-service)** | `8085` | Quiz generation, question bank, student grading | Spring JPA, MySQL, RabbitMQ |
| **[Payment Service](payment-service)** | `8086` | Processes subscriptions and transactions | Razorpay Integration, RabbitMQ |
| **[Progress Service](progress-service)** | `8087` | Tracks course completion and issues certificates | Redis, RabbitMQ Consumer, JPA |
| **[Discussion Service](discussion-service)** | `8088` | Real-time student-instructor discussion forum | Spring JPA, MySQL |
| **[Notification Service](notification-service)** | `8089` | Asynchronous Email / SMS delivery | Java Mail Sender, RabbitMQ Consumer |

---

## 🛠️ Getting Started (Local Development)

### Prerequisites
* **Java 17 JDK** installed.
* **Maven 3.8+** installed.
* **Docker & Docker Compose** (highly recommended for running infrastructure).

### Step 1: Clone the Repository & Configure Environment
1. Copy the sample environment values to a `.env` file in the root `Backend` directory:
   ```bash
   cp .env.example .env
   ```
2. Populate the `.env` file with your credentials (e.g. SMTP email server configs, database passwords, Razorpay API keys):
   ```env
   MYSQL_ROOT_PASSWORD=your_root_password
   SPRING_DATASOURCE_USERNAME=root
   SPRING_DATASOURCE_PASSWORD=your_root_password
   
   RABBITMQ_DEFAULT_USER=guest
   RABBITMQ_DEFAULT_PASS=guest
   
   EUREKA_USER=admin
   EUREKA_PASSWORD=your_eureka_password
   
   SPRING_MAIL_USERNAME=your_gmail_address
   SPRING_MAIL_PASSWORD=your_gmail_app_password
   
   ADMIN_EMAIL=admin@edulearn.com
   ADMIN_PASSWORD=admin123
   ```

### Step 2: Spin Up Infrastructure
Run the core database, caching, and message broker services using Docker Compose:
```bash
docker-compose up -d mysql redis rabbitmq
```
*Verify that MySQL (3306), Redis (6379), and RabbitMQ (5672/15672) are active.*

### Step 3: Run the Services
Services must be started in a specific order:
1. **Start Eureka Server** first:
   ```bash
   cd EurekaServe
   mvn spring-boot:run
   ```
   *Open `http://localhost:8761` in your browser (credentials: `admin`/`your_eureka_password`) to see the registry dashboard.*

2. **Start API Gateway**:
   ```bash
   cd ../gateway
   mvn spring-boot:run
   ```

3. **Start the Microservices**:
   Run other services in separate terminals, starting with `auth-service` and `course-service`:
   ```bash
   cd ../auth-service
   mvn spring-boot:run
   ```

---

## 🐳 Docker Deployment (Complete Stack)

To deploy the entire backend stack (including all 11 services and all databases) as a single coordinated system, simply run:
```bash
docker-compose up -d --build
```
This command compiles all Java source files, builds optimized Docker images using the localized `Dockerfile` of each service, connects them to the private `edulearn-network` bridge, and starts them with healthy orchestration dependencies.

---

## 🧪 Testing & Code Coverage
Unit and integration tests are standard across all services. Code coverage reports are generated using the **JaCoCo Maven Plugin**.

To run tests and generate a coverage report for any service:
```bash
mvn clean test
```
*The HTML coverage reports will be compiled under `target/site/jacoco/index.html` within each microservice folder.*

---

## 📖 API Documentation
All REST controllers are fully documented using **OpenAPI 3 / Swagger**.
Once a service is running (e.g., Auth Service on port 8081), you can access its interactive API docs at:
```
http://localhost:8081/swagger-ui.html
```
Alternatively, all docs are consolidated through the API Gateway endpoint at:
```
http://localhost:8080/swagger-ui.html
```
