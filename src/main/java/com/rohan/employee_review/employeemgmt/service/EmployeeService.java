package com.rohan.employee_review.employeemgmt.service;

import com.rohan.employee_review.employeemgmt.dto.EmployeeSearchRequest;
import com.rohan.employee_review.employeemgmt.model.EmployeeDetailResponse;
import com.rohan.employee_review.employeemgmt.model.EmployeeSearchResponse;

import java.util.List;

public interface EmployeeService {
    
    List<EmployeeSearchResponse> searchEmployees(EmployeeSearchRequest request);
    
    EmployeeDetailResponse getEmployeeDetails(Long id);
}
