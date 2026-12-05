# First-Java-CRUD-REST

CRUD application for managing customers, built with Spring Boot, Spring Data JPA, H2 and Vaadin.
This project extends my previous [First-Java-CRUD](https://github.com/vistula-team-project-79831/First-Java-CRUD)
assignment with a REST API. The Vaadin UI and the REST API work on the same data.

**Student ID:** 79831

## Technologies

- Java 17
- Spring Boot 3.4 (Web, Data JPA, Validation)
- H2 in-memory database
- Vaadin 24 (graphical interface)
- springdoc-openapi (Swagger UI)

## How to run

Requirements: JDK 17 or newer. Maven does not need to be installed, the project uses the Maven wrapper.

```
./mvnw spring-boot:run
```

On Windows:

```
mvnw.cmd spring-boot:run
```

- Graphical interface: http://localhost:8080
- REST API: http://localhost:8080/api/customers
- Swagger UI (for testing the API): http://localhost:8080/swagger-ui.html

Run the tests:

```
./mvnw test
```

The database is in memory, so the data is reset after every restart. Five sample customers are created on startup.

## API endpoints

| Method | Endpoint | Description | Success code |
|--------|----------|-------------|--------------|
| GET | `/api/customers` | Return all customers | 200 |
| GET | `/api/customers/{id}` | Return a customer by ID | 200 |
| GET | `/api/customers?name=John` | Filter customers by first or last name (case-insensitive) | 200 |
| POST | `/api/customers` | Create a customer | 201 |
| PUT | `/api/customers/{id}` | Update a customer | 200 |
| DELETE | `/api/customers/{id}` | Delete a customer | 204 |
| GET | `/api/info` | Application information | 200 |
| GET | `/api/customers/statistics` | Total number of customers and contributor's student ID (added by my partner via PR) | 200 |

Error responses:

- `404 Not Found` - customer with the given ID does not exist
- `400 Bad Request` - invalid JSON, missing or invalid fields (e.g. empty name, wrong email), or ID that is not a number

Customer JSON:

```json
{
  "id": 1,
  "firstName": "Jack",
  "lastName": "Bauer",
  "email": "jack.bauer@example.com"
}
```

When creating or updating a customer, `firstName`, `lastName` and `email` are required and `email` must be a valid email address.

## Example requests

All requests are also in [`requests.http`](requests.http) (can be run directly in IntelliJ IDEA).

Get all customers:

```
curl http://localhost:8080/api/customers
```

Get one customer:

```
curl http://localhost:8080/api/customers/1
```

Filter by name:

```
curl "http://localhost:8080/api/customers?name=Bauer"
```

Create a customer:

```
curl -i -X POST http://localhost:8080/api/customers \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Smith","email":"john.smith@example.com"}'
```

Update a customer:

```
curl -X PUT http://localhost:8080/api/customers/1 \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Jack","lastName":"Bauer","email":"jack.bauer@ctu.gov"}'
```

Delete a customer:

```
curl -i -X DELETE http://localhost:8080/api/customers/2
```

Customer that does not exist:

```
curl -i http://localhost:8080/api/customers/999
```

```json
{
  "timestamp": "2026-12-05T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Customer with id 999 not found",
  "path": "/api/customers/999"
}
```

Statistics:

```
curl http://localhost:8080/api/customers/statistics
```

```json
{
  "totalCustomers": 5,
  "contributorStudentId": "79836"
}
```

Application info:

```
curl http://localhost:8080/api/info
```

```json
{
  "studentId": "79831",
  "applicationName": "First-Java-CRUD-REST",
  "version": "1.0.0"
}
```

## Screenshots

The API was tested with Swagger UI. All screenshots are in the [`doc`](doc) directory.

| # | Screenshot |
|---|------------|
| 1 | [Application started locally (console)](doc/01-app-startup-logs.png) |
| 2 | [Graphical interface running](doc/02-app-running-gui.png) |
| 3 | [Swagger UI with all endpoints](doc/03-swagger-ui.png) |
| 4 | [GET all customers - 200](doc/04-get-all-customers.png) |
| 5 | [Filter customers by name - 200](doc/05-filter-by-name.png) |
| 6 | [GET customer by ID - 200](doc/06-get-customer-by-id.png) |
| 7 | [POST create customer - 201](doc/07-post-create-customer.png) |
| 8 | [PUT update customer - 200](doc/08-put-update-customer.png) |
| 9 | [DELETE customer - 204](doc/09-delete-customer.png) |
| 10 | [Error: customer not found - 404](doc/10-error-404-not-found.png) |
| 11 | [Error: invalid data - 400](doc/11-error-400-validation.png) |
| 12 | [Statistics endpoint](doc/12-statistics-endpoint.png) |
| 13 | [Info endpoint](doc/13-info-endpoint.png) |
| 14 | [GUI shows the changes made through the API (same data)](doc/14-gui-shows-api-changes.png) |

Screenshots from the previous First-Java-CRUD assignment are in [`doc/first-java-crud`](doc/first-java-crud).

## Pull Requests

- Statistics endpoint added by my partner to this repository: https://github.com/vistula-team-project-79831/First-Java-CRUD-REST/pull/1
- Statistics endpoint added by me to my partner's repository: https://github.com/vistula-team-project-79836/First-Java-CRUD-REST/pull/1
