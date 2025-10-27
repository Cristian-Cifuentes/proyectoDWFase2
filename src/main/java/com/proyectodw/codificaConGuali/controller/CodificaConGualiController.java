package com.proyectodw.codificaConGuali.controller;

import com.proyectodw.codificaConGuali.model.Track;
import com.proyectodw.codificaConGuali.model.Estadistica;
import com.proyectodw.codificaConGuali.model.Visitas;
import com.proyectodw.codificaConGuali.repository.TrackRepository;
import com.proyectodw.codificaConGuali.repository.EstadisticaRepository;
import com.proyectodw.codificaConGuali.repository.VisitasRepository;
import com.proyectodw.codificaConGuali.service.BitacoraService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Controller
public class CodificaConGualiController {

    @Autowired
    private TrackRepository trackRepository;

    @Autowired
    private BitacoraService logService;

    @Autowired
    private EstadisticaRepository gameStatRepository;

    @Autowired
    private VisitasRepository visitLogRepository;

    @GetMapping("/")
    public ModelAndView index() {
        visitLogRepository.save(new Visitas());

        ModelAndView modelAndView = new ModelAndView("index");
        List<Track> allTracks = trackRepository.findAll();

        modelAndView.addObject("allTracks", allTracks);

        if (allTracks.isEmpty()) {
            System.out.println("--- Base de datos de Tracks vacía, precargando pistas ---");
            allTracks = new ArrayList<>();
            allTracks.add(new Track("TrazaU", "[[4,0],[4,1],[4,2],[4,3],[4,4],[3,4],[2,4],[1,4],[0,4]]"));
            allTracks.add(new Track("TrazaL", "[[4,0],[3,0],[2,0],[2,1],[2,2]]"));
            allTracks.add(new Track("TrazaZigZag", "[[4,0],[4,1],[3,1],[3,2],[2,2],[2,3],[1,3],[1,4]]"));

            trackRepository.saveAll(allTracks);
            allTracks = trackRepository.findAll();
            modelAndView.addObject("allTracks", allTracks);
            System.out.println("--- Pistas precargadas ---");
        }

        Random rand = new Random();
        if (!allTracks.isEmpty()) {
            Track randomTrack = allTracks.get(rand.nextInt(allTracks.size()));
            modelAndView.addObject("track", randomTrack);
            modelAndView.addObject("trackPathJson", randomTrack.getPath());
            System.out.println("Cargando pista aleatoria: " + randomTrack.getName());
        } else {
            System.out.println("Advertencia: No hay pistas en la base de datos para mostrar.");
            modelAndView.addObject("track", null);
            modelAndView.addObject("trackPathJson", "[]");
        }

        return modelAndView;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/configurar")
    public ModelAndView configurar() {
        ModelAndView modelAndView = new ModelAndView("index");
        List<Track> allTracks = trackRepository.findAll();
        modelAndView.addObject("allTracks", allTracks);

        if (!allTracks.isEmpty()) {
            Random rand = new Random();
            Track randomTrack = allTracks.get(rand.nextInt(allTracks.size()));
            modelAndView.addObject("track", randomTrack);
            modelAndView.addObject("trackPathJson", randomTrack.getPath());
        } else {
            modelAndView.addObject("track", null);
            modelAndView.addObject("trackPathJson", "[]");
        }
        return modelAndView;
    }

    @PostMapping("/log-result")
    public ResponseEntity<String> logGameResult(@RequestBody Map<String, String> payload) {
        System.out.println("--- Recibido POST en /log-result ---");
        System.out.println("Payload recibido: " + payload);

        String trackName = payload.get("trackName");
        String result = payload.get("result");

        if (trackName == null || trackName.isEmpty() || result == null || result.isEmpty()) {
            System.err.println("Error: Datos incompletos recibidos. TrackName=" + trackName + ", Result=" + result);
            return ResponseEntity.badRequest().body("Datos incompletos");
        }

        System.out.println("Intentando guardar GameStat: Track=" + trackName + ", Result=" + result);
        try {
            Estadistica stat = new Estadistica(trackName, result);
            gameStatRepository.save(stat);
            System.out.println("GameStat guardado con éxito.");
            return ResponseEntity.ok("Resultado registrado");
        } catch (Exception e) {
            System.err.println("¡ERROR AL GUARDAR GameStat!");
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error interno al guardar estadística: " + e.getMessage());
        }
    }

    @PostMapping("/save-track")
    public ResponseEntity<String> saveTrack(@RequestBody Track track) {
        trackRepository.save(track);
        logService.logAdminAction("Se guardo: '" + track.getName() + "'");
        return ResponseEntity.ok("Pista guardada con éxito");
    }

    @GetMapping("/admin/export-track")
    public ResponseEntity<byte[]> exportTrack(@RequestParam Long trackId) {
        Track track = trackRepository.findById(trackId)
                .orElseThrow(() -> new RuntimeException("Track no encontrado con ID: " + trackId));

        byte[] trackJsonBytes = track.getPath().getBytes();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setContentDispositionFormData("attachment", track.getName().replaceAll("\\s+", "_") + ".json");

        logService.logAdminAction("Se exporto: '" + track.getName() + "'");
        return ResponseEntity.ok().headers(headers).body(trackJsonBytes);
    }

    @PostMapping("/admin/import-track")
    public ResponseEntity<String> importTrack(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Por favor, selecciona un archivo para subir.");
        }
        try {
            String content = new String(file.getBytes());
            String originalFilename = file.getOriginalFilename();
            String name = (originalFilename != null && originalFilename.contains("."))
                    ? originalFilename.substring(0, originalFilename.lastIndexOf('.'))
                    : (originalFilename != null ? originalFilename : "PistaImportada");

            Track newTrack = new Track(name, content);
            trackRepository.save(newTrack);

            logService.logAdminAction("Se importo: '" + name + "'");
            return ResponseEntity.ok("Pista importada con éxito: " + name);
        } catch (IOException e) {
            logService.logAdminAction("Error al intentar importar pista desde archivo.");
            return ResponseEntity.status(500).body("Error al leer el archivo: " + e.getMessage());
        }
    }
}
