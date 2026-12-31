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
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EstimateServiceTest {

    @Mock
    private EstimateRepository estimateRepository;

    @Mock
    private EstimateItemRepository estimateItemRepository;

    @InjectMocks
    private EstimateService estimateService;

    @Test
    void recalculateEstimate_calculatesTotalsWithMarginAndDiscount() {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setMargin_porcentage(new BigDecimal("20"));
        estimate.setApplied_discount(new BigDecimal("10"));

        EstimateItem item = new EstimateItem();
        item.setEstimatedHours(new BigDecimal("10"));
        item.setAppliedHourlyCost(new BigDecimal("50"));

        when(estimateRepository.findById(1L)).thenReturn(Optional.of(estimate));
        when(estimateItemRepository.findByEstimateId(1L)).thenReturn(List.of(item));
        when(estimateRepository.save(any(Estimate.class))).thenAnswer(inv -> inv.getArgument(0));

        Estimate result = estimateService.recalculateEstimate(1L);

        assertEquals(new BigDecimal("10.00"), result.getTotalHours());
        assertEquals(new BigDecimal("500.00"), result.getTotalCost());
        // 500 * 1.20 * 0.90 = 540.00
        assertEquals(new BigDecimal("540.00"), result.getFinal_price());
        verify(estimateRepository).save(estimate);
    }

    @Test
    void recalculateEstimate_withEmptyItems_setsTotalsToZero() {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setMargin_porcentage(new BigDecimal("15"));
        estimate.setApplied_discount(BigDecimal.ZERO);

        when(estimateRepository.findById(1L)).thenReturn(Optional.of(estimate));
        when(estimateItemRepository.findByEstimateId(1L)).thenReturn(List.of());
        when(estimateRepository.save(any(Estimate.class))).thenAnswer(inv -> inv.getArgument(0));

        Estimate result = estimateService.recalculateEstimate(1L);

        assertEquals(new BigDecimal("0.00"), result.getTotalHours());
        assertEquals(new BigDecimal("0.00"), result.getTotalCost());
        assertEquals(new BigDecimal("0.00"), result.getFinal_price());
        verify(estimateRepository).save(estimate);
    }

    @Test
    void recalculateEstimate_throwsWhenIdIsNull() {
        assertThrows(IllegalArgumentException.class, () -> estimateService.recalculateEstimate(null));
        verifyNoInteractions(estimateRepository, estimateItemRepository);
    }

    @Test
    void recalculateEstimate_throwsWhenEstimateNotFound() {
        when(estimateRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> estimateService.recalculateEstimate(99L));
        verify(estimateItemRepository, never()).findByEstimateId(any());
        verify(estimateRepository, never()).save(any());
    }

    @Test
    void recalculateEstimate_throwsWhenDiscountExceeds100() {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setMargin_porcentage(new BigDecimal("10"));
        estimate.setApplied_discount(new BigDecimal("120"));

        when(estimateRepository.findById(1L)).thenReturn(Optional.of(estimate));

        assertThrows(IllegalArgumentException.class, () -> estimateService.recalculateEstimate(1L));
        verify(estimateItemRepository, never()).findByEstimateId(any());
        verify(estimateRepository, never()).save(any());
    }

    @Test
    void recalculateEstimate_throwsWhenMarginIsNegative() {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setMargin_porcentage(new BigDecimal("-5"));
        estimate.setApplied_discount(BigDecimal.ZERO);

        when(estimateRepository.findById(1L)).thenReturn(Optional.of(estimate));

        assertThrows(IllegalArgumentException.class, () -> estimateService.recalculateEstimate(1L));
        verify(estimateItemRepository, never()).findByEstimateId(any());
        verify(estimateRepository, never()).save(any());
    }

    @Test
    void recalculateEstimate_throwsWhenItemHoursAreNegative() {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setMargin_porcentage(new BigDecimal("10"));
        estimate.setApplied_discount(BigDecimal.ZERO);

        EstimateItem item = new EstimateItem();
        item.setEstimatedHours(new BigDecimal("-2"));
        item.setAppliedHourlyCost(new BigDecimal("50"));

        when(estimateRepository.findById(1L)).thenReturn(Optional.of(estimate));
        when(estimateItemRepository.findByEstimateId(1L)).thenReturn(List.of(item));

        assertThrows(IllegalArgumentException.class, () -> estimateService.recalculateEstimate(1L));
        verify(estimateRepository, never()).save(any());
    }
    
    @Test
    void recalculateEstimate_withNullMarginAndDiscount_defaultsFinalPriceToTotalCost() {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setMargin_porcentage(null);
        estimate.setApplied_discount(null);

        EstimateItem item = new EstimateItem();
        item.setEstimatedHours(new BigDecimal("10"));
        item.setAppliedHourlyCost(new BigDecimal("50"));

        when(estimateRepository.findById(1L)).thenReturn(Optional.of(estimate));
        when(estimateItemRepository.findByEstimateId(1L)).thenReturn(List.of(item));
        when(estimateRepository.save(any(Estimate.class))).thenAnswer(inv -> inv.getArgument(0));

        Estimate result = estimateService.recalculateEstimate(1L);

        assertEquals(new BigDecimal("10.00"), result.getTotalHours());
        assertEquals(new BigDecimal("500.00"), result.getTotalCost());
        assertEquals(new BigDecimal("500.00"), result.getFinal_price());
        verify(estimateRepository).save(estimate);
    }
}
