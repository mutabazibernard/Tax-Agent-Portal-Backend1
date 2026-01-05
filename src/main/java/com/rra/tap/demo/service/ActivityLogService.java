package com.rra.tap.demo.service;

import com.rra.tap.demo.dto.ActivityLogDTO;
import com.rra.tap.demo.model.ActivityLog;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.ActivityLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ActivityLogService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Transactional
    public void logActivity(User agent, User taxpayer, String action, String details) {
        ActivityLog log = new ActivityLog();
        log.setAgent(agent);
        log.setTaxpayer(taxpayer);
        log.setAction(action);
        log.setDetails(details);
        log.setTimestamp(LocalDateTime.now());
        activityLogRepository.save(log);
    }

    public List<ActivityLogDTO> getAgentActivities(User agent, int limit) {
        List<ActivityLog> logs = limit > 0 
                ? activityLogRepository.findTop10ByAgentOrderByTimestampDesc(agent)
                : activityLogRepository.findByAgentOrderByTimestampDesc(agent);
        
        return logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ActivityLogDTO> getTaxpayerActivities(User taxpayer, int limit) {
        List<ActivityLog> logs = limit > 0 
                ? activityLogRepository.findTop10ByTaxpayerOrderByTimestampDesc(taxpayer)
                : activityLogRepository.findByTaxpayerOrderByTimestampDesc(taxpayer);
        
        return logs.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ActivityLogDTO convertToDTO(ActivityLog log) {
        ActivityLogDTO dto = new ActivityLogDTO();
        dto.setId(log.getId());
        dto.setAgentName(log.getAgent().getFullName());
        dto.setTaxpayerName(log.getTaxpayer() != null ? log.getTaxpayer().getFullName() : null);
        dto.setAction(log.getAction());
        dto.setTimestamp(log.getTimestamp());
        dto.setDetails(log.getDetails());
        return dto;
    }
}
