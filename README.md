# Event Booking API

A small REST API built with Spring Boot for creating events and managing seat bookings.

## Tech stack

- Java 17
- Spring Boot 3.3
- Spring Web, Spring Data JPA, Bean Validation
- H2 (in-memory database)
- springdoc-openapi for Swagger UI
- Maven

## Building

```
mvn clean package
```

## Running

```
mvn spring-boot:run
```

The application starts on `http://localhost:8080`. The database is in-memory, so it
starts empty every time and resets when the app stops.

## Swagger UI

Once the app is running, the interactive API docs are at:

```
http://localhost:8080/swagger-ui.html
```

All endpoints are listed there with their request/response shapes and can be tried out
directly from the browser.

If you want to inspect the data, the H2 console is enabled at
`http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:eventdb`, user `sa`, empty
password).

## Endpoints

| Method | Path                    | Description                    | Success code |
| ------ | ----------------------- | ------------------------------ | ------------ |
| POST   | `/events`               | Create an event                | 201          |
| GET    | `/events`               | List all events                | 200          |
| GET    | `/events/{id}`          | Get an event by id             | 200          |
| POST   | `/events/{id}/bookings` | Book a seat at an event        | 201          |
| GET    | `/events/{id}/bookings` | List all bookings for an event | 200          |
| DELETE | `/bookings/{id}`        | Cancel a booking               | 204          |

### Example: create an event

```
POST /events
{
  "title": "Spring Boot Workshop",
  "description": "Hands-on session",
  "date": "2026-12-01T10:00:00",
  "venue": "Lagos",
  "totalSeats": 50
}
```

### Example: book a seat

```
POST /events/1/bookings
{
  "attendeeName": "Ada Lovelace",
  "attendeeEmail": "ada@example.com"
}
```

## Business rules

- A seat cannot be booked if the event is `CLOSED`.
- A seat cannot be booked if the event is full (`bookedSeats >= totalSeats`).
- The same email cannot book the same event twice (checked case-insensitively).
- Cancelling a booking frees the seat (decrements `bookedSeats`).
- Event date must be in the future when the event is created.
- `totalSeats` must be greater than 0.
- `attendeeEmail` must be a valid email address.

## Assumptions and design decisions

- I used H2 with Spring Data JPA rather than plain in-memory maps. It keeps the service
  code focused on the actual rules and handles id generation for me, while still being
  fully in-memory so there's nothing to install.
- HTTP status codes: bad input (validation) returns `400`, a missing event or booking
  returns `404`, and business-rule violations that aren't really "bad input" — booking a
  full or closed event, or a duplicate booking — return `409 Conflict`.
- Booking the last available seat automatically sets the event status to `CLOSED`.
  Cancelling a booking always frees a seat, so if the event had been closed because it
  filled up, it is reopened.
- `date` is a `LocalDateTime` since events happen at a specific time, not just a day.
- I kept the structure deliberately small (controller / service / repository) and skipped
  extras like pagination and a mapping library, since the scope is small and they'd be
  the first thing to add later rather than something this needs now.

## Tests

```
mvn test
```

Unit tests cover the booking rules (capacity, closed events, duplicate emails, auto-close
on the last seat, and cancellation freeing a seat) plus a context-load test.
