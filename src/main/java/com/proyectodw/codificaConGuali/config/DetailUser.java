package com.proyectodw.codificaConGuali.config;

import com.proyectodw.codificaConGuali.model.Usuarios;
import com.proyectodw.codificaConGuali.repository.UsuariosRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class DetailUser implements UserDetailsService {

    private final UsuariosRepository adminUserRepository;

    public DetailUser(UsuariosRepository adminUserRepository) {
        this.adminUserRepository = adminUserRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        return adminUserRepository
                .findByUsername(username)
                .map(this::toUserDetails) 
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));
    }

    private UserDetails toUserDetails(Usuarios adminUser) {
        return User.builder()
                .username(adminUser.getUsername())
                .password(adminUser.getPassword())
                .authorities(adminUser.getRole()) 

                
                .build();
    }
}