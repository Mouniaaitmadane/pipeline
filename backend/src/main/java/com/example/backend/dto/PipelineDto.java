package com.example.backend.dto;

import com.example.backend.entity.EtapePipeline;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PipelineDto {

    private Long id;
    private EtapePipeline etape;
    private String commentaires;
    private LocalDateTime dateMiseAJour;
    private Long prospectId;
    private Long clientId;

}
