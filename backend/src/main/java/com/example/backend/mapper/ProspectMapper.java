package com.example.backend.mapper;

import com.example.backend.dto.ProspectDto;
import com.example.backend.dto.RepresentantDto;
import com.example.backend.entity.Prospect;
import com.example.backend.entity.Representant;

public class ProspectMapper {

    public static ProspectDto toDto(Prospect entity) {
        if (entity == null) return null;

        ProspectDto dto = new ProspectDto();

        dto.setId(entity.getId());
        dto.setNom(entity.getNom());
        dto.setPrenom(entity.getPrenom());
        dto.setEmail(entity.getEmail());
        dto.setTelephone(entity.getTelephone());

        dto.setCin(entity.getCin());
        dto.setRaisonSociale(entity.getRaisonSociale());
        dto.setRc(entity.getRc());
        dto.setVille(entity.getVille());
        dto.setAdresse(entity.getAdresse());

        dto.setTypeAssurance(entity.getTypeAssurance());

        dto.setTypeProspect(entity.getTypeProspect());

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

        return dto;
    }

    public static Prospect toEntity(ProspectDto dto) {
        if (dto == null) return null;

        Prospect entity = new Prospect();

        entity.setId(dto.getId());
        entity.setNom(dto.getNom());
        entity.setPrenom(dto.getPrenom());
        entity.setEmail(dto.getEmail());
        entity.setTelephone(dto.getTelephone());

        entity.setCin(dto.getCin());
        entity.setRaisonSociale(dto.getRaisonSociale());
        entity.setRc(dto.getRc());
        entity.setVille(dto.getVille());
        entity.setAdresse(dto.getAdresse());

        entity.setTypeAssurance(dto.getTypeAssurance());

        entity.setTypeProspect(dto.getTypeProspect());

        if (dto.getRepresentant() != null) {
            Representant r = new Representant();
            r.setNom(dto.getRepresentant().getNom());
            r.setPrenom(dto.getRepresentant().getPrenom());
            r.setCin(dto.getRepresentant().getCin());
            r.setTelephone(dto.getRepresentant().getTelephone());
            r.setEmail(dto.getRepresentant().getEmail());
            r.setProspect(entity);
            entity.setRepresentant(r);
        }

        return entity;
    }
}
