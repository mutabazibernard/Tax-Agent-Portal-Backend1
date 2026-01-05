package com.rra.tap.demo.controller;

import com.rra.tap.demo.dto.UserDTO;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.service.LicenseApplicationService;
import com.rra.tap.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private LicenseApplicationService licenseApplicationService;

    @GetMapping("/agents")
    public ResponseEntity<List<UserDTO>> getAllAgents() {
        List<UserDTO> agents = userService.getAllAgents();
        return ResponseEntity.ok(agents);
    }

    @GetMapping("/agents/active")
    public ResponseEntity<List<UserDTO>> getActiveAgents() {
        List<UserDTO> agents = userService.getActiveAgents();
        return ResponseEntity.ok(agents);
    }

    @GetMapping("/agents/status/{status}")
    public ResponseEntity<List<UserDTO>> getAgentsByStatus(@PathVariable String status) {
        try {
            List<UserDTO> agents = userService.getAgentsByStatus(status);
            return ResponseEntity.ok(agents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        List<UserDTO> allAgents = userService.getAllAgents();
        List<UserDTO> activeAgents = userService.getActiveAgents();
        Long pendingApplications = licenseApplicationService.getPendingCount();
        
        stats.put("totalAgents", allAgents.size());
        stats.put("activeAgents", activeAgents.size());
        stats.put("pendingApplications", pendingApplications);
        stats.put("complianceIssues", 0); // Placeholder
        
        return ResponseEntity.ok(stats);
    }

    @PutMapping("/agents/{id}/suspend")
    public ResponseEntity<Void> suspendAgent(@PathVariable Long id) {
        try {
            userService.updateLicenseStatus(id, User.LicenseStatus.SUSPENDED);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/agents/{id}/activate")
    public ResponseEntity<Void> activateAgent(@PathVariable Long id) {
        try {
            userService.updateLicenseStatus(id, User.LicenseStatus.ACTIVE);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/agents/{id}/revoke")
    public ResponseEntity<Void> revokeAgent(@PathVariable Long id) {
        try {
            userService.updateLicenseStatus(id, User.LicenseStatus.REVOKED);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
