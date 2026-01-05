package com.rra.tap.demo.controller;

import com.rra.tap.demo.dto.ActivityLogDTO;
import com.rra.tap.demo.dto.AgentClientDTO;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.UserRepository;
import com.rra.tap.demo.service.ActivityLogService;
import com.rra.tap.demo.service.AgentClientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/agent")
@CrossOrigin(origins = "*")
public class AgentController {

    @Autowired
    private AgentClientService agentClientService;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/{agentId}/clients")
    public ResponseEntity<List<AgentClientDTO>> getAgentClients(@PathVariable Long agentId) {
        try {
            List<AgentClientDTO> clients = agentClientService.getAgentClients(agentId);
            return ResponseEntity.ok(clients);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{agentId}/activities")
    public ResponseEntity<List<ActivityLogDTO>> getAgentActivities(
            @PathVariable Long agentId,
            @RequestParam(defaultValue = "10") int limit) {
        try {
            User agent = userRepository.findById(agentId)
                    .orElseThrow(() -> new RuntimeException("Agent not found"));
            List<ActivityLogDTO> activities = activityLogService.getAgentActivities(agent, limit);
            return ResponseEntity.ok(activities);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/{agentId}/dashboard/stats")
    public ResponseEntity<Map<String, Object>> getAgentDashboardStats(@PathVariable Long agentId) {
        try {
            Map<String, Object> stats = new HashMap<>();
            Long clientCount = agentClientService.getClientCount(agentId);
            
            stats.put("totalClients", clientCount);
            stats.put("upcomingDeadlines", 0); // Placeholder
            stats.put("complianceRate", 98); // Placeholder
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/clients/{agentClientId}/access")
    public ResponseEntity<Void> updateLastAccess(@PathVariable Long agentClientId) {
        try {
            agentClientService.updateLastAccess(agentClientId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
