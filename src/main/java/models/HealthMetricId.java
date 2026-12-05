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

}
