package com.rra.tap.demo.service;

import com.rra.tap.demo.model.LicenseApplication;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.LicenseApplicationRepository;
import com.rra.tap.demo.repository.UserRepository;
import com.rra.tap.demo.util.PasswordGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LicenseApplicationService {

    @Autowired
    private LicenseApplicationRepository applicationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public LicenseApplication submitApplication(LicenseApplication application) {
        application.setStatus(LicenseApplication.ApplicationStatus.PENDING);
        application.setSubmittedAt(LocalDateTime.now());
        return applicationRepository.save(application);
    }

    public List<LicenseApplication> getPendingApplications() {
        return applicationRepository.findByStatusOrderBySubmittedAtDesc(
                LicenseApplication.ApplicationStatus.PENDING);
    }

    public List<LicenseApplication> getApplicationsByStatus(String status) {
        LicenseApplication.ApplicationStatus appStatus = 
                LicenseApplication.ApplicationStatus.valueOf(status.toUpperCase());
        return applicationRepository.findByStatusOrderBySubmittedAtDesc(appStatus);
    }

    public LicenseApplication getApplicationById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Application not found"));
    }

    @Transactional
    public LicenseApplication approveApplication(Long applicationId, Long adminId) {
        LicenseApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (admin.getRole() != User.UserRole.ADMIN) {
            throw new RuntimeException("Only admins can approve applications");
        }

        // Generate license ID
        String licenseId = generateLicenseId();

        // Generate secure temporary password
        String temporaryPassword = PasswordGenerator.generateSecurePassword(12);
        String hashedPassword = passwordEncoder.encode(temporaryPassword);

        // Create new agent user
        User agent = new User();
        agent.setEmail(application.getEmail());
        agent.setFullName(application.getFullName());
        agent.setNationalId(application.getNationalId());
        agent.setPhone(application.getPhone());
        agent.setRole(User.UserRole.AGENT);
        agent.setLicenseId(licenseId);
        agent.setLicenseExpiry(LocalDate.now().plusYears(1));
        agent.setLicenseStatus(User.LicenseStatus.ACTIVE);
        agent.setActive(true);
        agent.setPassword(hashedPassword);
        
        userRepository.save(agent);

        // Update application
        application.setStatus(LicenseApplication.ApplicationStatus.APPROVED);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(admin);
        application.setGeneratedLicenseId(licenseId);

        LicenseApplication savedApplication = applicationRepository.save(application);

        // Send welcome email with credentials
        try {
            emailService.sendWelcomeEmail(
                application.getEmail(),
                application.getFullName(),
                application.getEmail(), // username is email
                temporaryPassword,
                licenseId
            );
            System.out.println("Welcome email sent to: " + application.getEmail());
        } catch (Exception e) {
            System.err.println("Failed to send welcome email: " + e.getMessage());
            // Don't fail the approval if email fails
        }

        return savedApplication;
    }

    @Transactional
    public LicenseApplication rejectApplication(Long applicationId, Long adminId, String reason) {
        LicenseApplication application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("Application not found"));

        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));

        if (admin.getRole() != User.UserRole.ADMIN) {
            throw new RuntimeException("Only admins can reject applications");
        }

        application.setStatus(LicenseApplication.ApplicationStatus.REJECTED);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(admin);
        application.setReviewNotes(reason);

        LicenseApplication savedApplication = applicationRepository.save(application);

        // Send rejection email
        try {
            emailService.sendApplicationStatusEmail(
                application.getEmail(),
                application.getFullName(),
                "REJECTED",
                reason != null ? reason : "Your application did not meet the required criteria. Please contact RRA for more information."
            );
        } catch (Exception e) {
            System.err.println("Failed to send rejection email: " + e.getMessage());
        }

        return savedApplication;
    }

    public Long getPendingCount() {
        return applicationRepository.countByStatus(LicenseApplication.ApplicationStatus.PENDING);
    }

    private String generateLicenseId() {
        // Generate license ID in format: RRA-TAL-YYYY-XXXX
        int year = LocalDate.now().getYear();
        long count = userRepository.findByRole(User.UserRole.AGENT).size() + 1;
        return String.format("RRA-TAL-%d-%04d", year, count);
    }
}
