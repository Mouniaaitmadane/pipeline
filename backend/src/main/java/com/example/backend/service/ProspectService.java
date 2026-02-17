package com.example.backend.service;

import com.example.backend.dto.ClientDto;
import com.example.backend.dto.ProspectDto;
import com.example.backend.entity.*;
import com.example.backend.mapper.ClientMapper;
import com.example.backend.mapper.ProspectMapper;
import com.example.backend.repository.ClientRepository;
import com.example.backend.repository.PipelineRepository;
import com.example.backend.repository.ProspectRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProspectService {

    private final ProspectRepository repo;
    private final ClientRepository clientRepository;
    private final PipelineRepository pipelineRepository;

    public ProspectService(
            ProspectRepository repo,
            ClientRepository clientRepository,
            PipelineRepository pipelineRepository) {
        this.repo = repo;
        this.clientRepository = clientRepository;
        this.pipelineRepository = pipelineRepository;
    }

    // CREATE PROSPECT
    public ProspectDto creer(ProspectDto dto) {

        if (dto.getCin() != null && repo.existsByCin(dto.getCin())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Prospect avec ce CIN existe déjà");
        }

        if (dto.getEmail() != null && repo.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Prospect avec cet email existe déjà");
        }

        if (dto.getRaisonSociale() != null &&
                repo.existsByRaisonSociale(dto.getRaisonSociale())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Entreprise existe déjà");
        }

        Prospect p = ProspectMapper.toEntity(dto);

        if ("professionnel".equals(dto.getTypeProspect()) && dto.getRepresentant() != null) {
            Representant r = new Representant();
            r.setNom(dto.getRepresentant().getNom());
            r.setPrenom(dto.getRepresentant().getPrenom());
            r.setEmail(dto.getRepresentant().getEmail());
            r.setTelephone(dto.getRepresentant().getTelephone());
            r.setCin(dto.getRepresentant().getCin());
            r.setProspect(p);
            p.setRepresentant(r);
        }

        Prospect savedProspect = repo.save(p);

        Pipeline pipeline = new Pipeline();
        pipeline.setProspect(savedProspect);
        pipeline.setEtape(EtapePipeline.PROSPECT);
        pipeline.setDateMiseAJour(LocalDateTime.now());

        if (savedProspect.getTypeAssurance() != null) {
            pipeline.setCommentaires(savedProspect.getTypeAssurance().name());
        }

        pipelineRepository.save(pipeline);

        return ProspectMapper.toDto(savedProspect);
    }

    // READ ALL PROSPECTS
    public List<ProspectDto> liste() {
        return repo.findAll()
                .stream()
                .map(ProspectMapper::toDto)
                .toList();
    }

    // READ BY ID
    public ProspectDto getParId(Long id) {
        return repo.findById(id)
                .map(ProspectMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Prospect non trouvé"));
    }

    public Page<ProspectDto> chercher(String typeProspect, String keyword, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);

        Page<Prospect> prospectsPage;
        if ("particulier".equalsIgnoreCase(typeProspect)) {
            prospectsPage = repo.findByTypeProspectAndNomContainingIgnoreCase(typeProspect, keyword, pageable);
        } else { // professionnel
            prospectsPage = repo.findByTypeProspectAndRaisonSocialeContainingIgnoreCase(typeProspect, keyword, pageable);
        }

        return prospectsPage.map(ProspectMapper::toDto);
    }

    // UPDATE PROSPECT
    public ProspectDto modifier(Long id, ProspectDto dto) {

        Prospect p = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Prospect non trouvé"));

        p.setNom(dto.getNom());
        p.setPrenom(dto.getPrenom());
        p.setTelephone(dto.getTelephone());
        p.setEmail(dto.getEmail());

        p.setCin(dto.getCin());
        p.setRaisonSociale(dto.getRaisonSociale());
        p.setRc(dto.getRc());
        p.setVille(dto.getVille());
        p.setAdresse(dto.getAdresse());

        p.setTypeAssurance(dto.getTypeAssurance());
        p.setTypeProspect(dto.getTypeProspect());

        if ("professionnel".equals(dto.getTypeProspect()) && dto.getRepresentant() != null) {
            if (p.getRepresentant() == null) p.setRepresentant(new Representant());
            Representant r = p.getRepresentant();
            r.setNom(dto.getRepresentant().getNom());
            r.setPrenom(dto.getRepresentant().getPrenom());
            r.setEmail(dto.getRepresentant().getEmail());
            r.setTelephone(dto.getRepresentant().getTelephone());
            r.setCin(dto.getRepresentant().getCin());
            r.setProspect(p);
        } else {
            p.setRepresentant(null);
        }

        return ProspectMapper.toDto(repo.save(p));
    }

    // DELETE PROSPECT
    public void supprimer(Long id) {
        repo.deleteById(id);
    }
}
