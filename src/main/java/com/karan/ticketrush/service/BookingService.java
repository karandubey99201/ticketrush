package com.karan.ticketrush.service;

import com.karan.ticketrush.exception.SeatNotAvailableException;
import com.karan.ticketrush.model.Booking;
import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.model.SeatStatus;
import com.karan.ticketrush.repository.BookingRepository;
import com.karan.ticketrush.repository.SeatRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    public BookingService(SeatRepository seatRepository, BookingRepository bookingRepository) {
        this.seatRepository = seatRepository;
        this.bookingRepository = bookingRepository;
    }

    @Transactional
    public Booking bookSeat(Long seatId, String userId) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        validateLock(seat, userId);

        double amount = seat.getShow().getPrice();
        if (!processMockPayment(userId, amount)) {
            throw new RuntimeException("Payment failed");
        }

        seat.setStatus(SeatStatus.BOOKED);
        seat.setLockedUntil(null);

        try {
            seatRepository.saveAndFlush(seat);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new SeatNotAvailableException("Seat state changed, please try again");
        }

        Booking booking = new Booking();
        booking.setSeat(seat);
        booking.setUserId(userId);
        booking.setAmount(amount);
        return bookingRepository.save(booking);
    }

    public List<Booking> getBookingsByUser(String userId) {
        return bookingRepository.findByUserId(userId);
    }

    private void validateLock(Seat seat, String userId) {
        if (seat.getStatus() != SeatStatus.LOCKED) {
            throw new SeatNotAvailableException("Seat is not locked");
        }
        if (!userId.equals(seat.getLockedBy())) {
            throw new SeatNotAvailableException("Seat is locked by another user");
        }
        if (seat.getLockedUntil() == null || seat.getLockedUntil().isBefore(LocalDateTime.now())) {
            throw new SeatNotAvailableException("Seat lock has expired");
        }
    }

    private boolean processMockPayment(String userId, double amount) {
        return true;
    }
}