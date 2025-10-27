package com.proyectodw.codificaConGuali.repository;

import com.proyectodw.codificaConGuali.model.Estadistica;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface EstadisticaRepository extends JpaRepository<Estadistica, Long> {
    List<Estadistica> findByTimestampBetween(LocalDateTime start, LocalDateTime end);
}