package com.karan.ticketrush.controller;

import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.service.SeatService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    public SeatController(SeatService seatService) {
        this.seatService = seatService;
    }

    @PostMapping("/{seatId}/lock")
    public Seat lockSeat(@PathVariable Long seatId, Authentication authentication) {
        return seatService.lockSeat(seatId, authentication.getName());
    }
}