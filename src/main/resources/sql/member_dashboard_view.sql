-- =============================================================
-- VIEW: Member Dashboard
-- One row per member summarising:
--   * latest health metric (most recent HealthMetric entry)
--   * number of active fitness goals
--   * past group classes attended / upcoming classes
--   * upcoming PT sessions and the next session time
-- Depends on: Member, HealthMetric, FitnessGoal PTSession, ClassRegistration, GroupClass
-- =============================================================
CREATE OR REPLACE VIEW member_dashboard AS
SELECT
    m.member_id,
    m.first_name || ' ' || m.last_name                           AS full_name,
    hm.recorded_at                                               AS last_metric_at,
    hm.weight                                                    AS latest_weight,
    hm.height                                                    AS latest_height,
    hm.heart_rate                                                AS latest_heart_rate,
    hm.body_fat                                                  AS latest_body_fat,
    (SELECT COUNT(*)
     FROM FitnessGoal g
     WHERE g.member_id = m.member_id
       AND g.status = 'Active')                                 AS active_goals,
    (SELECT COUNT(*)
     FROM ClassRegistration cr
              JOIN GroupClass gc ON gc.class_id = cr.class_id
     WHERE cr.member_id = m.member_id
       AND gc.end_time < NOW())                                 AS past_class_count,
    (SELECT COUNT(*)
     FROM ClassRegistration cr
              JOIN GroupClass gc ON gc.class_id = cr.class_id
     WHERE cr.member_id = m.member_id
       AND gc.start_time > NOW())                               AS upcoming_classes,
    (SELECT COUNT(*)
     FROM PTSession s
     WHERE s.member_id = m.member_id
       AND s.start_time > NOW()
       AND COALESCE(s.status, 'Scheduled') <> 'Cancelled')      AS upcoming_sessions,
    (SELECT MIN(s.start_time)
     FROM PTSession s
     WHERE s.member_id = m.member_id
       AND s.start_time > NOW()
       AND COALESCE(s.status, 'Scheduled') <> 'Cancelled')      AS next_session_at
FROM Member m
         LEFT JOIN LATERAL (
    SELECT h.recorded_at, h.weight, h.height, h.heart_rate, h.body_fat
    FROM HealthMetric h
    WHERE h.member_id = m.member_id
    ORDER BY h.recorded_at DESC
        LIMIT 1
) hm ON TRUE;