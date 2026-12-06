package models;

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

    @Column(name = "status", nullable = false, length = 20)
    private String status = ACTIVE;

    protected FitnessGoal() { }

    public FitnessGoal(Member member, String goalType, Double targetValue, LocalDate targetDate){
        this.member = member;
        this.goalType = goalType;
        this.targetValue = targetValue;
        this.targetDate = targetDate;
    }

    public Integer getGoalId() { return goalId; }
    public Member getMember() { return member; }
    public String getGoalType() { return goalType; }

    public void setGoalType(String goalType) { this.goalType = goalType; }

    public Double getTargetValue() { return targetValue; }

    public void setTargetValue(Double targetValue) { this.targetValue = targetValue; }

    public LocalDate getTargetDate() { return targetDate; }

    public void setTargetDate(LocalDate targetDate) { this.targetDate = targetDate; }

    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString(){
        return String.format("Goal #%d: %s -> %.1f (by %s) [%s]",
                goalId, goalType, targetValue,
                targetDate == null ? "no date" : targetDate, status);
    }
}
