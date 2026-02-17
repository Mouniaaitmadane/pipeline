package com.example.backend.service;

import com.example.backend.dto.PipelineDto;
import com.example.backend.entity.Client;
import com.example.backend.entity.EtapePipeline;
import com.example.backend.entity.Pipeline;
import com.example.backend.entity.Prospect;
import com.example.backend.mapper.PipelineMapper;
import com.example.backend.repository.ClientRepository;
import com.example.backend.repository.PipelineRepository;
import com.example.backend.repository.ProspectRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PipelineService {

    private static final Logger log = LoggerFactory.getLogger(PipelineService.class);

    private final PipelineRepository pipelineRepository;
    private final ClientRepository clientRepository;
    private final ProspectRepository prospectRepository;

    public PipelineService(
            PipelineRepository pipelineRepository,
            ClientRepository clientRepository,
            ProspectRepository prospectRepository) {
        this.pipelineRepository = pipelineRepository;
        this.clientRepository = clientRepository;
        this.prospectRepository = prospectRepository;
    }

    // CREATE
    public PipelineDto creer(PipelineDto dto) {

        Pipeline pipeline = new Pipeline();
        pipeline.setEtape(dto.getEtape());
        pipeline.setCommentaires(dto.getCommentaires());
        pipeline.setDateMiseAJour(LocalDateTime.now());

        if (dto.getProspectId() != null) {
            Prospect prospect = prospectRepository.findById(dto.getProspectId())
                    .orElseThrow(() -> new RuntimeException("Prospect non trouvé"));
            pipeline.setProspect(prospect);
        }

        if (dto.getClientId() != null) {
            Client client = clientRepository.findById(dto.getClientId())
                    .orElseThrow(() -> new RuntimeException("Client non trouvé"));
            pipeline.setClient(client);
        }

        return PipelineMapper.toDto(pipelineRepository.save(pipeline));
    }

    // READ ALL
    public List<PipelineDto> liste() {
        return pipelineRepository.findAll()
                .stream()
                .map(PipelineMapper::toDto)
                .toList();
    }

    // READ BY ID
    public PipelineDto getParId(Long id) {
        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pipeline non trouvé"));
        return PipelineMapper.toDto(pipeline);
    }

    // READ BY CLIENT
    public PipelineDto getParClient(Long clientId) {
        Pipeline pipeline = pipelineRepository.findByClientId(clientId)
                .orElseThrow(() -> new RuntimeException("Pipeline non trouvé"));
        return PipelineMapper.toDto(pipeline);
    }

    // UPDATE
    public PipelineDto modifier(Long id, PipelineDto dto) {

        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pipeline non trouvé"));

        pipeline.setEtape(dto.getEtape());
        pipeline.setCommentaires(dto.getCommentaires());
        pipeline.setDateMiseAJour(LocalDateTime.now());

        return PipelineMapper.toDto(pipelineRepository.save(pipeline));
    }

    // DELETE
    public void supprimer(Long id) {
        pipelineRepository.deleteById(id);
    }

    // Kanban
    public Map<String, List<PipelineDto>> getKanban() {

        Map<String, List<PipelineDto>> kanban = new HashMap<>();

        for (EtapePipeline etape : EtapePipeline.values()) {

            List<PipelineDto> list =
                    pipelineRepository.findByEtape(etape)
                            .stream()
                            .map(PipelineMapper::toDto)
                            .toList();

            kanban.put(etape.name(), list);
        }

        return kanban;
    }

    @Transactional
    public PipelineDto changerEtape(Long id, String nouvelleEtapeStr, String commentaires) {

        Pipeline pipeline = pipelineRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pipeline non trouvé"));

        // BLOCK modification if already SIGNE
        if (pipeline.getEtape() == EtapePipeline.SIGNE) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Pipeline déjà signé, modification interdite");
        }

        // Update commentaires if provided
        if (commentaires != null) {
            pipeline.setCommentaires(commentaires);
        }

        // Update etape if provided
        if (nouvelleEtapeStr != null && !nouvelleEtapeStr.isEmpty()) {

            EtapePipeline nouvelleEtape;
            try {
                nouvelleEtape = EtapePipeline.valueOf(nouvelleEtapeStr.toUpperCase().trim());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Etape invalide : " + nouvelleEtapeStr);
            }

            EtapePipeline actuelle = pipeline.getEtape();

            // Allowed transitions map
            Map<EtapePipeline, EtapePipeline[]> allowedTransitions = Map.of(
                    EtapePipeline.PROSPECT, new EtapePipeline[]{EtapePipeline.CONTACTE},
                    EtapePipeline.CONTACTE, new EtapePipeline[]{EtapePipeline.PROPOSITION},
                    EtapePipeline.PROPOSITION, new EtapePipeline[]{EtapePipeline.NEGOCIATION},
                    EtapePipeline.NEGOCIATION, new EtapePipeline[]{EtapePipeline.SIGNE},
                    EtapePipeline.SIGNE, new EtapePipeline[]{}
            );

            // Check if transition is allowed
            if (actuelle != null && !Arrays.asList(allowedTransitions.getOrDefault(actuelle, new EtapePipeline[]{}))
                    .contains(nouvelleEtape)) {
                throw new RuntimeException("Impossible de passer de " + actuelle + " à " + nouvelleEtape);
            }

            // Update etape
            pipeline.setEtape(nouvelleEtape);

            // Convert prospect → client if stage SIGNE
            if (nouvelleEtape == EtapePipeline.SIGNE && pipeline.getProspect() != null) {

                Prospect prospect = pipeline.getProspect();

                Client client = new Client();
                client.setNom(prospect.getNom());
                client.setPrenom(prospect.getPrenom());
                client.setEmail(prospect.getEmail());
                client.setTelephone(prospect.getTelephone());
                client.setTypeClient(prospect.getTypeProspect());

                client.setCin(prospect.getCin());
                client.setRaisonSociale(prospect.getRaisonSociale());
                client.setRc(prospect.getRc());
                client.setVille(prospect.getVille());
                client.setAdresse(prospect.getAdresse());

                if (prospect.getRepresentant() != null) {
                    client.setRepresentant(prospect.getRepresentant());
                    prospect.getRepresentant().setClient(client);
                    prospect.getRepresentant().setProspect(null);
                }

                client = clientRepository.save(client);

                pipeline.setClient(client);
                pipeline.setProspect(null);

                prospectRepository.delete(prospect);
            }
        }

        pipeline.setDateMiseAJour(LocalDateTime.now());
        return PipelineMapper.toDto(pipelineRepository.save(pipeline));
    }

    public Long totalOpportunites() {
        return pipelineRepository.count();
    }

    public Long totalSignes() {
        return pipelineRepository.countByEtape(EtapePipeline.SIGNE);
    }
}
