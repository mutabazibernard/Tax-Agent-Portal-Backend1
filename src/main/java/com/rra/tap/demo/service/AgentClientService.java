package com.rra.tap.demo.service;

import com.rra.tap.demo.dto.AgentClientDTO;
import com.rra.tap.demo.dto.GrantAccessRequest;
import com.rra.tap.demo.model.AgentClient;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.AgentClientRepository;
import com.rra.tap.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AgentClientService {

    @Autowired
    private AgentClientRepository agentClientRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private ActivityLogService activityLogService;

    @Transactional
    public AgentClientDTO grantAccess(Long taxpayerId, GrantAccessRequest request) {
        User taxpayer = userRepository.findById(taxpayerId)
                .orElseThrow(() -> new RuntimeException("Taxpayer not found"));

        User agent = userRepository.findByLicenseId(request.getAgentLicenseId())
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        // Verify agent is active
        if (!agent.getActive() || agent.getLicenseStatus() != User.LicenseStatus.ACTIVE) {
            throw new RuntimeException("Agent license is not active");
        }

        // Check if relationship already exists
        if (agentClientRepository.existsByAgentAndTaxpayerAndActive(agent, taxpayer, true)) {
            throw new RuntimeException("Access already granted to this agent");
        }

        AgentClient agentClient = new AgentClient();
        agentClient.setAgent(agent);
        agentClient.setTaxpayer(taxpayer);
        agentClient.setAccessLevel(AgentClient.AccessLevel.valueOf(request.getAccessLevel().toUpperCase().replace(" ", "_")));
        agentClient.setPrivileges(request.getPrivileges());
        agentClient.setGrantedDate(LocalDate.now());
        agentClient.setActive(true);

        AgentClient saved = agentClientRepository.save(agentClient);

        // Log activity
        activityLogService.logActivity(agent, taxpayer, "Access granted", 
                "Taxpayer granted " + request.getAccessLevel() + " access");

        return convertToDTO(saved);
    }

    @Transactional
    public void revokeAccess(Long taxpayerId, Long agentClientId) {
        AgentClient agentClient = agentClientRepository.findById(agentClientId)
                .orElseThrow(() -> new RuntimeException("Agent-Client relationship not found"));

        if (!agentClient.getTaxpayer().getId().equals(taxpayerId)) {
            throw new RuntimeException("Unauthorized to revoke this access");
        }

        agentClient.setActive(false);
        agentClient.setRevokedDate(LocalDate.now());
        agentClientRepository.save(agentClient);

        // Log activity
        activityLogService.logActivity(agentClient.getAgent(), agentClient.getTaxpayer(), 
                "Access revoked", "Taxpayer revoked agent access");
    }

    public List<AgentClientDTO> getAgentClients(Long agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));

        return agentClientRepository.findByAgentAndActive(agent, true)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<AgentClientDTO> getTaxpayerAgents(Long taxpayerId) {
        User taxpayer = userRepository.findById(taxpayerId)
                .orElseThrow(() -> new RuntimeException("Taxpayer not found"));

        return agentClientRepository.findByTaxpayerAndActive(taxpayer, true)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public void updateLastAccess(Long agentClientId) {
        AgentClient agentClient = agentClientRepository.findById(agentClientId)
                .orElseThrow(() -> new RuntimeException("Agent-Client relationship not found"));
        agentClient.setLastAccess(LocalDateTime.now());
        agentClientRepository.save(agentClient);
    }

    public Long getClientCount(Long agentId) {
        User agent = userRepository.findById(agentId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        return agentClientRepository.countByAgentAndActive(agent, true);
    }

    private AgentClientDTO convertToDTO(AgentClient agentClient) {
        AgentClientDTO dto = new AgentClientDTO();
        dto.setId(agentClient.getId());
        dto.setAgent(userService.convertToDTO(agentClient.getAgent()));
        dto.setTaxpayer(userService.convertToDTO(agentClient.getTaxpayer()));
        dto.setAccessLevel(agentClient.getAccessLevel().name().toLowerCase().replace("_", " "));
        dto.setGrantedDate(agentClient.getGrantedDate());
        dto.setPrivileges(agentClient.getPrivileges());
        dto.setLastAccess(agentClient.getLastAccess());
        dto.setActive(agentClient.getActive());
        return dto;
    }
}
