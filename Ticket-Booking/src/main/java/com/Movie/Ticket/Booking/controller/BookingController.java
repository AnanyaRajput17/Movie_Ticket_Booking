package com.Movie.Ticket.Booking.controller;

import com.Movie.Ticket.Booking.dto.BookingRequest;
import com.Movie.Ticket.Booking.dto.BookingResponse;
import com.Movie.Ticket.Booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(@RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }
}