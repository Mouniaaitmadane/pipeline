package com.example.backend.repository;

import com.example.backend.entity.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {
    Page<Client> findByTypeClientAndNomContainingIgnoreCase(String typeClient, String nom, Pageable pageable);

    Page<Client> findByTypeClientAndRaisonSocialeContainingIgnoreCase(String typeClient, String raisonSociale, Pageable pageable);

    boolean existsByCin(String cin);
    boolean existsByEmail(String email);
    boolean existsByRaisonSociale(String raisonSociale);

}