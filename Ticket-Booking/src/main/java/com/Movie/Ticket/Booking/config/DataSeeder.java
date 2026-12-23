package com.Movie.Ticket.Booking.config;

import com.Movie.Ticket.Booking.entity.*;
import com.Movie.Ticket.Booking.enums.SeatStatus;
import com.Movie.Ticket.Booking.enums.SeatType;
import com.Movie.Ticket.Booking.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;
    private final MovieRepository movieRepository;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    @Override
    @Transactional
    public void run(String... args) {
        if (theaterRepository.count() > 0) {
            return;
        }

        Theater theater = new Theater();
        theater.setName("PVR Pacific Mall");
        theater.setCity("Dehradun");
        theater = theaterRepository.save(theater);

        Screen screen = new Screen();
        screen.setName("Screen 1");
        screen.setTheater(theater);
        screen = screenRepository.save(screen);

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            Seat seat = new Seat();
            seat.setScreen(screen);
            seat.setRowLabel("A");
            seat.setSeatNumber(i);
            seat.setSeatType(i <= 5 ? SeatType.REGULAR : SeatType.PREMIUM);
            seats.add(seat);
        }
        seats = seatRepository.saveAll(seats);

        Movie movie = new Movie();
        movie.setTitle("Interstellar");
        movie.setGenre("Sci-Fi");
        movie.setDurationMins(169);
        movie = movieRepository.save(movie);

        Show show = new Show();
        show.setMovie(movie);
        show.setScreen(screen);
        show.setStartTime(LocalDateTime.now().plusDays(1));
        show.setEndTime(LocalDateTime.now().plusDays(1).plusMinutes(169));
        show.setPrice(BigDecimal.valueOf(250));
        show = showRepository.save(show);

        List<ShowSeat> showSeats = new ArrayList<>();
        for (Seat seat : seats) {
            ShowSeat showSeat = new ShowSeat();
            showSeat.setShow(show);
            showSeat.setSeat(seat);
            showSeat.setStatus(SeatStatus.AVAILABLE);
            showSeats.add(showSeat);
        }
        showSeatRepository.saveAll(showSeats);

        System.out.println("Seeded: 1 Theater, 1 Screen, 10 Seats, 1 Movie, 1 Show, 10 ShowSeats.");
    }
}