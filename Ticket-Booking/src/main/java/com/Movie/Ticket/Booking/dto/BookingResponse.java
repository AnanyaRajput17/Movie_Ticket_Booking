package com.Movie.Ticket.Booking.dto;

import com.Movie.Ticket.Booking.enums.BookingStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BookingResponse(
        Long bookingId,
        Long userId,
        Long showId,
        List<String> seats,
        BigDecimal totalAmount,
        BookingStatus status,
        LocalDateTime createdAt
) {}