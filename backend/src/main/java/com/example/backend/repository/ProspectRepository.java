package com.example.backend.repository;

import com.example.backend.entity.Prospect;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProspectRepository extends JpaRepository<Prospect, Long> {
    Page<Prospect> findByTypeProspectAndNomContainingIgnoreCase(String typeProspect, String nom, Pageable pageable);

    Page<Prospect> findByTypeProspectAndRaisonSocialeContainingIgnoreCase(String typeProspect, String raisonSociale, Pageable pageable);

    boolean existsByCin(String cin);
    boolean existsByEmail(String email);
    boolean existsByRaisonSociale(String raisonSociale);

}