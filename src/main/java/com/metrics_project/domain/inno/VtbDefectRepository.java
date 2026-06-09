package com.metrics_project.domain.inno;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VtbDefectRepository extends JpaRepository<VtbDefectEntity, Long> {

    Optional<VtbDefectEntity> findByNumber(String number);
}
