package com.metrics_project.domain.slm;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(schema = "kms", name = "slm_defects")
public class SlmDefectEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "number", unique = true)      private String number;
    @Column(name = "\"space\"")                  private String space;
    @Column(name = "\"name\"")                   private String name;
    @Column(name = "priority")                   private String priority;
    @Column(name = "status")                     private String status;
    @Column(name = "create_date")                private LocalDateTime createDate;
    @Column(name = "close_date")                 private LocalDateTime closeDate;
    @Column(name = "resolution")                 private String resolution;
    @Column(name = "author")                     private String author;
    @Column(name = "environment")                private String environment;
    @Column(name = "is_autotest")                private Boolean isAutotest;
    @Column(name = "\"label\"")                  private String label;
    @Column(name = "estimation_plan")            private Integer estimationPlan;
    @Column(name = "estimation_fact")            private Integer estimationFact;
    @Column(name = "due_date")                   private LocalDateTime dueDate;
    @Column(name = "detection_phase")            private String detectionPhase;
    @Column(name = "defect_type")                private String defectType;
    @Column(name = "omission_reason")            private String omissionReason;
    @Column(name = "omission_activity")          private String omissionActivity; // сейчас NULL
    @Column(name = "declarant")                  private String declarant;
    @Column(name = "client")                     private String client;
    @Column(name = "plan_date")                  private LocalDateTime planDate;
    @Column(name = "deadline")                   private LocalDateTime deadline;
    @Column(name = "system")                     private String system;

    // getters/setters
    // можно и  Lombok'ом при желании
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }
    public String getSpace() { return space; }
    public void setSpace(String space) { this.space = space; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreateDate() { return createDate; }
    public void setCreateDate(LocalDateTime createDate) { this.createDate = createDate; }
    public LocalDateTime getCloseDate() { return closeDate; }
    public void setCloseDate(LocalDateTime closeDate) { this.closeDate = closeDate; }
    public String getResolution() { return resolution; }
    public void setResolution(String resolution) { this.resolution = resolution; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getEnvironment() { return environment; }
    public void setEnvironment(String environment) { this.environment = environment; }
    public Boolean getIsAutotest() { return isAutotest; }
    public void setIsAutotest(Boolean isAutotest) { this.isAutotest = isAutotest; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public Integer getEstimationPlan() { return estimationPlan; }
    public void setEstimationPlan(Integer estimationPlan) { this.estimationPlan = estimationPlan; }
    public Integer getEstimationFact() { return estimationFact; }
    public void setEstimationFact(Integer estimationFact) { this.estimationFact = estimationFact; }
    public LocalDateTime getDueDate() { return dueDate; }
    public void setDueDate(LocalDateTime dueDate) { this.dueDate = dueDate; }
    public String getDetectionPhase() { return detectionPhase; }
    public void setDetectionPhase(String detectionPhase) { this.detectionPhase = detectionPhase; }
    public String getDefectType() { return defectType; }
    public void setDefectType(String defectType) { this.defectType = defectType; }
    public String getOmissionReason() { return omissionReason; }
    public void setOmissionReason(String omissionReason) { this.omissionReason = omissionReason; }
    public String getOmissionActivity() { return omissionActivity; }
    public void setOmissionActivity(String omissionActivity) { this.omissionActivity = omissionActivity; }
    public String getDeclarant() { return declarant; }
    public void setDeclarant(String declarant) { this.declarant = declarant; }
    public String getClient() { return client; }
    public void setClient(String client) { this.client = client; }
    public LocalDateTime getPlanDate() { return planDate; }
    public void setPlanDate(LocalDateTime planDate) { this.planDate = planDate; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public String getSystem() {return system;}

    public void setSystem(String system) {this.system = system;}
}
