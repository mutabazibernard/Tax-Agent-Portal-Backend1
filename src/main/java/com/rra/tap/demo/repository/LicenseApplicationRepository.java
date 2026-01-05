package com.rra.tap.demo.repository;

import com.rra.tap.demo.model.LicenseApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LicenseApplicationRepository extends JpaRepository<LicenseApplication, Long> {
    List<LicenseApplication> findByStatus(LicenseApplication.ApplicationStatus status);
    List<LicenseApplication> findByStatusOrderBySubmittedAtDesc(LicenseApplication.ApplicationStatus status);
    Long countByStatus(LicenseApplication.ApplicationStatus status);
}
