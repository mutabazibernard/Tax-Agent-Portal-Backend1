package com.rra.tap.demo.controller;

import com.rra.tap.demo.dto.ActivityLogDTO;
import com.rra.tap.demo.dto.AgentClientDTO;
import com.rra.tap.demo.dto.GrantAccessRequest;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.UserRepository;
import com.rra.tap.demo.service.ActivityLogService;
import com.rra.tap.demo.service.AgentClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/taxpayer")
@CrossOrigin(origins = "*")
public class TaxpayerController {

    @Autowired
    private AgentClientService agentClientService;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{taxpayerId}/agents")
    public ResponseEntity<List<AgentClientDTO>> getTaxpayerAgents(@PathVariable Long taxpayerId) {
        try {
            List<AgentClientDTO> agents = agentClientService.getTaxpayerAgents(taxpayerId);
            return ResponseEntity.ok(agents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{taxpayerId}/grant-access")
    public ResponseEntity<AgentClientDTO> grantAccess(
            @PathVariable Long taxpayerId,
            @RequestBody GrantAccessRequest request) {
        try {
            AgentClientDTO agentClient = agentClientService.grantAccess(taxpayerId, request);
            return ResponseEntity.ok(agentClient);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/{taxpayerId}/revoke-access/{agentClientId}")
    public ResponseEntity<Void> revokeAccess(
            @PathVariable Long taxpayerId,
            @PathVariable Long agentClientId) {
        try {
            agentClientService.revokeAccess(taxpayerId, agentClientId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{taxpayerId}/activities")
    public ResponseEntity<List<ActivityLogDTO>> getTaxpayerActivities(
            @PathVariable Long taxpayerId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            User taxpayer = userRepository.findById(taxpayerId)
                    .orElseThrow(() -> new RuntimeException("Taxpayer not found"));
            List<ActivityLogDTO> activities = activityLogService.getTaxpayerActivities(taxpayer, limit);
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
