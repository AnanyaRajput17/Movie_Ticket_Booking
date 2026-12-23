package com.Movie.Ticket.Booking.dto;

import java.util.List;

public record BookingRequest(Long userId, Long showId, List<Long> seatIds) {}