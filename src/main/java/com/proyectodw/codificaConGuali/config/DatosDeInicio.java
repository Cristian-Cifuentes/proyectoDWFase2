package com.proyectodw.codificaConGuali.config;

import com.proyectodw.codificaConGuali.model.Usuarios;
import com.proyectodw.codificaConGuali.repository.UsuariosRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosDeInicio {

    @Bean
    public CommandLineRunner loadData(UsuariosRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("Fernando").isEmpty()) {
                
                Usuarios admin = new Usuarios();
                admin.setUsername("Fernando");
                
                admin.setPassword(passwordEncoder.encode("123456"));
                
                admin.setRole("ROLE_ADMIN");
                
                userRepository.save(admin);
            }
        };
    }
}
