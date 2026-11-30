/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.gastonurielfernandez.project_cost_estimator.repositories;
import com.gastonurielfernandez.project_cost_estimator.entities.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 *
 * @author gastonfernandez
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    
}
