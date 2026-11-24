package com.karan.ticketrush.repository;

import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.model.SeatStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByShowIdOrderById(Long showId);

    List<Seat> findByStatusAndLockedUntilBefore(SeatStatus status, LocalDateTime time);
}