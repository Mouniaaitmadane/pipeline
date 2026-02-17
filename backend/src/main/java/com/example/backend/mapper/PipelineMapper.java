package com.example.backend.mapper;

import com.example.backend.dto.PipelineDto;
import com.example.backend.entity.Client;
import com.example.backend.entity.Pipeline;
import com.example.backend.entity.Prospect;

import java.time.LocalDateTime;

public class PipelineMapper {

    public static Pipeline toEntity(
            PipelineDto dto,
            Client client,
            Prospect prospect) {

        Pipeline pipeline = new Pipeline();

        pipeline.setId(dto.getId());
        pipeline.setEtape(dto.getEtape());
        pipeline.setCommentaires(dto.getCommentaires());
        pipeline.setDateMiseAJour(LocalDateTime.now());

        pipeline.setClient(client);
        pipeline.setProspect(prospect);

        return pipeline;
    }

    public static PipelineDto toDto(Pipeline p) {

        PipelineDto dto = new PipelineDto();

        dto.setId(p.getId());
        dto.setEtape(p.getEtape());
        dto.setCommentaires(p.getCommentaires());
        dto.setDateMiseAJour(p.getDateMiseAJour());

        if (p.getProspect() != null) {
            dto.setProspectId(p.getProspect().getId());
        }

        if (p.getClient() != null) {
            dto.setClientId(p.getClient().getId());
        }

        return dto;
    }
}
