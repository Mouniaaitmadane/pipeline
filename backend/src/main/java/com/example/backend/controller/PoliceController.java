package com.example.backend.controller;

import com.example.backend.dto.PoliceDto;
import com.example.backend.service.PoliceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/polices")
@CrossOrigin(origins = "http://localhost:4200")
public class PoliceController {

    private final PoliceService service;

    public PoliceController(PoliceService service) {
        this.service = service;
    }

    @GetMapping
    public List<PoliceDto> getAll() {
        return service.liste();
    }

    @GetMapping("/{id}")
    public PoliceDto getById(@PathVariable Long id) {
        return service.getParId(id);
    }

    @PostMapping
    public ResponseEntity<PoliceDto> createWithPdf(
            @RequestPart("data") PoliceDto dto,
            @RequestPart(value = "file", required = false) MultipartFile file
    ) throws IOException {

        PoliceDto created = service.creerAvecPdf(dto, file);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public PoliceDto update(@PathVariable Long id, @RequestBody PoliceDto dto) {
        return service.modifier(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.supprimer(id);
    }

}
