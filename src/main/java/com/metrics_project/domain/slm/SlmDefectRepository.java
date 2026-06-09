package com.metrics_project.domain.slm;

import com.metrics_project.domain.slm.SlmDefectEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SlmDefectRepository extends JpaRepository<SlmDefectEntity, Long> {
    Optional<SlmDefectEntity> findByNumber(String number);
}
