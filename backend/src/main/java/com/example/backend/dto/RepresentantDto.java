package com.example.backend.dto;

import lombok.Data;

@Data
public class RepresentantDto {

    private Long id;
    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
    private String email;
}
