package com.Movie.Ticket.Booking.controller;

import com.Movie.Ticket.Booking.dto.CreateShowRequest;
import com.Movie.Ticket.Booking.dto.ShowSeatResponse;
import com.Movie.Ticket.Booking.entity.Show;
import com.Movie.Ticket.Booking.service.ShowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/shows")
@RequiredArgsConstructor
public class ShowController {
    private final ShowService showService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Show createShow(@RequestBody CreateShowRequest request) {
        return showService.createShow(request);
    }

    @GetMapping
    public List<Show> findShows(@RequestParam Long movieId, @RequestParam String city) {
        return showService.findShows(movieId, city);
    }

    @GetMapping("/{showId}/seats")
    public List<ShowSeatResponse> getShowSeats(@PathVariable Long showId) {
        return showService.getShowSeats(showId);
    }
}