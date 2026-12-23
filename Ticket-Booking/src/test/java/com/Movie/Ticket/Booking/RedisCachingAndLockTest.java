package com.Movie.Ticket.Booking;

import com.Movie.Ticket.Booking.entity.Movie;
import com.Movie.Ticket.Booking.service.MovieService;
import com.Movie.Ticket.Booking.service.SeatLockService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;

import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class RedisCachingAndLockTest {

    @Autowired
    private MovieService movieService;

    @Autowired
    private SeatLockService seatLockService;

    @Autowired
    private CacheManager cacheManager;

    @Test
    void comparePostgresVsRedisTiming() {
        Objects.requireNonNull(cacheManager.getCache("movies")).clear();

        long startDb = System.nanoTime();
        List<Movie> fromDb = movieService.getAllMovies();
        long dbTimeMs = (System.nanoTime() - startDb) / 1_000_000;

        long startRedis = System.nanoTime();
        List<Movie> fromRedis = movieService.getAllMovies();
        long redisTimeMs = (System.nanoTime() - startRedis) / 1_000_000;

        System.out.println("Movies fetched: " + fromDb.size() + " | " + fromRedis.size());
        System.out.println("1st call (PostgreSQL - Cache MISS): " + dbTimeMs + " ms");
        System.out.println("2nd call (Redis      - Cache HIT):  " + redisTimeMs + " ms");
    }

    @Test
    void testTemporarySeatLockInRedis() {
        Long showId = 1L;
        Long seatId = 1L;
        Long user1 = 101L;
        Long user2 = 202L;

        seatLockService.releaseSeatLock(showId, seatId, user1);

        boolean user1Locked = seatLockService.tryLockSeat(showId, seatId, user1);
        boolean user2Locked = seatLockService.tryLockSeat(showId, seatId, user2);

        System.out.println("User 1 lock acquired: " + user1Locked);
        System.out.println("User 2 lock acquired: " + user2Locked);

        assertTrue(user1Locked);
        assertFalse(user2Locked);
        assertTrue(seatLockService.isLockedByOther(showId, seatId, user2));

        seatLockService.releaseSeatLock(showId, seatId, user1);
    }
}