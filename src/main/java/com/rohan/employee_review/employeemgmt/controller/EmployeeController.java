package com.rohan.employee_review.employeemgmt.controller;

import com.rohan.employee_review.employeemgmt.dto.EmployeeSearchRequest;
import com.rohan.employee_review.employeemgmt.model.EmployeeDetailResponse;
import com.rohan.employee_review.employeemgmt.model.EmployeeSearchResponse;
import com.rohan.employee_review.employeemgmt.service.EmployeeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for employee-related operations.
 * Provides endpoints for searching employees and retrieving employee details.
 */
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
@Validated
@Slf4j
public class EmployeeController {

    private final EmployeeService employeeService;

    /**
     * Search for employees based on various filter criteria.
     * Supports filtering by:
     * - Performance score (range or specific score on a date)
     * - Review dates (specific date or date range)
     * - Department names (multiple departments supported)
     * - Project names (multiple projects supported)
     * 
     * @param request The search criteria
     * @return List of employees matching the search criteria
     */
    @PostMapping("/search")
    public ResponseEntity<List<EmployeeSearchResponse>> searchEmployees(
            @Valid @RequestBody EmployeeSearchRequest request) {
        
        log.debug("Searching employees with criteria: {}", request);
        List<EmployeeSearchResponse> results = employeeService.searchEmployees(request);
        log.debug("Found {} employees matching criteria", results.size());
        return ResponseEntity.ok(results);
    }

    /**
     * Retrieve detailed information for a specific employee by ID.
     * Includes:
     * - Basic employee information
     * - Department details
     * - Assigned projects with role and assigned date
     * - Manager information
     * - Last 3 performance reviews (most recent first)
     * 
     * @param id The employee ID (must be positive)
     * @return Detailed employee information
     */
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeDetailResponse> getEmployeeDetails(
            @PathVariable @Min(value = 1, message = "Employee ID must be positive") Long id) {
        
        log.debug("Fetching details for employee ID: {}", id);
        EmployeeDetailResponse response = employeeService.getEmployeeDetails(id);
        return ResponseEntity.ok(response);
    }
}
