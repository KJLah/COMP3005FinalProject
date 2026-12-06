package models;

import jakarta.persistence.*;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.Check;
import java.time.LocalDateTime;

/**
 * HealthMetric - WEAK ENTITY owned by Member (Person 1)
 *
 * It cannot exist without its member, and is identified by
 * (owner key member_id + partial key recorded_at)
 *
 * Entries are only ever INSERTED, never updated, so the full history is kept
 */
@Entity
@Table(name = "HealthMetric")
@Check(constraints = "(weight IS NULL OR weight > 0) AND (height is NULL OR height > 0) "
        + "AND (heart_rate is NULL OR heart_rate BETWEEN 20 AND 250) "
        + "AND (body_fat IS NULL OR body_fat BETWEEN 1 AND 70)")
public class HealthMetric{

    @EmbeddedId
    private HealthMetricId id;

    // Identifying relationship: the FK is also part of the primary key
    @MapsId("memberId")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    // ON DELETE CASCADE on the foreign key: deleting a member also deletes their health metrics (weak entity)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Member member;

    @Column(name = "weight")     private Double weight;     // kg
    @Column(name = "height")     private Double height;     // cm
    @Column(name = "heart_rate") private Integer heartRate; // bpm
    @Column(name = "body_fat")   private Double bodyFat;    // %

    protected HealthMetric() { }

    public HealthMetric(Member member, LocalDateTime recordedAt,
                        Double weight, Double height, Integer heartRate, Double bodyFat){

        this.id = new HealthMetricId(member.getMemberId(), recordedAt);
        this.member = member;
        this.weight = weight;
        this.height = height;
        this.heartRate = heartRate;
        this.bodyFat = bodyFat;
    }

    public HealthMetricId getId() { return id; }
    public LocalDateTime getRecordedAt() { return id.getRecordedAt(); }
    public Member getMember() { return member; }
    public Double getWeight() { return weight; }
    public Double getHeight() { return height; }

    public Integer getHeartRate() { return heartRate; }
    public Double getBodyFat() { return bodyFat; }

    private static String fmt(Object v, String unit) { return v == null ? "-" : v + unit; }

    @Override
    public String toString(){
        return String.format("%s | Weight: %s | Height: %s | HR: %s | Body fat: %s",
                getRecordedAt().toString().replace('T', ' '),
                fmt(weight, " kg"), fmt(height, " cm"), fmt(heartRate, " bpm"), fmt(bodyFat, "%"));
    }

}