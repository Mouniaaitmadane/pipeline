package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

@Entity
@Data
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_client")
    private String typeClient;

    // Particulier fields
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String cin;

    // Professionnel fields
    private String raisonSociale;
    private String rc;
    private String ville;
    private String adresse;

    @OneToOne(cascade = CascadeType.ALL)
    private Representant representant;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Police> polices;
}
