package com.example.backend.mapper;

import com.example.backend.dto.PoliceDto;
import com.example.backend.entity.Client;
import com.example.backend.entity.Police;

public class PoliceMapper {

    public static PoliceDto toDto(Police p) {
        PoliceDto dto = new PoliceDto();
        dto.setId(p.getId());
        dto.setTypeContrat(p.getTypeContrat());
        dto.setPdfPath(p.getPdfPath());

        if (p.getClient() != null) {
            dto.setClientId(p.getClient().getId());
        }

        return dto;
    }


    public static Police toEntity(PoliceDto dto, Client c) {
        Police p = new Police();
        p.setTypeContrat(dto.getTypeContrat());
        p.setClient(c);
        p.setPdfPath(dto.getPdfPath());
        return p;
    }
}
