package com.proyectodw.codificaConGuali.repository;

import com.proyectodw.codificaConGuali.model.Bitacora;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {
    List<Bitacora> findAllByOrderByTimestampDesc();
}