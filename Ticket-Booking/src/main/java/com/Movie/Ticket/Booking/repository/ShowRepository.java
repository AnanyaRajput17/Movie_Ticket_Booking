package com.Movie.Ticket.Booking.repository;

import com.Movie.Ticket.Booking.entity.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ShowRepository extends JpaRepository<Show, Long> {
    List<Show> findByMovieIdAndScreenTheaterCityIgnoreCase(Long movieId, String city);
}