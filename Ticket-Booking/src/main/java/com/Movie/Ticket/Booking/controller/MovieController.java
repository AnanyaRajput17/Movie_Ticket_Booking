package com.Movie.Ticket.Booking.controller;

import com.Movie.Ticket.Booking.dto.CreateMovieRequest;
import com.Movie.Ticket.Booking.entity.Movie;
import com.Movie.Ticket.Booking.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
public class MovieController {
    private final MovieService movieService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Movie createMovie(@RequestBody CreateMovieRequest request) {
        return movieService.createMovie(request);
    }

    @GetMapping
    public List<Movie> getAllMovies() {
        return movieService.getAllMovies();
    }
}