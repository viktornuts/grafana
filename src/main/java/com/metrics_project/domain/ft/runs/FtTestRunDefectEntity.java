package com.metrics_project.domain.ft.runs;

import jakarta.persistence.*;

@Entity
@Table(schema = "kms", name = "test_runs_defects")
public class FtTestRunDefectEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_plan_id")
    private String testPlanId;

    @Column(name = "test_run_id")
    private String testRunId;

    @Column(name = "test_case_id")
    private String testCaseId;

    @Column(name = "test_case_name")
    private String testCaseName;

    @Column(name = "section_id")
    private String sectionId;

    @Column(name = "section_name_code")
    private String sectionNameCode;

    @Column(name = "last_statuses")
    private String lastStatuses;

    // getters / setters

    public Long getId() { return id; }

    public String getTestPlanId() { return testPlanId; }
    public void setTestPlanId(String testPlanId) { this.testPlanId = testPlanId; }

    public String getTestRunId() { return testRunId; }
    public void setTestRunId(String testRunId) { this.testRunId = testRunId; }

    public String getTestCaseId() { return testCaseId; }
    public void setTestCaseId(String testCaseId) { this.testCaseId = testCaseId; }

    public String getTestCaseName() { return testCaseName; }
    public void setTestCaseName(String testCaseName) { this.testCaseName = testCaseName; }

    public String getSectionId() { return sectionId; }
    public void setSectionId(String sectionId) { this.sectionId = sectionId; }

    public String getSectionNameCode() { return sectionNameCode; }
    public void setSectionNameCode(String sectionNameCode) { this.sectionNameCode = sectionNameCode; }

    public String getLastStatuses() { return lastStatuses; }
    public void setLastStatuses(String lastStatuses) { this.lastStatuses = lastStatuses; }
}