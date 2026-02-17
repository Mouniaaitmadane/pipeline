package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Representant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
    private String email;

    @OneToOne
    @JoinColumn(name = "prospect_id")
    private Prospect prospect;

    @OneToOne
    @JoinColumn(name = "client_id")
    private Client client;
}
