package com.proyectodw.codificaConGuali.service;

import com.proyectodw.codificaConGuali.model.Bitacora;
import com.proyectodw.codificaConGuali.repository.BitacoraRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import java.util.List; 

@Service 
public class BitacoraService {

    private final BitacoraRepository activityLogRepository;

    public BitacoraService(BitacoraRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void logAdminAction(String action) {
        String username = "SISTEMA";

        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();

        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else if (principal != null) {
            username = principal.toString();
        }

        Bitacora logEntry = new Bitacora(username, action);

        activityLogRepository.save(logEntry);
    }

    public List<Bitacora> getAllLogs() {
        return activityLogRepository.findAllByOrderByTimestampDesc();
    }
}

