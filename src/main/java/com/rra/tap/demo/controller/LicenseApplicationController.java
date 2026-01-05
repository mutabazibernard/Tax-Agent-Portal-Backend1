package com.rra.tap.demo.controller;

import com.rra.tap.demo.model.LicenseApplication;
import com.rra.tap.demo.service.LicenseApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/license-applications")
@CrossOrigin(origins = "*")
public class LicenseApplicationController {

    @Autowired
    private LicenseApplicationService licenseApplicationService;

    @PostMapping
    public ResponseEntity<LicenseApplication> submitApplication(@RequestBody LicenseApplication application) {
        try {
            LicenseApplication saved = licenseApplicationService.submitApplication(application);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/pending")
    public ResponseEntity<List<LicenseApplication>> getPendingApplications() {
        List<LicenseApplication> applications = licenseApplicationService.getPendingApplications();
        return ResponseEntity.ok(applications);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<LicenseApplication>> getApplicationsByStatus(@PathVariable String status) {
        try {
            List<LicenseApplication> applications = licenseApplicationService.getApplicationsByStatus(status);
            return ResponseEntity.ok(applications);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<LicenseApplication> getApplicationById(@PathVariable Long id) {
        try {
            LicenseApplication application = licenseApplicationService.getApplicationById(id);
            return ResponseEntity.ok(application);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<LicenseApplication> approveApplication(
            @PathVariable Long id,
            @RequestParam Long adminId) {
        try {
            LicenseApplication approved = licenseApplicationService.approveApplication(id, adminId);
            return ResponseEntity.ok(approved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<LicenseApplication> rejectApplication(
            @PathVariable Long id,
            @RequestParam Long adminId,
            @RequestBody Map<String, String> body) {
        try {
            String reason = body.get("reason");
            LicenseApplication rejected = licenseApplicationService.rejectApplication(id, adminId, reason);
            return ResponseEntity.ok(rejected);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
