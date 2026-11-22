package com.karan.ticketrush;

import com.karan.ticketrush.exception.SeatNotAvailableException;
import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.model.SeatStatus;
import com.karan.ticketrush.repository.SeatRepository;
import com.karan.ticketrush.service.SeatService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class SeatLockConcurrencyTest {

    private static final int TOTAL_USERS = 100;
    private static final Long SEAT_ID = 10L;

    @Autowired
    private SeatService seatService;

    @Autowired
    private SeatRepository seatRepository;

    @Test
    void onlyOneUserShouldLockTheSameSeat() throws Exception {
        resetSeat();

        ExecutorService executor = Executors.newFixedThreadPool(TOTAL_USERS);
        CountDownLatch ready = new CountDownLatch(TOTAL_USERS);
        CountDownLatch startSignal = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger();
        AtomicInteger rejectedCount = new AtomicInteger();

        for (int i = 1; i <= TOTAL_USERS; i++) {
            final String userId = "user" + i;
            executor.submit(() -> {
                ready.countDown();
                startSignal.await();
                try {
                    seatService.lockSeat(SEAT_ID, userId);
                    successCount.incrementAndGet();
                } catch (SeatNotAvailableException e) {
                    rejectedCount.incrementAndGet();
                }
                return null;
            });
        }

        ready.await();
        startSignal.countDown();
        executor.shutdown();
        executor.awaitTermination(60, TimeUnit.SECONDS);

        System.out.println("Successful locks: " + successCount.get());
        System.out.println("Rejected requests: " + rejectedCount.get());

        assertEquals(1, successCount.get());
        assertEquals(TOTAL_USERS - 1, rejectedCount.get());
    }

    private void resetSeat() {
        Seat seat = seatRepository.findById(SEAT_ID).orElseThrow();
        seat.setStatus(SeatStatus.AVAILABLE);
        seat.setLockedBy(null);
        seat.setLockedUntil(null);
        seatRepository.saveAndFlush(seat);
    }
}