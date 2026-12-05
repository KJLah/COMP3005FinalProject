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
@Check(constraints = "target_value > 0 AND status IN ('Active', 'Achieved', 'Cancelled')")
public class FitnessGoal {

    public static final String ACTIVE = "Active";
    public static final String ACHIEVED = "Achieved";
    public static final String CANCELLED = "Cancelled";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Integer goalId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "goal_type", nullable = false, length = 50)
    private String goalType;

    @Column(name = "target_value", nullable = false)
    private Double targetValue;

    @Column(name = "target_date")
    private String status = ACTIVE;

    protected FitnessGoal() { }

    public FitnessGoal(Member member, String goalType, Double targetValue, LocalDate targetDate){
        this.member = member;
        this.goalType = goalType;
        this.targetValue = targetValue;
        this.targetDate = targetDate;
    }

}
