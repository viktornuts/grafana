package com.metrics_project.domain.ft.plans;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(schema = "kms", name = "test_plans")
public class FtTestPlanEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "test_plan_code", unique = true) private String testPlanCode;
    @Column(name = "test_plan_name")                private String testPlanName;
    @Column(name = "tested_product")                private String testedProduct;
    @Column(name = "tested_version")                private String testedVersion;
    @Column(name = "priority")                      private String priority; // пока пустой

    @Column(name = "testing_environment_code")      private String testingEnvironmentCode;

    @Column(name = "start_date", nullable = false)  private LocalDateTime startDate;   // entityInfo.createdAt
    @Column(name = "finish_date")                   private LocalDateTime finishDate;  // entityInfo.modifiedAt

    @Column(name = "status")                        private String status;

    // counters как TEXT по твоему ТЗ (хотя логичнее Integer)
    @Column(name = "success")                       private String success;
    @Column(name = "skipped")                        private String skipped;
    @Column(name = "failed")                        private String failed;
    @Column(name = "blocked")                       private String blocked;
    @Column(name = "no_result")                     private String noResult;

    @Column(name = "test_case_count")               private Integer testCaseCount;

    // getters/setters
    public Long getId() { return id; }
    public String getTestPlanCode() { return testPlanCode; }
    public void setTestPlanCode(String v) { this.testPlanCode = v; }
    public String getTestPlanName() { return testPlanName; }
    public void setTestPlanName(String v) { this.testPlanName = v; }
    public String getTestedProduct() { return testedProduct; }
    public void setTestedProduct(String v) { this.testedProduct = v; }
    public String getTestedVersion() { return testedVersion; }
    public void setTestedVersion(String v) { this.testedVersion = v; }
    public String getPriority() { return priority; }
    public void setPriority(String v) { this.priority = v; }
    public String getTestingEnvironmentCode() { return testingEnvironmentCode; }
    public void setTestingEnvironmentCode(String v) { this.testingEnvironmentCode = v; }
    public LocalDateTime getStartDate() { return startDate; }
    public void setStartDate(LocalDateTime v) { this.startDate = v; }
    public LocalDateTime getFinishDate() { return finishDate; }
    public void setFinishDate(LocalDateTime v) { this.finishDate = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { this.status = v; }
    public String getSuccess() { return success; }
    public void setSuccess(String v) { this.success = v; }
    public String getSkipped() { return skipped; }
    public void setSkipped(String v) { this.skipped = v; }
    public String getFailed() { return failed; }
    public void setFailed(String v) { this.failed = v; }
    public String getBlocked() { return blocked; }
    public void setBlocked(String v) { this.blocked = v; }
    public String getNoResult() { return noResult; }
    public void setNoResult(String v) { this.noResult = v; }
    public Integer getTestCaseCount() { return testCaseCount; }
    public void setTestCaseCount(Integer v) { this.testCaseCount = v; }

}
