package com.Movie.Ticket.Booking.repository;

import com.Movie.Ticket.Booking.entity.ShowSeat;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ShowSeatRepository extends JpaRepository<ShowSeat, Long> {
    List<ShowSeat> findByShowId(Long showId);
    List<ShowSeat> findByShowIdAndSeatIdIn(Long showId, List<Long> seatIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ss FROM ShowSeat ss WHERE ss.show.id = :showId AND ss.seat.id IN :seatIds ORDER BY ss.seat.id")
    List<ShowSeat> findByShowIdAndSeatIdInWithLock(
            @Param("showId") Long showId,
            @Param("seatIds") List<Long> seatIds
    );
}