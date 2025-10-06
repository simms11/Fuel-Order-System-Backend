# Fuel-Order-System-Backend
Backend system for aircraft refueling operations. Enforces order status workflow, provides RESTful APIs for order management, and supports airport-based filtering.

## Tech Stack
- **Java 17** with Spring Boot 3.x
- **PostgreSQL** for persistence
- **Spring Data JPA** with Hibernate
- **Bean Validation** (Jakarta Validation)
- **JUnit 5 + Mockito** for testing
- **Lombok** for reducing boilerplate

## Project Structure

| Package | Description |
|---------|-------------|
| `controller/` | REST endpoints |
| `service/` | Business logic & status transitions |
| `repository/` | Data access layer |
| `model/entity/` | JPA entities |
| `model/dto/` | Request/Response objects |
| `mapper/` | Entity <-> DTO conversion |
| `exception/` | Custom exceptions & global handler |
| `config/` | CORS configuration |


## Prerequisites
- Java 17+
- PostgreSQL 14+
- Maven 3.6+

## Setup

### 1. Database
```sql
CREATE DATABASE fuel_order_db;
```

### 2. Configure Database
**src/main/resources/application.yml:**
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/fuel_order_db
    username: postgres
    password: postgres  # Change as needed
```
### 3. Run Application
```
./mvnw clean install
./mvnw spring-boot:run
```
Server starts at: http://localhost:8080

## Testing

### All tests
```bash
./mvnw test
```
### Specific tests
```bash
 ./mvnw test -Dtest=FuelOrderServiceTest
```

### Test Strategy:

#### Unit tests (FuelOrderServiceTest): Business logic with mocked dependencies
#### Integration tests (FuelOrderRepositoryIT): Database queries with H2 in-memory DB
#### Controller tests (FuelOrderControllerIT): REST API with MockMvc


## API Documentation

### Create Order
```http
POST /api/orders
Content-Type: application/json

{
  "tailNumber": "N12345",
  "airportIcaoCode": "EGLL",
  "requestedFuelVolume": 5000.0,
  "deliveryTimeWindow": "2025-10-05 14:00 - 16:00"
}
```
```bash
→ 201 Created
```
Response:
```json
{
  "id": 1,
  "tailNumber": "N12345",
  "airportIcaoCode": "EGLL",
  "requestedFuelVolume": 5000.0,
  "deliveryTimeWindow": "2025-10-05 14:00 - 16:00",
  "status": "PENDING",
  "createdAt": "2025-10-06T10:00:00",
  "updatedAt": null
}
```
### List All Orders
```http
GET /api/orders
```
→ 200 OK (returns array of orders)

### Filter by Airport

```http
GET /api/orders?airport=EGLL
```
→ 200 OK (returns filtered array)

### Get Single Order

```http
GET /api/orders/1
```
→ 200 OK

### Update Status
```http
PUT /api/orders/1/status
Content-Type: application/json

{
  "status": "CONFIRMED"
}
```

→ 200 OK

## Business Rules
Status Workflow:
- PENDING → CONFIRMED → COMPLETED
- Cannot skip states (PENDING → COMPLETED blocked)
- Cannot go backwards (CONFIRMED → PENDING blocked)
- Completed orders are immutable

## Validation
- ICAO code: exactly 4 uppercase letters
- Fuel volume: must be positive  
- All fields required

## Error Responses
All errors return structured JSON:
```json
{
  "timestamp": "2025-10-06T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "fieldErrors": {
    "airportIcaoCode": "ICAO code must be exactly 4 uppercase letters"
  }
}
```

## Frontend Integration
The API is configured for CORS to work with React frontend on http://localhost:3000. All endpoints are prefixed with /api/

