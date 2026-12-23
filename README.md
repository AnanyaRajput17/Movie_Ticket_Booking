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


Getting Started
Prerequisites
Java 21 and Maven

PostgreSQL running locally (or remote)

A Redis instance (e.g., Redis Cloud free 30 MB tier, or local Docker)

1. Clone the repository
Bash
git clone [https://github.com/AnanyaRajput17/Movie-Ticket-Booking-System.git](https://github.com/AnanyaRajput17/Movie-Ticket-Booking-System.git)
cd Movie-Ticket-Booking-System
2. Configure application.properties
Update src/main/resources/application.properties with your host and port values (keep passwords as environment variables):

Properties
spring.datasource.url=jdbc:postgresql://localhost:5432/movie_booking
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}

spring.data.redis.host=<your-redis-host>
spring.data.redis.port=<your-redis-port>
spring.data.redis.username=default
spring.data.redis.password=${REDIS_PASSWORD}
spring.cache.type=redis
3. Set Environment Variables
IntelliJ IDEA: Go to Run → Edit Configurations → Environment variables and add:

Plaintext
REDIS_PASSWORD=your_redis_password;DB_PASSWORD=your_postgres_password
Terminal (PowerShell):

PowerShell
$env:REDIS_PASSWORD="your_redis_password"
$env:DB_PASSWORD="your_postgres_password"
4. Run the application & tests
Bash
mvn spring-boot:run
To run the Redis caching and lock verification tests:

Bash
mvn test -Dtest=RedisCachingAndLockTest
Migrating to Local Docker (Optional)
When running Redis locally via Docker instead of Redis Cloud:

Bash
docker run -d --name redis-movie -p 6379:6379 redis:alpine
Then update application.properties to spring.data.redis.host=localhost, spring.data.redis.port=6379, and remove the username/password properties. No Java code changes are required.

Roadmap
[x] PostgreSQL schema & JPA entity relationships

[x] Pessimistic locking for concurrent bookings

[x] Redis Cloud integration & 10-minute atomic seat locking (SeatLockService)

[x] @Cacheable movie catalog with JSON serialization (RedisCacheConfig)

[x] Environment variable configuration for credentials

[ ] REST endpoint for acquiring/releasing temporary seat holds

[ ] @CacheEvict on movie/show updates

[ ] Docker Compose setup for PostgreSQL + Redis + Spring Boot

Author
Ananya Rajput — GitHub
