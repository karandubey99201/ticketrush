package com.karan.ticketrush.controller;

import com.karan.ticketrush.model.Booking;
import com.karan.ticketrush.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public Booking bookSeat(@RequestParam Long seatId, Authentication authentication) {
        return bookingService.bookSeat(seatId, authentication.getName());
    }

    @GetMapping
    public List<Booking> getMyBookings(Authentication authentication) {
        return bookingService.getBookingsByUser(authentication.getName());
    }
}