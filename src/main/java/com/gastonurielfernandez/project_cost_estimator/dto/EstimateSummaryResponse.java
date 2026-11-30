/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.gastonurielfernandez.project_cost_estimator.dto;

import com.gastonurielfernandez.project_cost_estimator.entities.Estimate;
import com.gastonurielfernandez.project_cost_estimator.enums.EstimateEstatus;
import java.math.BigDecimal;

/**
 *
 * @author Gastón Uriel Fernández
 */
public record EstimateSummaryResponse(
        Long id,
        EstimateEstatus status,
        BigDecimal totalHours,
        BigDecimal totalCost,
        BigDecimal finalPrice
) {
    public static EstimateSummaryResponse from(Estimate estimate) {
        return new EstimateSummaryResponse(
                estimate.getId(),
                estimate.getStatus(),
                estimate.getTotalHours(),
                estimate.getTotalCost(),
                estimate.getFinal_price()
        );
    }
}
