package com.karan.ticketrush.service;

import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.model.SeatStatus;
import com.karan.ticketrush.repository.SeatRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class SeatLockExpiryJob {

    private final SeatRepository seatRepository;

    public SeatLockExpiryJob(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredLocks() {
        List<Seat> expiredSeats = seatRepository
                .findByStatusAndLockedUntilBefore(SeatStatus.LOCKED, LocalDateTime.now());

        for (Seat seat : expiredSeats) {
            seat.setStatus(SeatStatus.AVAILABLE);
            seat.setLockedBy(null);
            seat.setLockedUntil(null);
        }

        if (!expiredSeats.isEmpty()) {
            System.out.println("Released " + expiredSeats.size() + " expired seat lock(s)");
        }
    }
}