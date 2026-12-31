/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.gastonurielfernandez.project_cost_estimator.controllers;

import com.gastonurielfernandez.project_cost_estimator.entities.Estimate;
import com.gastonurielfernandez.project_cost_estimator.enums.EstimateEstatus;
import com.gastonurielfernandez.project_cost_estimator.services.EstimateService;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EstimateController.class)
class EstimateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EstimateService estimateService;

    @Test
    void recalculate_returns200AndSummaryResponse() throws Exception {
        Estimate estimate = new Estimate();
        estimate.setId(1L);
        estimate.setStatus(EstimateEstatus.DRAFT);
        estimate.setTotalHours(new BigDecimal("10.00"));
        estimate.setTotalCost(new BigDecimal("500.00"));
        estimate.setFinal_price(new BigDecimal("540.00"));

        when(estimateService.recalculateEstimate(1L)).thenReturn(estimate);

        mockMvc.perform(post("/api/estimates/1/recalculate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.totalHours").value(10.00))
                .andExpect(jsonPath("$.totalCost").value(500.00))
                .andExpect(jsonPath("$.finalPrice").value(540.00));
    }

    @Test
    void recalculate_returns404WhenEstimateDoesNotExist() throws Exception {
        when(estimateService.recalculateEstimate(99L))
                .thenThrow(new IllegalArgumentException("No existe la estimación con id 99"));

        mockMvc.perform(post("/api/estimates/99/recalculate"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("No existe la estimación con id 99"));
    }

    @Test
    void recalculate_returns400WhenServiceRejectsInput() throws Exception {
        when(estimateService.recalculateEstimate(1L))
                .thenThrow(new IllegalArgumentException("El descuento no puede superar el 100%"));

        mockMvc.perform(post("/api/estimates/1/recalculate"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("El descuento no puede superar el 100%"));
    }
}
