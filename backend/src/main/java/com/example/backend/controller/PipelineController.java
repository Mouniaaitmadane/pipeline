package com.example.backend.controller;

import com.example.backend.dto.PipelineDto;
import com.example.backend.entity.EtapePipeline;
import com.example.backend.service.PipelineService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pipelines")
@CrossOrigin(origins = "http://localhost:4200")
public class PipelineController {

    private final PipelineService pipelineService;

    public PipelineController(PipelineService pipelineService) {
        this.pipelineService = pipelineService;
    }

    // CREATE
    @PostMapping
    public PipelineDto creer(@RequestBody PipelineDto dto) {
        return pipelineService.creer(dto);
    }

    // READ ALL
    @GetMapping
    public List<PipelineDto> liste() {
        return pipelineService.liste();
    }

    // READ BY ID
    @GetMapping("/{id}")
    public PipelineDto getParId(@PathVariable Long id) {
        return pipelineService.getParId(id);
    }

    // READ BY CLIENT
    @GetMapping("/client/{clientId}")
    public PipelineDto getParClient(@PathVariable Long clientId) {
        return pipelineService.getParClient(clientId);
    }

    // UPDATE
    @PutMapping("/{id}")
    public PipelineDto modifier(
            @PathVariable Long id,
            @RequestBody PipelineDto dto) {
        return pipelineService.modifier(id, dto);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        pipelineService.supprimer(id);
    }

    // Kanban
    @GetMapping("/kanban")
    public ResponseEntity<?> kanban(){
        return ResponseEntity.ok(pipelineService.getKanban());
    }

    @PutMapping("/{id}/etape")
    public PipelineDto changerEtape(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String etapeStr = body.get("etape");        // optional
        String commentaires = body.get("commentaires"); // optional

        return pipelineService.changerEtape(id, etapeStr, commentaires);
    }


    @GetMapping("/stats")
    public ResponseEntity<?> stats(){

        Map<String,Object> map = new HashMap<>();
        map.put("total", pipelineService.totalOpportunites());
        map.put("signes", pipelineService.totalSignes());

        return ResponseEntity.ok(map);
    }
}
