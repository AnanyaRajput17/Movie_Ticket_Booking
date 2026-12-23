package com.Movie.Ticket.Booking.dto;

public record CreateMovieRequest(String title, Integer durationMins, String language, String genre) {}