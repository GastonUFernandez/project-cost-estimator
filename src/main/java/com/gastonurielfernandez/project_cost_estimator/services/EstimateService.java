/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.gastonurielfernandez.project_cost_estimator.services;

import com.gastonurielfernandez.project_cost_estimator.entities.Estimate;
import com.gastonurielfernandez.project_cost_estimator.entities.EstimateItem;
import com.gastonurielfernandez.project_cost_estimator.repositories.EstimateItemRepository;
import com.gastonurielfernandez.project_cost_estimator.repositories.EstimateRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 *
 * @author Gastón Uriel Fernández
 */
@Service
public class EstimateService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final EstimateRepository estimateRepository;
    private final EstimateItemRepository estimateItemRepository;

    public EstimateService(
            EstimateRepository estimateRepository,
            EstimateItemRepository estimateItemRepository) {
        this.estimateRepository = estimateRepository;
        this.estimateItemRepository = estimateItemRepository;
    }

    @Transactional
    public Estimate recalculateEstimate(Long estimateId) {
        if (estimateId == null) {
            throw new IllegalArgumentException("El id de la estimación no puede ser nulo.");
        }

        Estimate estimate = estimateRepository.findById(estimateId)
                .orElseThrow(() -> new IllegalArgumentException("No existe la estimación con id: " + estimateId));

        BigDecimal marginPercentage = estimate.getMargin_porcentage() != null
                ? estimate.getMargin_porcentage()
                : BigDecimal.ZERO;

        BigDecimal appliedDiscount = estimate.getApplied_discount() != null
                ? estimate.getApplied_discount()
                : BigDecimal.ZERO;

        if (marginPercentage.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El margen no puede ser negativo.");
        }
        if (appliedDiscount.compareTo(BigDecimal.ZERO) < 0
                || appliedDiscount.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("El descuento debe estar entre 0 y 100.");
        }

        List<EstimateItem> items = estimateItemRepository.findByEstimateId(estimateId);

        BigDecimal totalHours = BigDecimal.ZERO;
        BigDecimal totalCost = BigDecimal.ZERO;

        for (EstimateItem item : items) {
            BigDecimal hours = item.getEstimatedHours() != null
                    ? item.getEstimatedHours()
                    : BigDecimal.ZERO;
            BigDecimal hourlyCost = item.getAppliedHourlyCost() != null
                    ? item.getAppliedHourlyCost()
                    : BigDecimal.ZERO;

            if (hours.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Error, las horas no pueden ser negativas.");
            }
            if (hourlyCost.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Error, el costo horario no puede ser negativo.");
            }

            totalHours = totalHours.add(hours);
            totalCost = totalCost.add(hours.multiply(hourlyCost));
        }

        BigDecimal marginFactor = BigDecimal.ONE.add(
                marginPercentage.divide(HUNDRED, 4, RoundingMode.HALF_UP)
        );
        BigDecimal discountFactor = BigDecimal.ONE.subtract(
                appliedDiscount.divide(HUNDRED, 4, RoundingMode.HALF_UP)
        );

        BigDecimal finalPrice = totalCost.multiply(marginFactor).multiply(discountFactor);

        estimate.setTotalHours(totalHours.setScale(2, RoundingMode.HALF_UP));
        estimate.setTotalCost(totalCost.setScale(2, RoundingMode.HALF_UP));
        estimate.setFinal_price(finalPrice.setScale(2, RoundingMode.HALF_UP));

        return estimateRepository.save(estimate);
    }
}