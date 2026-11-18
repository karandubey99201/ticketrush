package com.karan.ticketrush.controller;

import com.karan.ticketrush.dto.CreateShowRequest;
import com.karan.ticketrush.model.Movie;
import com.karan.ticketrush.model.MovieShow;
import com.karan.ticketrush.model.Seat;
import com.karan.ticketrush.repository.MovieRepository;
import com.karan.ticketrush.service.ShowService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    private final ShowService showService;
    private final MovieRepository movieRepository;

    public ShowController(ShowService showService, MovieRepository movieRepository) {
        this.showService = showService;
        this.movieRepository = movieRepository;
    }

    @PostMapping
    public MovieShow createShow(@RequestBody CreateShowRequest request) {
        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new RuntimeException("Movie not found"));

        MovieShow show = new MovieShow();
        show.setMovie(movie);
        show.setStartTime(request.getStartTime());
        show.setScreenName(request.getScreenName());
        show.setPrice(request.getPrice());

        return showService.createShow(show, request.getTotalSeats());
    }

    @GetMapping("/{showId}/seats")
    public List<Seat> getSeats(@PathVariable Long showId) {
        return showService.getSeats(showId);
    }
}