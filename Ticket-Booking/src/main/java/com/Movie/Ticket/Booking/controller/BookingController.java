package com.Movie.Ticket.Booking.controller;

import com.Movie.Ticket.Booking.dto.BookingRequest;
import com.Movie.Ticket.Booking.dto.BookingResponse;
import com.Movie.Ticket.Booking.service.BookingService;
import com.Movie.Ticket.Booking.service.RateLimitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;
    private final RateLimitService rateLimitService;

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
        if (!rateLimitService.isAllowed(request.userId())) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", "Too many booking attempts. Please wait a minute and try again."));
        }
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}