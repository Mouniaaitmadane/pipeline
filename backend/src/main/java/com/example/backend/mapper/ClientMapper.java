package com.example.backend.mapper;

import com.example.backend.dto.ClientDto;
import com.example.backend.dto.RepresentantDto;
import com.example.backend.entity.Client;
import com.example.backend.entity.Representant;

import java.util.stream.Collectors;

public class ClientMapper {

    public static ClientDto toDto(Client entity) {
        if (entity == null) return null;

        ClientDto dto = new ClientDto();
        dto.setId(entity.getId());
        dto.setTypeClient(entity.getTypeClient());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setEmail(entity.getEmail());
        dto.setTelephone(entity.getTelephone());
        dto.setCin(entity.getCin());
        dto.setRaisonSociale(entity.getRaisonSociale());
        dto.setRc(entity.getRc());
        dto.setVille(entity.getVille());
        dto.setAdresse(entity.getAdresse());

        if (entity.getRepresentant() != null) {
            RepresentantDto r = new RepresentantDto();
            r.setId(entity.getRepresentant().getId());
            r.setNom(entity.getRepresentant().getNom());
            r.setPrenom(entity.getRepresentant().getPrenom());
            r.setCin(entity.getRepresentant().getCin());
            r.setTelephone(entity.getRepresentant().getTelephone());
            r.setEmail(entity.getRepresentant().getEmail());
            dto.setRepresentant(r);
        }

        if (entity.getPolices() != null) {
            dto.setPolices(
                    entity.getPolices().stream()
                            .map(PoliceMapper::toDto)
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }

    public static Client toEntity(ClientDto dto) {
        if (dto == null) return null;

        Client entity = new Client();

        entity.setId(dto.getId());
        entity.setTypeClient(dto.getTypeClient());
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setEmail(dto.getEmail());
        entity.setTelephone(dto.getTelephone());

        entity.setCin(dto.getCin());
        entity.setRaisonSociale(dto.getRaisonSociale());
        entity.setRc(dto.getRc());
        entity.setVille(dto.getVille());
        entity.setAdresse(dto.getAdresse());

        if (dto.getRepresentant() != null) {
            Representant r = new Representant();
            r.setNom(dto.getRepresentant().getNom());
            r.setPrenom(dto.getRepresentant().getPrenom());
            r.setCin(dto.getRepresentant().getCin());
            r.setTelephone(dto.getRepresentant().getTelephone());
            r.setEmail(dto.getRepresentant().getEmail());
            r.setClient(entity);
            entity.setRepresentant(r);
        }

        return entity;
    }
}
