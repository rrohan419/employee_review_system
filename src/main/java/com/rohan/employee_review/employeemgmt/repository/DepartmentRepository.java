package com.rohan.employee_review.employeemgmt.repository;

import com.rohan.employee_review.employeemgmt.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Long> {
}
