package com.karan.ticketrush.controller;

import com.karan.ticketrush.model.Booking;
import com.karan.ticketrush.service.BookingService;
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
    public Booking bookSeat(@RequestParam Long seatId, @RequestParam String userId) {
        return bookingService.bookSeat(seatId, userId);
    }

    @GetMapping
    public List<Booking> getBookings(@RequestParam String userId) {
        return bookingService.getBookingsByUser(userId);
    }
}