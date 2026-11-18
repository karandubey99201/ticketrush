package com.karan.ticketrush.repository;

import com.karan.ticketrush.model.MovieShow;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovieShowRepository extends JpaRepository<MovieShow, Long> {
}