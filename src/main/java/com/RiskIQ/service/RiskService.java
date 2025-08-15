package com.RiskIQ.service;

// CORRECT imports
import com.RiskIQ.model.RiskAssessment;
import com.RiskIQ.repository.RiskAssessmentRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RiskService {

    @Autowired
    private RiskAssessmentRepository repository;

    @Value("${ai.service.url:http://localhost:8001}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public RiskAssessment assessRisk(RiskAssessment assessment) {
        try {
            Map<String, Object> request = new HashMap<>();
            request.put("industry", assessment.getIndustry());
            request.put("revenue", assessment.getRevenue());
            request.put("debt_ratio", assessment.getDebtRatio());
            request.put("current_ratio", assessment.getCurrentRatio());
            request.put("credit_score", assessment.getCreditScore());
            request.put("years_in_business", assessment.getYearsInBusiness());

            ResponseEntity<Map> response = restTemplate.postForEntity(
                    aiServiceUrl + "/predict",
                    request,
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                Map prediction = response.getBody();
                assessment.setRiskScore(new BigDecimal(prediction.get("risk_score").toString()));
                assessment.setRiskLevel(prediction.get("risk_level").toString());
            }

        } catch (Exception e) {
            assessment.setRiskScore(new BigDecimal("5.0"));
            assessment.setRiskLevel("Medium");
        }

        assessment.setCreatedAt(LocalDateTime.now());
        return repository.save(assessment);
    }

    public List<RiskAssessment> getAllAssessments() {
        return repository.findAll();
    }

    public List<RiskAssessment> getRecentAssessments() {
        return repository.findTop10ByOrderByCreatedAtDesc();
    }
}
