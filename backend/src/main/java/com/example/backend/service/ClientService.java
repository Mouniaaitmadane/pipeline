package com.example.backend.service;

import com.example.backend.dto.ClientDto;
import com.example.backend.dto.RepresentantDto;
import com.example.backend.entity.*;
import com.example.backend.mapper.ClientMapper;
import com.example.backend.repository.ClientRepository;
import com.example.backend.repository.PipelineRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClientService {

    private final ClientRepository repo;
    private final PipelineRepository pipelineRepo;

    public ClientService(ClientRepository repo, PipelineRepository pipelineRepo) {
        this.repo = repo;
        this.pipelineRepo = pipelineRepo;
    }

    // CREATE CLIENT
    public ClientDto creer(ClientDto dto) {

        if (dto.getCin() != null && repo.existsByCin(dto.getCin())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client avec ce CIN existe déjà");
        }

        if (dto.getEmail() != null && repo.existsByEmail(dto.getEmail())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client avec cet email existe déjà");
        }

        if (dto.getRaisonSociale() != null &&
                repo.existsByRaisonSociale(dto.getRaisonSociale())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Entreprise existe déjà");
        }

        // 1️⃣ Save client
        Client client = ClientMapper.toEntity(dto);
        Client savedClient = repo.save(client);

        // 2️⃣ Create pipeline
        Pipeline pipeline = new Pipeline();
        pipeline.setClient(savedClient);
        pipeline.setEtape(EtapePipeline.SIGNE);
        pipeline.setCommentaires("Contrat signé");

        pipelineRepo.save(pipeline);

        return ClientMapper.toDto(savedClient);
    }


    // LIST ALL CLIENTS
    public List<ClientDto> liste() {
        return repo.findAll().stream()
                .map(ClientMapper::toDto)
                .toList();
    }

    // GET CLIENT BY ID
    public ClientDto getParId(Long id) {
        return repo.findById(id)
                .map(ClientMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));
    }

    // SEARCH WITH PAGINATION
    public Page<ClientDto> chercher(String typeClient, String keyword, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);

        Page<Client> clientsPage;
        if ("particulier".equalsIgnoreCase(typeClient)) {
            clientsPage = repo.findByTypeClientAndNomContainingIgnoreCase(typeClient, keyword, pageable);
        } else {
            clientsPage = repo.findByTypeClientAndRaisonSocialeContainingIgnoreCase(typeClient, keyword, pageable);
        }

        return clientsPage.map(ClientMapper::toDto);
    }

    // UPDATE CLIENT
    public ClientDto modifier(Long id, ClientDto dto) {

        Client client = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        client.setNom(dto.getNom());
        client.setPrenom(dto.getPrenom());
        client.setEmail(dto.getEmail());
        client.setTelephone(dto.getTelephone());
        client.setCin(dto.getCin());
        client.setRaisonSociale(dto.getRaisonSociale());
        client.setRc(dto.getRc());
        client.setVille(dto.getVille());
        client.setAdresse(dto.getAdresse());

        if (dto.getPolices() != null) {
            client.setPolices(dto.getPolices().stream()
                    .map(p -> {
                        Police police = new Police();
                        police.setId(p.getId());
                        police.setTypeContrat(p.getTypeContrat());
                        police.setPdfPath(p.getPdfPath());
                        police.setClient(client);
                        return police;
                    }).toList());
        }

        if (dto.getRepresentant() != null) {
            RepresentantDto rDto = dto.getRepresentant();
            Representant r = client.getRepresentant();

            if (r == null) {
                r = new Representant();
                r.setClient(client);
            }

            r.setNom(rDto.getNom());
            r.setPrenom(rDto.getPrenom());
            r.setCin(rDto.getCin());
            r.setTelephone(rDto.getTelephone());
            r.setEmail(rDto.getEmail());

            client.setRepresentant(r);
        }

        return ClientMapper.toDto(repo.save(client));
    }

    // DELETE CLIENT
    public void supprimer(Long id) {
        repo.deleteById(id);
    }
}
