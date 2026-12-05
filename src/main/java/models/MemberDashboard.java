package com.fitnessclub.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import java.time.LocalDateTime;

/**
 * Read-only mapping of the SQL VIEW "member_dashboard"
 *
 * @Subselect (instead of @Table) stops Hibernate from trying to concrete a table
 * with this name, because the view is created by our SQL script
 */
@Entity
@Immutable
@Subselect("SELECT * FROM member_dashboard")
@Synchronize({"Member", "HealthMetric", "FitnessGoal"})

public class MemberDashboard{

    @Id
    @Column(name = "member_id")         private Integer memberId;
    @Column(name = "full_name")         private String fullName;
    @Column(name = "last_metric_at")    private LocalDateTime lastMetricAct;
    @Column(name = "latest_weight")     private Double latestWeight;
    @Column(name = "latest_height")     private Double latestHeight;
    @Column(name = "latest_heart_rate") private Integer latestHeartRate;
    @Column(name = "latest_body_fat")   private Double latestBodyFat;
    @Column(name = "active_goals")      private Long activeGoals;
    @Column(name = "past_class_count")  private Long pastClassCount;
    @Column(name = "upcoming_classes")  private Long upcomingClasses;
    @Column(name = "upciming_sessions") private Long getUpcomingSessions;
    @Column(name = "next_session_at")   private LocalDateTime nextSessionAt;

    protected MemberDashboard(){ }


}