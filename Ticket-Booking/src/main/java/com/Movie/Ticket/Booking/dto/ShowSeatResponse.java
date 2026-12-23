package com.Movie.Ticket.Booking.dto;

import com.Movie.Ticket.Booking.enums.SeatStatus;
import com.Movie.Ticket.Booking.enums.SeatType;

public record ShowSeatResponse(
        Long showSeatId,
        Long seatId,
        String seatLabel,
        SeatType seatType,
        SeatStatus status
) {}