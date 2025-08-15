package com.RiskIQ.repository;

import com.RiskIQ.model.RiskAssessment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * Spring Data JPA repository for the RiskAssessment entity.
 * Handles all database operations.
 */
@Repository
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long> {

    /**
     * Finds the 10 most recently created risk assessments.
     * Required by the RiskService.
     */
    List<RiskAssessment> findTop10ByOrderByCreatedAtDesc();

    /**
     * Finds all assessments with a specific risk level.
     */
    List<RiskAssessment> findByRiskLevel(String riskLevel);

    /**
     * Finds all assessments for a specific industry.
     */
    List<RiskAssessment> findByIndustry(String industry);

}