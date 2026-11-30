/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.gastonurielfernandez.project_cost_estimator.controllers;

import com.gastonurielfernandez.project_cost_estimator.dto.EstimateSummaryResponse;
import com.gastonurielfernandez.project_cost_estimator.entities.Estimate;
import com.gastonurielfernandez.project_cost_estimator.services.EstimateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 * @author Gastón Uriel Fernández
 */
@RestController
@RequestMapping("/api/estimates")
public class EstimateController {

    private final EstimateService estimateService;

    public EstimateController(EstimateService estimateService) {
        this.estimateService = estimateService;
    }

    @PostMapping("/{id}/recalculate")
    public ResponseEntity<EstimateSummaryResponse> recalculate(@PathVariable Long id) {
        Estimate updated = estimateService.recalculateEstimate(id);
        return ResponseEntity.ok(EstimateSummaryResponse.from(updated));
    }
}
