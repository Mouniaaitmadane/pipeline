package com.example.backend.controller;

import com.example.backend.dto.ClientDto;
import com.example.backend.service.ClientService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/clients")
@CrossOrigin("http://localhost:4200")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    // CREATE CLIENT
    @PostMapping
    public ResponseEntity<?> creer(@RequestBody ClientDto dto) {
        try {
            ClientDto saved = service.creer(dto);
            return ResponseEntity.ok(saved);
        } catch (ResponseStatusException ex) {
            // Correct method to get status code
            return ResponseEntity
                    .status(ex.getStatusCode()) // <-- was getStatus()
                    .body(Map.of("message", ex.getReason()));
        }
    }


    // LIST ALL CLIENTS
    @GetMapping
    public List<ClientDto> liste() {
        return service.liste();
    }

    @GetMapping("/search")
    public Page<ClientDto> searchClients(
            @RequestParam String typeClient,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page) {
        return service.chercher(typeClient, keyword, page, 5); // 5 items per page
    }


    // GET CLIENT BY ID
    @GetMapping("/{id}")
    public ClientDto get(@PathVariable Long id) {
        return service.getParId(id);
    }

    // UPDATE CLIENT (client type cannot be changed)
    @PutMapping("/{id}")
    public ClientDto modifier(@PathVariable Long id, @RequestBody ClientDto dto) {
        return service.modifier(id, dto);
    }

    // DELETE CLIENT
    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
