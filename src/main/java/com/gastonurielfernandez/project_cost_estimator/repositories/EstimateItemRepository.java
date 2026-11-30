/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.gastonurielfernandez.project_cost_estimator.repositories;
import com.gastonurielfernandez.project_cost_estimator.entities.EstimateItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author gastonfernandez
 */
public interface EstimateItemRepository extends JpaRepository<EstimateItem, Long> {
    List<EstimateItem> findByEstimateId(Long estimateId);
}
