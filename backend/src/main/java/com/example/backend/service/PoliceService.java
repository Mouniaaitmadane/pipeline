package com.example.backend.service;

import com.example.backend.dto.PoliceDto;
import com.example.backend.entity.Client;
import com.example.backend.entity.Police;
import com.example.backend.mapper.PoliceMapper;
import com.example.backend.repository.ClientRepository;
import com.example.backend.repository.PoliceRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
public class PoliceService {

    private final PoliceRepository repo;
    private final ClientRepository clientRepo;
    private final String uploadDir = "uploads/";

    public PoliceService(PoliceRepository repo, ClientRepository clientRepo) {
        this.repo = repo;
        this.clientRepo = clientRepo;
    }

    // Create contrat + upload PDF
    public PoliceDto creerAvecPdf(PoliceDto dto, MultipartFile file) throws IOException {

        Client c = clientRepo.findById(dto.getClientId())
                .orElseThrow(() -> new RuntimeException("Client non trouvé"));

        Police p = PoliceMapper.toEntity(dto, c);

        if (file != null && !file.isEmpty()) {

            if (!Files.exists(Paths.get(uploadDir))) {
                Files.createDirectories(Paths.get(uploadDir));
            }

            if (!file.getContentType().equals("application/pdf")) {
                throw new RuntimeException("Seuls les fichiers PDF sont autorisés");
            }

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = Paths.get(uploadDir, fileName);

            Files.write(filePath, file.getBytes());
            p.setPdfPath(filePath.toString());
        }

        return PoliceMapper.toDto(repo.save(p));
    }

    public List<PoliceDto> liste() {
        return repo.findAll().stream()
                .map(PoliceMapper::toDto)
                .toList();
    }

    public PoliceDto getParId(Long id) {
        return repo.findById(id)
                .map(PoliceMapper::toDto)
                .orElseThrow(() -> new RuntimeException("Police non trouvée"));
    }

    public PoliceDto modifier(Long id, PoliceDto dto) {
        Police p = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Police non trouvée"));

        p.setTypeContrat(dto.getTypeContrat());
        p.setPdfPath(dto.getPdfPath()); // update PDF path if provided

        return PoliceMapper.toDto(repo.save(p));
    }

    public void supprimer(Long id) {
        repo.deleteById(id);
    }


}
