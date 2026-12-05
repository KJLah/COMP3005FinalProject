package com.fitnessclub.models;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Composite primary key of the weak entity HealthMetric:
 * (member_id -> owner's key, recorded_at -> partial key)
 */
@Embeddable
public class HealthMetricId implements Seializable {

    @Column(name = "member_id")
    private Integer memberId;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    protected HealthMetricId () { }

    public HealthMetricId(Integer memberId, LocalDateTime recordedAt){
        this.memberId = memberId;
        this.recordedAt = recordedAt;
    }

    public Integer getMemberId() { return memberId; }

    public LocalDateTime getRecordedAt() { return recordedAt; }


    public boolean equals(Object o){
        if (this == o) return true;
        if (!(o instanceof HealthMetricId)) return false;
        HealthMetricId that = (HealthMetricId) o;

        return Objects.equals(membeId, that.memberId) && Objects.equals(recordedAt, that.recordedAt);
    }

    @Override
    public int hashCode() { return Objects.hash(memberId, recordedAt); }
}
