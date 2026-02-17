package com.example.backend.controller;

import com.example.backend.dto.ClientDto;
import com.example.backend.dto.ProspectDto;
import com.example.backend.service.ProspectService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/prospects")
@CrossOrigin(origins = "http://localhost:4200")
public class ProspectController {

    private final ProspectService service;

    public ProspectController(ProspectService service) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<?> creer(@RequestBody ProspectDto dto) {
        try {
            ProspectDto saved = service.creer(dto);
            return ResponseEntity.ok(saved);
        } catch (ResponseStatusException ex) {
            return ResponseEntity
                    .status(ex.getStatusCode())
                    .body(Map.of("message", ex.getReason()));
        }
    }

    // READ ALL
    @GetMapping
    public List<ProspectDto> liste() {
        return service.liste();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public ProspectDto getParId(@PathVariable Long id) {
        return service.getParId(id);
    }

    @GetMapping("/search")
    public Page<ProspectDto> searchClients(
            @RequestParam String typeProspect,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page) {
        return service.chercher(typeProspect, keyword, page, 5);
    }

    // UPDATE
    @PutMapping("/{id}")
    public ProspectDto modifier(@PathVariable Long id, @RequestBody ProspectDto dto) {
        return service.modifier(id, dto);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.supprimer(id);
    }

}
