package com.example.backend.repository;

import com.example.backend.entity.Police;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PoliceRepository extends JpaRepository<Police, Long> {

    List<Police> findByClientId(Long clientId);
}
