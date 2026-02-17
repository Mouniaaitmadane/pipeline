package com.example.backend.dto;

import com.example.backend.entity.TypeAssurance;
import lombok.Data;

@Data
public class ProspectDto {

    private Long id;

    private String typeProspect;

    private String nom;
    private String prenom;
    private String email;
    private String telephone;

    private String cin;
    private String raisonSociale;
    private String rc;
    private String ville;
    private String adresse;

    private TypeAssurance typeAssurance;

    private RepresentantDto representant;
}
