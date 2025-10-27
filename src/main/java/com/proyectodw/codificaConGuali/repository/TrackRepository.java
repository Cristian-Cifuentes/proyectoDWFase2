package com.proyectodw.codificaConGuali.repository;

import com.proyectodw.codificaConGuali.model.Track;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TrackRepository extends JpaRepository<Track, Long> {
}