package com.Movie.Ticket.Booking.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CreateShowRequest(
        Long movieId,
        Long screenId,
        LocalDateTime startTime,
        LocalDateTime endTime,
        BigDecimal price
) {}