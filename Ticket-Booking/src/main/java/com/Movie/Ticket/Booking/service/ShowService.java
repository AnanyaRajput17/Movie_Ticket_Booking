package com.Movie.Ticket.Booking.service;

import com.Movie.Ticket.Booking.dto.CreateShowRequest;
import com.Movie.Ticket.Booking.dto.ShowSeatResponse;
import com.Movie.Ticket.Booking.entity.Movie;
import com.Movie.Ticket.Booking.entity.Screen;
import com.Movie.Ticket.Booking.entity.Seat;
import com.Movie.Ticket.Booking.entity.Show;
import com.Movie.Ticket.Booking.entity.ShowSeat;
import com.Movie.Ticket.Booking.enums.SeatStatus;
import com.Movie.Ticket.Booking.exception.ResourceNotFoundException;
import com.Movie.Ticket.Booking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShowService {
    private final ShowRepository showRepository;
    private final MovieRepository movieRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;

    @Transactional
    public Show createShow(CreateShowRequest request) {
        Movie movie = movieRepository.findById(request.movieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie not found: " + request.movieId()));
        Screen screen = screenRepository.findById(request.screenId())
                .orElseThrow(() -> new ResourceNotFoundException("Screen not found: " + request.screenId()));

        Show show = showRepository.save(Show.builder()
                .movie(movie)
                .screen(screen)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .price(request.price())
                .build());

        List<Seat> seats = seatRepository.findByScreenId(screen.getId());
        List<ShowSeat> showSeats = seats.stream()
                .map(seat -> ShowSeat.builder()
                        .show(show)
                        .seat(seat)
                        .status(SeatStatus.AVAILABLE)
                        .build())
                .toList();

        showSeatRepository.saveAll(showSeats);
        return show;
    }

    public List<Show> findShows(Long movieId, String city) {
        return showRepository.findByMovieIdAndScreenTheaterCityIgnoreCase(movieId, city);
    }

    public List<ShowSeatResponse> getShowSeats(Long showId) {
        return showSeatRepository.findByShowId(showId).stream()
                .map(ss -> new ShowSeatResponse(
                        ss.getId(),
                        ss.getSeat().getId(),
                        ss.getSeat().getRowLabel() + ss.getSeat().getSeatNumber(),
                        ss.getSeat().getSeatType(),
                        ss.getStatus()
                ))
                .toList();
    }
}