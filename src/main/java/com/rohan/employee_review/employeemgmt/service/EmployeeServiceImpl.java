package com.rohan.employee_review.employeemgmt.service;

import com.rohan.employee_review.employeemgmt.dto.EmployeeSearchRequest;
import com.rohan.employee_review.employeemgmt.entity.Employee;
import com.rohan.employee_review.employeemgmt.entity.PerformanceReview;
import com.rohan.employee_review.employeemgmt.exception.ResourceNotFoundException;
import com.rohan.employee_review.employeemgmt.model.EmployeeDetailResponse;
import com.rohan.employee_review.employeemgmt.model.EmployeeSearchResponse;
import com.rohan.employee_review.employeemgmt.repository.EmployeeRepository;
import com.rohan.employee_review.employeemgmt.specification.EmployeeSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for employee management operations.
 * Handles business logic for employee search and detail retrieval.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    /**
     * Searches for employees based on provided filter criteria.
     * Uses JPA Specifications for dynamic query building.
     * 
     * @param request The search criteria including scores, dates, departments, and projects
     * @return List of employees matching the search criteria
     */
    @Override
    public List<EmployeeSearchResponse> searchEmployees(EmployeeSearchRequest request) {
        log.debug("Building search specification for request: {}", request);
        
        Specification<Employee> spec = EmployeeSpecification.buildSpecification(
                request.getMinScore(),
                request.getMaxScore(),
                request.getSpecificReviewDate(),
                request.getReviewStartDate(),
                request.getReviewEndDate(),
                request.getDepartmentNames(),
                request.getProjectNames()
        );

        List<Employee> employees = employeeRepository.findAll(spec);
        log.debug("Found {} employees matching search criteria", employees.size());

        return employees.stream()
                .map(this::mapToSearchResponse)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves detailed information for a specific employee by ID.
     * Includes department, manager, projects, and last 3 performance reviews.
     * 
     * @param id The employee ID
     * @return Detailed employee information
     * @throws ResourceNotFoundException if employee not found
     */
    @Override
    public EmployeeDetailResponse getEmployeeDetails(Long id) {
        log.debug("Fetching employee details for ID: {}", id);
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));

        return mapToDetailResponse(employee);
    }

    private EmployeeSearchResponse mapToSearchResponse(Employee employee) {
        return EmployeeSearchResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .dateOfJoining(employee.getDateOfJoining())
                .salary(employee.getSalary())
                .departmentName(employee.getDepartment() != null ? employee.getDepartment().getName() : null)
                .build();
    }

    private EmployeeDetailResponse mapToDetailResponse(Employee employee) {
        List<PerformanceReview> recentReviews = employee.getPerformanceReviews().stream()
                .sorted(Comparator.comparing(PerformanceReview::getReviewDate).reversed())
                .limit(3)
                .collect(Collectors.toList());

        return EmployeeDetailResponse.builder()
                .id(employee.getId())
                .name(employee.getName())
                .email(employee.getEmail())
                .dateOfJoining(employee.getDateOfJoining())
                .salary(employee.getSalary())
                .department(mapToDepartmentInfo(employee))
                .manager(mapToManagerInfo(employee))
                .projects(employee.getEmployeeProjects().stream()
                        .map(empProj -> EmployeeDetailResponse.ProjectInfo.builder()
                                .id(empProj.getProject().getId())
                                .name(empProj.getProject().getName())
                                .startDate(empProj.getProject().getStartDate())
                                .endDate(empProj.getProject().getEndDate())
                                .assignedDate(empProj.getAssignedDate())
                                .role(empProj.getRole())
                                .build())
                        .collect(Collectors.toList()))
                .recentReviews(recentReviews.stream()
                        .map(review -> EmployeeDetailResponse.PerformanceReviewInfo.builder()
                                .id(review.getId())
                                .reviewDate(review.getReviewDate())
                                .score(review.getScore())
                                .reviewComments(review.getReviewComments())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    private EmployeeDetailResponse.DepartmentInfo mapToDepartmentInfo(Employee employee) {
        if (employee.getDepartment() == null) {
            return null;
        }
        return EmployeeDetailResponse.DepartmentInfo.builder()
                .id(employee.getDepartment().getId())
                .name(employee.getDepartment().getName())
                .budget(employee.getDepartment().getBudget())
                .build();
    }

    private EmployeeDetailResponse.ManagerInfo mapToManagerInfo(Employee employee) {
        if (employee.getManager() == null) {
            return null;
        }
        return EmployeeDetailResponse.ManagerInfo.builder()
                .id(employee.getManager().getId())
                .name(employee.getManager().getName())
                .email(employee.getManager().getEmail())
                .build();
    }
}
