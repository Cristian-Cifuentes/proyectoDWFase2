package com.proyectodw.codificaConGuali.repository;

import com.proyectodw.codificaConGuali.model.Visitas;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface VisitasRepository extends JpaRepository<Visitas, Long> {

    List<VisitasRepository> findByVisitTimeBetween(LocalDateTime start, LocalDateTime end);

    long countByVisitTimeBetween(LocalDateTime start, LocalDateTime end);
}
