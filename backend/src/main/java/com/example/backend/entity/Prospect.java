package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Prospect {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_prospect")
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

    @Enumerated(EnumType.STRING)
    @Column(name = "type_assurance")
    private TypeAssurance typeAssurance;

    @Column(name = "date_creation")
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToOne(mappedBy = "prospect", cascade = CascadeType.ALL)
    private Representant representant;

}
