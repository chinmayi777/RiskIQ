package com.RiskIQ.controller;

import com.RiskIQ.model.RiskAssessment;
import com.RiskIQ.service.RiskService;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;

@RestController
@RequestMapping("/api/risk")
@CrossOrigin(origins = "*")
public class RiskController {
    @Autowired
    private RiskService riskService;

    @PostMapping("/assess")
    public ResponseEntity<RiskAssessment> assessRisk(@RequestBody RiskAssessment assessment) {
        try {
            RiskAssessment result = riskService.assessRisk(assessment);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    @GetMapping("/")
    public String home() {
        return "RiskIQ API is running!";
    }


    @GetMapping("/assessments")
    public ResponseEntity<List<RiskAssessment>> getAllAssessments() {
        return ResponseEntity.ok(riskService.getAllAssessments());
    }

    @GetMapping("/recent")
    public ResponseEntity<List<RiskAssessment>> getRecentAssessments() {
        return ResponseEntity.ok(riskService.getRecentAssessments());
    }
}
