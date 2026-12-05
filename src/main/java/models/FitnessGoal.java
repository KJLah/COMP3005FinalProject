package com.fitnessclub.models;

import jakarta.persistence.*;
import org.hibernate.annotations.Check;

import java.time.LocalDate;

/**
 * FitnessGoal entity (Person 1)
 * Each goal belongs to exactly one member (N:1, total participation)
 */
@Entity
@Table(name = "FitnessGoal")
@Check(constraints = "target_value > 0 AND status IN ('Active', 'Achieved', 'C'")
