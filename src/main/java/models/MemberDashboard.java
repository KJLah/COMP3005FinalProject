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