package com.proyectodw.codificaConGuali.repository;

import com.proyectodw.codificaConGuali.model.Usuarios;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuariosRepository extends JpaRepository<Usuarios, Long> {
    
    Optional<Usuarios> findByUsername(String username);
}