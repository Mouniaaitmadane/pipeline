package com.example.backend.repository;

import com.example.backend.entity.EtapePipeline;
import com.example.backend.entity.Pipeline;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PipelineRepository extends JpaRepository<Pipeline, Long> {

    Optional<Pipeline> findByProspectId(Long prospectId);

    Optional<Pipeline> findByClientId(Long clientId);

    List<Pipeline> findByEtape(EtapePipeline etape);

    long countByEtape(EtapePipeline etape);

}
