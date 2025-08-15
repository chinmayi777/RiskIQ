package com.RiskIQ.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents a single risk assessment record.
 * This is an entity class mapped to the 'risk_assessments' database table.
 */
@Entity
@Table(name = "risk_assessments")
public class RiskAssessment {
    // Default constructor
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "company_name")
        private String companyName;

        private String industry;
        private BigDecimal revenue;

        @Column(name = "debt_ratio")
        private BigDecimal debtRatio;

        @Column(name = "current_ratio")
        private BigDecimal currentRatio;

        @Column(name = "credit_score")
        private Integer creditScore;

        @Column(name = "years_in_business")
        private Integer yearsInBusiness;

        @Column(name = "risk_score")
        private BigDecimal riskScore;

        @Column(name = "risk_level")
        private String riskLevel;

        @Column(name = "created_at")
        private LocalDateTime createdAt;

        // Constructors, getters, and setters
    }