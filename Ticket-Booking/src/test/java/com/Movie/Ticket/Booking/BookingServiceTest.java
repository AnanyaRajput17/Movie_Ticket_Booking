package com.Movie.Ticket.Booking;

import com.Movie.Ticket.Booking.dto.BookingRequest;
import com.Movie.Ticket.Booking.dto.BookingResponse;
import com.Movie.Ticket.Booking.enums.BookingStatus;
import com.Movie.Ticket.Booking.exception.SeatUnavailableException;
import com.Movie.Ticket.Booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void shouldBookAvailableSeatSuccessfully() {
        BookingRequest request = new BookingRequest(101L, 1L, List.of(5L));

        BookingResponse response = bookingService.createBooking(request);

        assertNotNull(response.bookingId());
        assertEquals(BookingStatus.CONFIRMED, response.status());
        assertEquals(1, response.seats().size());
    }

    @Test
    void shouldThrowExceptionWhenBookingAlreadyBookedSeat() {
        BookingRequest firstRequest = new BookingRequest(101L, 1L, List.of(6L));
        bookingService.createBooking(firstRequest);

        BookingRequest secondRequest = new BookingRequest(102L, 1L, List.of(6L));

        assertThrows(SeatUnavailableException.class, () -> {
            bookingService.createBooking(secondRequest);
        });
    }
}