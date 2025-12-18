package com.rohan.employee_review.employeemgmt.repository;

import com.rohan.employee_review.employeemgmt.entity.PerformanceReview;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PerformanceReviewRepository extends JpaRepository<PerformanceReview, Long> {
}
