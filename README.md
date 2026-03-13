# Student Fee Collection Microservices

A microservices-based system for managing student fee collection, built with Spring Boot 3.2.x.

## Architecture Overview

This project consists of two microservices:

| Service | Port | Description |
|---------|------|-------------|
| **Student Service** | 8081 | Manages student records (CRUD operations) |
| **Fee Service** | 8082 | Handles fee collection and receipt management |

### Architecture Diagram

```
┌─────────────────┐         ┌─────────────────┐
│                 │         │                 │
│  Student Service│◄────────│   Fee Service   │
│    (Port 8081)  │  REST   │   (Port 8082)   │
│                 │         │                 │
└────────┬────────┘         └────────┬────────┘
         │                           │
         ▼                           ▼
    ┌─────────┐                ┌─────────┐
    │ H2 DB   │                │ H2 DB   │
    │(students)│               │(receipts)│
    └─────────┘                └─────────┘
```

## Technology Stack

- **Java 21**
- **Spring Boot 3.2.3**
- **Spring Data JPA**
- **H2 In-Memory Database**
- **SpringDoc OpenAPI (Swagger)**
- **Resilience4j** (Circuit Breaker)
- **Lombok**
- **JUnit 5 & Mockito**

## Domain Models

### Student
| Field | Type | Description |
|-------|------|-------------|
| id | Long | Auto-generated ID |
| studentName | String | Full name of the student |
| grade | String | Grade/Class (e.g., "10th") |
| mobileNumber | String | 10-digit mobile number |
| schoolName | String | Name of the school |

### Receipt
| Field | Type | Description |
|-------|------|-------------|
| id | Long | Auto-generated ID |
| receiptNumber | String | Unique receipt number (e.g., RCP-2025-00001) |
| studentId | Long | Reference to student |
| studentName | String | Student's name |
| grade | String | Student's grade |
| schoolName | String | School name |
| mobileNumber | String | Contact number |
| feeType | String | Type of fee (Tuition, Lab, etc.) |
| amount | BigDecimal | Amount paid |
| paymentMode | String | CASH/CARD/UPI/CHEQUE/BANK_TRANSFER/ONLINE |
| paymentDate | LocalDateTime | Date and time of payment |
| academicYear | String | Academic year (e.g., 2025-2026) |
| remarks | String | Optional notes |

## Getting Started

### Prerequisites

- Java 21 or higher
- Maven 3.8+

### Building the Projects

```bash
# Clone the repository
git clone <repository-url>
cd student-fee-collection

# Build all modules
mvn clean install
```

### Running the Services

**Option 1: Run from IDE**
- Import the project as a Maven project
- Run `StudentServiceApplication.java` (Port 8081)
- Run `FeeServiceApplication.java` (Port 8082)

**Option 2: Run from Command Line**

```bash
# Terminal 1 - Start Student Service
cd student-service
mvn spring-boot:run

# Terminal 2 - Start Fee Service
cd fee-service
mvn spring-boot:run
```

**Important:** Start the Student Service first, as the Fee Service depends on it for student validation.

## API Documentation

### Swagger UI

Once the services are running, access Swagger UI at:

- **Student Service:** http://localhost:8081/swagger-ui.html
- **Fee Service:** http://localhost:8082/swagger-ui.html

### OpenAPI Specifications

- **Student Service:** http://localhost:8081/api-docs
- **Fee Service:** http://localhost:8082/api-docs

## API Endpoints

### Student Service (Port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/students` | Create a new student |
| GET | `/api/v1/students` | Get all students |
| GET | `/api/v1/students/{id}` | Get student by ID |
| PUT | `/api/v1/students/{id}` | Update student |
| DELETE | `/api/v1/students/{id}` | Delete student |
| GET | `/api/v1/students/search?name={name}` | Search students by name |
| GET | `/api/v1/students/school/{schoolName}` | Get students by school |
| GET | `/api/v1/students/grade/{grade}` | Get students by grade |

### Fee Service (Port 8082)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/fees/collect` | Collect fee and generate receipt |
| GET | `/api/v1/fees/student/{id}/total?academicYear={year}` | Get total fees paid |
| GET | `/api/v1/receipts` | Get all receipts |
| GET | `/api/v1/receipts/{id}` | Get receipt by ID |
| GET | `/api/v1/receipts/number/{receiptNumber}` | Get receipt by number |
| GET | `/api/v1/receipts/student/{studentId}` | Get receipts by student |
| GET | `/api/v1/receipts/academic-year/{year}` | Get receipts by academic year |
| GET | `/api/v1/receipts/student/{id}/year/{year}` | Get receipts by student and year |

## Sample API Requests

### Create a Student

```bash
curl -X POST http://localhost:8081/api/v1/students \
  -H "Content-Type: application/json" \
  -d '{
    "studentName": "John Doe",
    "grade": "10th",
    "mobileNumber": "9876543210",
    "schoolName": "Springfield High School"
  }'
```

### Collect Fee

```bash
curl -X POST http://localhost:8082/api/v1/fees/collect \
  -H "Content-Type: application/json" \
  -d '{
    "studentId": 1,
    "feeType": "Tuition Fee",
    "amount": 5000.00,
    "paymentMode": "CASH",
    "academicYear": "2025-2026",
    "remarks": "First installment"
  }'
```

### View Receipt

```bash
curl http://localhost:8082/api/v1/receipts/1
```

## H2 Database Console

Access the H2 database console for debugging:

- **Student Service:** http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:studentdb`
  - Username: `sa`
  - Password: (empty)

- **Fee Service:** http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:feeservicedb`
  - Username: `sa`
  - Password: (empty)

## Testing

### Run Unit Tests

```bash
# Run all tests
mvn test

# Run tests for specific module
cd student-service
mvn test
```

## Postman Collection

Import the Postman collection from `postman/Student-Fee-Collection.postman_collection.json` to test all APIs.

## Inter-Service Communication

The Fee Service communicates with the Student Service via REST to validate student existence before collecting fees. This is implemented with:

- **RestTemplate** for HTTP calls
- **Resilience4j Circuit Breaker** for fault tolerance

### Circuit Breaker Configuration

```yaml
resilience4j:
  circuitbreaker:
    instances:
      studentService:
        slidingWindowSize: 10
        failureRateThreshold: 50
        waitDurationInOpenState: 5s
```

## Error Handling

The application implements global exception handling with proper HTTP status codes:

| Status Code | Description |
|-------------|-------------|
| 200 | Success |
| 201 | Created |
| 204 | No Content (Delete) |
| 400 | Bad Request (Validation Error) |
| 404 | Not Found |
| 409 | Conflict (Duplicate) |
| 500 | Internal Server Error |
| 503 | Service Unavailable |

## Project Structure

```
student-fee-collection/
├── pom.xml                          # Parent POM
├── README.md
├── postman/
│   └── Student-Fee-Collection.postman_collection.json
├── student-service/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/feecollection/student/
│       │   ├── StudentServiceApplication.java
│       │   ├── config/
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── entity/
│       │   ├── exception/
│       │   ├── repository/
│       │   └── service/
│       └── test/java/
└── fee-service/
    ├── pom.xml
    └── src/
        ├── main/java/com/feecollection/fee/
        │   ├── FeeServiceApplication.java
        │   ├── client/
        │   ├── config/
        │   ├── controller/
        │   ├── dto/
        │   ├── entity/
        │   ├── exception/
        │   ├── repository/
        │   └── service/
        └── test/java/
```

## License

This project is licensed under the Apache License 2.0.
