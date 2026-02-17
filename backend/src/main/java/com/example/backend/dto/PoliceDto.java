package com.example.backend.dto;

import lombok.Data;

@Data
public class PoliceDto {
    private Long id;
    private String typeContrat;
    private String pdfPath;
    private Long clientId;
}
