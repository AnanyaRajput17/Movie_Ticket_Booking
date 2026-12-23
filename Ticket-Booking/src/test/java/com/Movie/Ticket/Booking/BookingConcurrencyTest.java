package com.Movie.Ticket.Booking;

import com.Movie.Ticket.Booking.dto.BookingRequest;
import com.Movie.Ticket.Booking.exception.SeatUnavailableException;
import com.Movie.Ticket.Booking.service.BookingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class BookingConcurrencyTest {

    @Autowired
    private BookingService bookingService;

    @Test
    void shouldAllowOnlyOneUserToBookSameSeatConcurrently() throws InterruptedException {
        int threads = 5;
        Long showId = 1L;
        Long seatId = 7L;

        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failureCount = new AtomicInteger(0);

        for (int i = 1; i <= threads; i++) {
            long userId = 200L + i;
            executor.submit(() -> {
                try {
                    startGate.await();
                    bookingService.createBooking(new BookingRequest(userId, showId, List.of(seatId)));
                    successCount.incrementAndGet();
                } catch (SeatUnavailableException | ObjectOptimisticLockingFailureException e) {
                    failureCount.incrementAndGet();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        startGate.countDown();
        doneGate.await();
        executor.shutdown();

        System.out.println("Success: " + successCount.get() + ", Failure: " + failureCount.get());

        assertEquals(1, successCount.get());
        assertEquals(threads - 1, failureCount.get());
    }
}