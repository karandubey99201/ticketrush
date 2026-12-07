# TicketRush: Concurrency-Safe Ticket Booking Engine

A backend REST API for booking movie tickets, built to solve one hard problem: when many users try to book the same seat at the same moment, only one of them should succeed, and nobody else should be charged.

## Features

- User signup and login with JWT authentication
- Role-based access: `ADMIN` can create movies and shows, `USER` can lock and book seats
- Seat locking with optimistic locking (`@Version`) to prevent double booking
- A 5-minute seat lock, and booking is allowed only for the user who holds the lock
- Mock payment step that runs only after a lock is acquired
- Scheduled job that releases expired seat locks every minute
- Concurrency test with 100 simultaneous users on one seat
- Simple web page (index.html) to try seat locking and booking in the browser

## Tech Stack

- Java 21
- Spring Boot 4.1, Spring Web, Spring Data JPA (Hibernate), Spring Security, Validation
- PostgreSQL
- JWT (jjwt)
- Maven
- JUnit 5

## How Seat Locking Works

1. A user sends a lock request for a seat.
2. The service checks that the seat is `AVAILABLE`, or `LOCKED` with an expired lock.
3. The seat is marked `LOCKED` for 5 minutes and saved. Every update increments the `version` column.
4. If two users update the same seat at the same moment, only the first update matches the `version` it read. The second one fails with an optimistic locking error, which is returned as `409 Conflict`.
5. The lock holder confirms the booking. The seat becomes `BOOKED` and a booking record is created in the same transaction.
6. If the user does not book in time, a scheduled job sets the seat back to `AVAILABLE`.

## API Overview

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/signup` | Public | Create a user and get a token |
| POST | `/api/auth/login` | Public | Log in and get a token |
| GET | `/api/movies` | Public | List movies |
| POST | `/api/movies` | Admin | Add a movie |
| POST | `/api/shows` | Admin | Create a show and auto-generate its seats |
| GET | `/api/shows/{showId}/seats` | Public | List seats of a show |
| POST | `/api/seats/{seatId}/lock` | Logged in | Lock a seat for 5 minutes |
| POST | `/api/bookings?seatId={id}` | Logged in | Book a seat you have locked |
| GET | `/api/bookings` | Logged in | List your own bookings |

Send the token as `Authorization: Bearer <token>`.

Status codes: `401` for a missing or invalid token, `403` when the role is not allowed, `409` when a seat is not available.

## Run Locally

1. Install JDK 21 and PostgreSQL.
2. Create a database named `ticketrush_db`.
3. Create the file `src/main/resources/application-local.properties` (it is git-ignored) with your own values:

        spring.datasource.password=YOUR_DATABASE_PASSWORD
        app.jwt.secret=A_LONG_RANDOM_SECRET_OF_AT_LEAST_32_CHARACTERS

4. Start the application:

        ./mvnw spring-boot:run

The server starts on `http://localhost:8080`. Tables are created automatically.
Open `http://localhost:8080` in the browser to use the seat booking page.

New users always get the `USER` role. To create an admin, update the role in the `users` table.

## Run the Concurrency Test

    ./mvnw test -Dtest=SeatLockConcurrencyTest

The test starts 100 threads that try to lock the same seat at once, and checks that exactly 1 succeeds and 99 are rejected.

## Project Structure

    controller   REST endpoints
    service      business logic (locking, booking, auth, scheduled job)
    repository   Spring Data JPA repositories
    model        JPA entities and enums
    dto          request and response objects
    security     JWT service, auth filter, security config
    exception    custom exceptions