package com.karan.ticketrush.service;

import com.karan.ticketrush.model.MovieShow;
import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.repository.MovieShowRepository;
import com.karan.ticketrush.repository.SeatRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ShowService {

    private final MovieShowRepository showRepository;
    private final SeatRepository seatRepository;

    public ShowService(MovieShowRepository showRepository, SeatRepository seatRepository) {
        this.showRepository = showRepository;
        this.seatRepository = seatRepository;
    }

    @Transactional
    public MovieShow createShow(MovieShow show, int totalSeats) {
        MovieShow savedShow = showRepository.save(show);

        List<Seat> seats = new ArrayList<>();
        for (int i = 1; i <= totalSeats; i++) {
            Seat seat = new Seat();
            seat.setShow(savedShow);
            seat.setSeatNumber("S" + i);
            seats.add(seat);
        }
        seatRepository.saveAll(seats);

        return savedShow;
    }

    public List<Seat> getSeats(Long showId) {
        return seatRepository.findByShowIdOrderById(showId);
    }
}