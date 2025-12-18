package com.rohan.employee_review.employeemgmt.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDetailResponse {
    
    private Long id;
    private String name;
    private String email;
    private LocalDate dateOfJoining;
    private BigDecimal salary;
    private DepartmentInfo department;
    private ManagerInfo manager;
    private List<ProjectInfo> projects;
    private List<PerformanceReviewInfo> recentReviews;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DepartmentInfo {
        private Long id;
        private String name;
        private BigDecimal budget;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ManagerInfo {
        private Long id;
        private String name;
        private String email;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ProjectInfo {
        private Long id;
        private String name;
        private LocalDate startDate;
        private LocalDate endDate;
        private LocalDate assignedDate;
        private String role;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PerformanceReviewInfo {
        private Long id;
        private LocalDate reviewDate;
        private Integer score;
        private String reviewComments;
    }
}
