package com.metrics_project.domain.ft.runs;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FtTestRunDefectRepository extends JpaRepository<FtTestRunDefectEntity, Long> {

    Optional<FtTestRunDefectEntity> findByTestRunIdAndTestCaseId(String testRunId, String testCaseId);
}
