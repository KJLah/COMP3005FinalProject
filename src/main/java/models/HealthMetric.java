package com.fitnessclub.models;

import jakarta.persistence.*;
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
}