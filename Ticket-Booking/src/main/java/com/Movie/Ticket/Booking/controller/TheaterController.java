package com.Movie.Ticket.Booking.controller;

import com.Movie.Ticket.Booking.dto.CreateScreenRequest;
import com.Movie.Ticket.Booking.dto.CreateTheaterRequest;
import com.Movie.Ticket.Booking.entity.Screen;
import com.Movie.Ticket.Booking.entity.Theater;
import com.Movie.Ticket.Booking.service.TheaterService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/theaters")
@RequiredArgsConstructor
public class TheaterController {
    private final TheaterService theaterService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Theater createTheater(@RequestBody CreateTheaterRequest request) {
        return theaterService.createTheater(request);
    }

    @PostMapping("/{theaterId}/screens")
    @ResponseStatus(HttpStatus.CREATED)
    public Screen addScreen(@PathVariable Long theaterId, @RequestBody CreateScreenRequest request) {
        return theaterService.addScreenWithSeats(theaterId, request);
    }
}