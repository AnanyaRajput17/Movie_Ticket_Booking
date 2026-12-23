# Movie Ticket Booking System

A Spring Boot backend for booking movie tickets with **PostgreSQL** persistence, **Redis** caching, and **atomic 10-minute temporary seat locking** to prevent double bookings under concurrent access.

---

## Features

- **Concurrent-Safe Booking:** Uses JPA/Hibernate pessimistic locking alongside Redis atomic locks (`setIfAbsent` with a 10-minute TTL) so two users cannot hold or book the same seat simultaneously.
- **Redis Read Caching:** Caches movie catalog queries via Spring Cache (`@Cacheable`) and `RedisCacheManager` using `RedisSerializer.json()` (Spring Data Redis 4.x compatible).
- **Automated Seeding:** `DataSeeder` automatically populates sample theater, screen, seats, movie, show, and `ShowSeat` data on startup when the database is empty.
- **Environment-Driven Secrets:** Database and Redis credentials are injected via environment variables (`DB_PASSWORD`, `REDIS_PASSWORD`) rather than committed to source control.
- **Verified Integration Tests:** Includes unit/integration tests for booking flows, concurrency protection, Redis seat holds, and cache hit/miss timing.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.x (Spring Data JPA, Spring Data Redis, Spring Cache) |
| Database | PostgreSQL |
| Cache & Locking | Redis Cloud (30 MB Free Tier) — Docker-ready |
| Build Tool | Maven |
| Testing | JUnit 5, Spring Boot Test |

---

## Performance Benchmark

Measured via `RedisCachingAndLockTest` comparing an uncached PostgreSQL read against a cached Redis Cloud read:

| Call | Source | Status | Latency |
|---|---|---|---|
| 1st call | PostgreSQL | Cache MISS | **328 ms** (SQL executed: `from movies`) |
| 2nd call | Redis Cloud | Cache HIT | **64 ms** (no SQL query) |

> **~5× faster** on cache hit even over remote Redis Cloud network latency.

---

## Project Structure

```text
src/main/java/com/Movie/Ticket/Booking/
├── config/
│   ├── DataSeeder.java          # Populates initial sample data on startup
│   └── RedisCacheConfig.java    # RedisCacheManager with 10-min TTL & JSON serialization
├── controller/                  # REST controllers
├── dto/
│   ├── BookingRequest.java
│   └── BookingResponse.java
├── entity/                      # JPA entities (Booking, Movie, Show, ShowSeat, Seat, etc.)
├── enums/                       # BookingStatus, SeatStatus
├── repository/                  # Spring Data JPA repositories
├── service/
│   ├── BookingService.java      # Core booking logic with Redis lock check & DB locking
│   ├── MovieService.java        # @Cacheable movie queries
│   └── SeatLockService.java     # Atomic Redis seat locks (10-minute TTL)
└── TicketBookingApplication.java

src/test/java/com/Movie/Ticket/Booking/
├── BookingConcurrencyTest.java
├── BookingServiceTest.java
├── RedisCachingAndLockTest.java # PostgreSQL vs. Redis timing & seat lock tests
└── TicketBookingApplicationTests.java
