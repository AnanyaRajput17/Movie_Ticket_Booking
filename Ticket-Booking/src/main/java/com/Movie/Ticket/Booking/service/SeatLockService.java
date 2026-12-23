package com.Movie.Ticket.Booking.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class SeatLockService {

    private final StringRedisTemplate redisTemplate;
    private static final Duration LOCK_TTL = Duration.ofMinutes(10);

    private String buildKey(Long showId, Long seatId) {
        return "seat_lock:" + showId + ":" + seatId;
    }

    public boolean tryLockSeat(Long showId, Long seatId, Long userId) {
        String key = buildKey(showId, seatId);
        Boolean acquired = redisTemplate.opsForValue()
                .setIfAbsent(key, String.valueOf(userId), LOCK_TTL);
        return Boolean.TRUE.equals(acquired);
    }

    public boolean isLockedByOther(Long showId, Long seatId, Long userId) {
        String key = buildKey(showId, seatId);
        String holder = redisTemplate.opsForValue().get(key);
        return holder != null && !holder.equals(String.valueOf(userId));
    }

    public void releaseSeatLock(Long showId, Long seatId, Long userId) {
        String key = buildKey(showId, seatId);
        String holder = redisTemplate.opsForValue().get(key);
        if (String.valueOf(userId).equals(holder)) {
            redisTemplate.delete(key);
        }
    }
}