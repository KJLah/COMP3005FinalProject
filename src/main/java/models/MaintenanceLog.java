package models;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenancelog")
public class MaintenanceLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "log_id")
    private int logId;

    @ManyToOne(optional = false)
    @JoinColumn(name = "equipment_id", nullable = false)
    private Equipment equipment;

    @Column(name = "issue", nullable = false, columnDefinition = "TEXT")
    private String issue;

    @Column(name = "reported_at", nullable = false)
    private LocalDateTime reportedAt = LocalDateTime.now();

    @Column(name = "status", nullable = false, length = 30)
    private String status = "Open";

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    public MaintenanceLog(){}
    public MaintenanceLog(Equipment equipment, String issue, LocalDateTime reportedAt, String status, LocalDateTime resolvedAt){
        this.equipment = equipment;
        this.issue = issue;
        this.reportedAt = reportedAt;
        this.status = status;
        this.resolvedAt = resolvedAt;
    }
    public int getLogId(){
        return logId;
    }

    public void setEquipment(Equipment equipment) {
        this.equipment = equipment;
    }
    public Equipment getEquipment(){
        return equipment;
    }

    public void setIssue(String issue) {
        this.issue = issue;
    }
    public String getIssue(){
        return issue;
    }
    public LocalDateTime getReportedAt() {
        return reportedAt;
    }
    public LocalDateTime getResolvedAt(){
        return resolvedAt;
    }
    public void setStatus(String status){
        this.status = status;
    }
    public String getStatus(){
        return status;
    }
    public void setResolvedAt(LocalDateTime resolvedAt) {
        this.resolvedAt = resolvedAt;
    }
    public void setReportedAt(LocalDateTime reportedAt) {
        this.reportedAt = reportedAt;
    }
}
