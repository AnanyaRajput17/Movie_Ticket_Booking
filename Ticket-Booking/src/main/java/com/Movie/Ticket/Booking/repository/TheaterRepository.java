package com.Movie.Ticket.Booking.repository;

import com.Movie.Ticket.Booking.entity.Theater;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TheaterRepository extends JpaRepository<Theater, Long> {}