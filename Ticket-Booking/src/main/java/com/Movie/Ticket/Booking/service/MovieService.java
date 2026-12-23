package com.Movie.Ticket.Booking.service;

import com.Movie.Ticket.Booking.dto.CreateMovieRequest;
import com.Movie.Ticket.Booking.entity.Movie;
import com.Movie.Ticket.Booking.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MovieService {
    private final MovieRepository movieRepository;

    public Movie createMovie(CreateMovieRequest request) {
        Movie movie = Movie.builder()
                .title(request.title())
                .durationMins(request.durationMins())
                .language(request.language())
                .genre(request.genre())
                .build();
        return movieRepository.save(movie);
    }
    @Cacheable(value = "movies", key = "'all'")
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }
}