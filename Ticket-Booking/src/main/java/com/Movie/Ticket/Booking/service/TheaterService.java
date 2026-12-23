package com.Movie.Ticket.Booking.service;

import com.Movie.Ticket.Booking.dto.CreateScreenRequest;
import com.Movie.Ticket.Booking.dto.CreateTheaterRequest;
import com.Movie.Ticket.Booking.entity.Screen;
import com.Movie.Ticket.Booking.entity.Seat;
import com.Movie.Ticket.Booking.entity.Theater;
import com.Movie.Ticket.Booking.enums.SeatType;
import com.Movie.Ticket.Booking.exception.ResourceNotFoundException;
import com.Movie.Ticket.Booking.repository.ScreenRepository;
import com.Movie.Ticket.Booking.repository.SeatRepository;
import com.Movie.Ticket.Booking.repository.TheaterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TheaterService {
    private final TheaterRepository theaterRepository;
    private final ScreenRepository screenRepository;
    private final SeatRepository seatRepository;

    public Theater createTheater(CreateTheaterRequest request) {
        Theater theater = Theater.builder()
                .name(request.name())
                .city(request.city())
                .address(request.address())
                .build();
        return theaterRepository.save(theater);
    }

    @Transactional
    public Screen addScreenWithSeats(Long theaterId, CreateScreenRequest request) {
        Theater theater = theaterRepository.findById(theaterId)
                .orElseThrow(() -> new ResourceNotFoundException("Theater not found: " + theaterId));

        Screen screen = screenRepository.save(Screen.builder()
                .theater(theater)
                .name(request.name())
                .build());

        List<Seat> seats = new ArrayList<>();
        for (int r = 0; r < request.rows(); r++) {
            String rowLabel = String.valueOf((char) ('A' + r));
            SeatType type = (r >= request.rows() - 2) ? SeatType.PREMIUM : SeatType.REGULAR;
            for (int s = 1; s <= request.seatsPerRow(); s++) {
                seats.add(Seat.builder()
                        .screen(screen)
                        .rowLabel(rowLabel)
                        .seatNumber(s)
                        .seatType(type)
                        .build());
            }
        }
        seatRepository.saveAll(seats);
        return screen;
    }
}