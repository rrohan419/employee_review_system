package com.rohan.employee_review.employeemgmt.specification;

import com.rohan.employee_review.employeemgmt.entity.Department;
import com.rohan.employee_review.employeemgmt.entity.Employee;
import com.rohan.employee_review.employeemgmt.entity.PerformanceReview;
import com.rohan.employee_review.employeemgmt.entity.Project;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Utility class for building JPA Specifications for Employee entity filtering.
 * Provides reusable specifications for complex query criteria.
 */
public class EmployeeSpecification {

    /**
     * Creates a specification to filter employees by performance score range.
     * 
     * @param minScore Minimum score (inclusive), null to ignore
     * @param maxScore Maximum score (inclusive), null to ignore
     * @return Specification for filtering by score range
     */
    public static Specification<Employee> hasPerformanceScore(Integer minScore, Integer maxScore) {
        return (root, query, criteriaBuilder) -> {
            if (minScore == null && maxScore == null) {
                return null;
            }

            Join<Employee, PerformanceReview> reviewJoin = root.join("performanceReviews", JoinType.INNER);
            
            List<Predicate> predicates = new ArrayList<>();
            if (minScore != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(reviewJoin.get("score"), minScore));
            }
            if (maxScore != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(reviewJoin.get("score"), maxScore));
            }

            query.distinct(true);
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates a specification to filter employees by performance score on a specific review date.
     * This finds employees who have a review on the exact date with the specified score range.
     * 
     * @param minScore Minimum score (inclusive), null to ignore
     * @param maxScore Maximum score (inclusive), null to ignore
     * @param reviewDate Specific review date to filter by
     * @return Specification for filtering by score on specific date
     */
    public static Specification<Employee> hasScoreOnSpecificDate(Integer minScore, Integer maxScore, LocalDate reviewDate) {
        return (root, query, criteriaBuilder) -> {
            if (reviewDate == null || (minScore == null && maxScore == null)) {
                return null;
            }

            Join<Employee, PerformanceReview> reviewJoin = root.join("performanceReviews", JoinType.INNER);
            
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(reviewJoin.get("reviewDate"), reviewDate));
            
            if (minScore != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(reviewJoin.get("score"), minScore));
            }
            if (maxScore != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(reviewJoin.get("score"), maxScore));
            }

            query.distinct(true);
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates a specification to filter employees by review date range.
     * 
     * @param startDate Start date (inclusive), null to ignore
     * @param endDate End date (inclusive), null to ignore
     * @return Specification for filtering by review date range
     */
    public static Specification<Employee> hasReviewDateBetween(LocalDate startDate, LocalDate endDate) {
        return (root, query, criteriaBuilder) -> {
            if (startDate == null && endDate == null) {
                return null;
            }

            Join<Employee, PerformanceReview> reviewJoin = root.join("performanceReviews", JoinType.INNER);
            
            List<Predicate> predicates = new ArrayList<>();
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(reviewJoin.get("reviewDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(reviewJoin.get("reviewDate"), endDate));
            }

            query.distinct(true);
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * Creates a specification to filter employees by department names.
     * Supports filtering by multiple departments (OR condition).
     * 
     * @param departmentNames List of department names to filter by
     * @return Specification for filtering by department names
     */
    public static Specification<Employee> hasDepartmentNames(List<String> departmentNames) {
        return (root, query, criteriaBuilder) -> {
            if (departmentNames == null || departmentNames.isEmpty()) {
                return null;
            }

            Join<Employee, Department> departmentJoin = root.join("department", JoinType.INNER);
            query.distinct(true);
            return departmentJoin.get("name").in(departmentNames);
        };
    }

    /**
     * Creates a specification to filter employees by project names.
     * Supports filtering by multiple projects (OR condition).
     * 
     * @param projectNames List of project names to filter by
     * @return Specification for filtering by project names
     */
    public static Specification<Employee> hasProjectNames(List<String> projectNames) {
        return (root, query, criteriaBuilder) -> {
            if (projectNames == null || projectNames.isEmpty()) {
                return null;
            }

            Join<Employee, com.rohan.employee_review.employeemgmt.entity.EmployeeProject> employeeProjectJoin = 
                root.join("employeeProjects", JoinType.INNER);
            Join<com.rohan.employee_review.employeemgmt.entity.EmployeeProject, Project> projectJoin = 
                employeeProjectJoin.join("project", JoinType.INNER);
            query.distinct(true);
            return projectJoin.get("name").in(projectNames);
        };
    }

    /**
     * Builds a combined specification from all provided filter criteria.
     * Supports both specific review date and date range filtering.
     * 
     * @param minScore Minimum performance score
     * @param maxScore Maximum performance score
     * @param specificReviewDate Specific review date (takes precedence over date range)
     * @param reviewStartDate Review date range start
     * @param reviewEndDate Review date range end
     * @param departmentNames List of department names
     * @param projectNames List of project names
     * @return Combined specification with all applicable filters
     */
    public static Specification<Employee> buildSpecification(
            Integer minScore,
            Integer maxScore,
            LocalDate specificReviewDate,
            LocalDate reviewStartDate,
            LocalDate reviewEndDate,
            List<String> departmentNames,
            List<String> projectNames) {
        
        // If specific review date is provided, use it with score filter
        Specification<Employee> scoreSpec;
        if (specificReviewDate != null) {
            scoreSpec = hasScoreOnSpecificDate(minScore, maxScore, specificReviewDate);
        } else {
            // Otherwise use separate score and date range filters
            scoreSpec = Specification.where(hasPerformanceScore(minScore, maxScore))
                    .and(hasReviewDateBetween(reviewStartDate, reviewEndDate));
        }
        
        return scoreSpec
                .and(hasDepartmentNames(departmentNames))
                .and(hasProjectNames(projectNames));
    }
}

