package com.karan.ticketrush.service;

import com.karan.ticketrush.exception.SeatNotAvailableException;
import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.model.SeatStatus;
import com.karan.ticketrush.repository.SeatRepository;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SeatService {

    private static final int LOCK_DURATION_MINUTES = 5;

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public Seat lockSeat(Long seatId, String userId) {
        Seat seat = seatRepository.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        if (!isAvailable(seat)) {
            throw new SeatNotAvailableException("Seat is not available");
        }

        seat.setStatus(SeatStatus.LOCKED);
        seat.setLockedBy(userId);
        seat.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_DURATION_MINUTES));

        try {
            return seatRepository.saveAndFlush(seat);
        } catch (ObjectOptimisticLockingFailureException e) {
            throw new SeatNotAvailableException("Seat was just taken by another user");
        }
    }

    private boolean isAvailable(Seat seat) {
        if (seat.getStatus() == SeatStatus.AVAILABLE) {
            return true;
        }
        if (seat.getStatus() == SeatStatus.LOCKED) {
            return seat.getLockedUntil() != null
                    && seat.getLockedUntil().isBefore(LocalDateTime.now());
        }
        return false;
    }
}