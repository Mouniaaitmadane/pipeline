package com.example.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
public class Police {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_contrat")
    private String typeContrat;

    @Column(name = "pdf_path")
    private String pdfPath;

    @ManyToOne
    @JoinColumn(name = "client_id")
    private Client client;

}
