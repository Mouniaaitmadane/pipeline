package com.example.backend.dto;

import lombok.Data;

import java.util.List;

@Data
public class ClientDto {

    private Long id;
    private String typeClient;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    private String cin;
    private String raisonSociale;
    private String rc;
    private String ville;
    private String adresse;

    private List<PoliceDto> polices;
    private RepresentantDto representant;
}
