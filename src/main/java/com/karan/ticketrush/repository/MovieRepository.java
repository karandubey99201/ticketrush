package com.karan.ticketrush.repository;

import com.karan.ticketrush.model.Movie;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieRepository extends JpaRepository<Movie, Long> {
}