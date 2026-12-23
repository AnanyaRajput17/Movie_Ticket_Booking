package com.Movie.Ticket.Booking.service;

import com.Movie.Ticket.Booking.dto.BookingRequest;
import com.Movie.Ticket.Booking.dto.BookingResponse;
import com.Movie.Ticket.Booking.entity.Booking;
import com.Movie.Ticket.Booking.entity.Show;
import com.Movie.Ticket.Booking.entity.ShowSeat;
import com.Movie.Ticket.Booking.enums.BookingStatus;
import com.Movie.Ticket.Booking.enums.SeatStatus;
import com.Movie.Ticket.Booking.repository.BookingRepository;
import com.Movie.Ticket.Booking.repository.ShowRepository;
import com.Movie.Ticket.Booking.repository.ShowSeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final ShowSeatRepository showSeatRepository;
    private final ShowRepository showRepository;
    private final BookingRepository bookingRepository;
    private final SeatLockService seatLockService;


    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        for (Long seatId : request.seatIds()) {
            if (seatLockService.isLockedByOther(request.showId(), seatId, request.userId())) {
                throw new IllegalStateException("Seat " + seatId + " is currently held by another user.");
            }
        }

        List<ShowSeat> showSeats = showSeatRepository.findByShowIdAndSeatIdInWithLock(
                request.showId(), request.seatIds()
        );

        for (ShowSeat showSeat : showSeats) {
            if (showSeat.getStatus() != SeatStatus.AVAILABLE) {
                throw new IllegalStateException("Seat " + showSeat.getSeat().getId() + " is not available.");
            }
            showSeat.setStatus(SeatStatus.BOOKED);
        }

        showSeatRepository.saveAll(showSeats);

        Show show = showRepository.findById(request.showId())
                .orElseThrow(() -> new IllegalStateException("Show not found: " + request.showId()));

        BigDecimal totalAmount = show.getPrice().multiply(BigDecimal.valueOf(showSeats.size()));

        Booking booking = Booking.builder()
                .userId(request.userId())
                .show(show)
                .showSeats(showSeats)
                .totalAmount(totalAmount)
                .status(BookingStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        for (Long seatId : request.seatIds()) {
            seatLockService.releaseSeatLock(request.showId(), seatId, request.userId());
        }

        return mapToResponse(savedBooking);
    }

private BookingResponse mapToResponse(Booking booking) {
    List<String> seats = booking.getShowSeats().stream()
            .map(ss -> ss.getSeat().getRowLabel() + ss.getSeat().getSeatNumber())
            .toList();

    return new BookingResponse(
            booking.getId(),
            booking.getUserId(),
            booking.getShow().getId(),
            seats,
            booking.getTotalAmount(),
            booking.getStatus(),
            booking.getCreatedAt()
    );
}
}