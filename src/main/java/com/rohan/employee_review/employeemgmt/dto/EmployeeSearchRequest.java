package com.rohan.employee_review.employeemgmt.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Request DTO for searching employees with various filter criteria.
 * Supports filtering by performance scores, review dates, departments, and projects.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeSearchRequest {
    
    /**
     * Minimum performance score (1-5) for filtering.
     */
    @Min(value = 1, message = "Minimum score must be at least 1")
    @Max(value = 5, message = "Minimum score must be at most 5")
    private Integer minScore;

    /**
     * Maximum performance score (1-5) for filtering.
     */
    @Min(value = 1, message = "Maximum score must be at least 1")
    @Max(value = 5, message = "Maximum score must be at most 5")
    private Integer maxScore;

    /**
     * Specific review date to filter employees by exact performance review date.
     * If provided, filters employees who have reviews on this exact date.
     */
    private LocalDate specificReviewDate;

    /**
     * Start date for review date range filtering.
     * Used when filtering by date range instead of specific date.
     */
    private LocalDate reviewStartDate;

    /**
     * End date for review date range filtering.
     * Used when filtering by date range instead of specific date.
     */
    private LocalDate reviewEndDate;

    /**
     * List of department names for filtering (supports multiple departments).
     * Employees belonging to any of these departments will be included.
     */
    private List<String> departmentNames;

    /**
     * List of project names for filtering (supports multiple projects).
     * Employees assigned to any of these projects will be included.
     */
    private List<String> projectNames;
}
