package com.metrics_project.domain.ft.plans;

import com.metrics_project.domain.ft.plans.FtTestPlanEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FtTestPlanRepository extends JpaRepository<FtTestPlanEntity, Long> {
    Optional<FtTestPlanEntity> findByTestPlanCode(String testPlanCode);
}
