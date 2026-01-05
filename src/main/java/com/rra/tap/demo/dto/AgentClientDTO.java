package com.rra.tap.demo.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Set;

public class AgentClientDTO {
    private Long id;
    private UserDTO agent;
    private UserDTO taxpayer;
    private String accessLevel;
    private LocalDate grantedDate;
    private Set<String> privileges;
    private LocalDateTime lastAccess;
    private Boolean active;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UserDTO getAgent() {
        return agent;
    }

    public void setAgent(UserDTO agent) {
        this.agent = agent;
    }

    public UserDTO getTaxpayer() {
        return taxpayer;
    }

    public void setTaxpayer(UserDTO taxpayer) {
        this.taxpayer = taxpayer;
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(String accessLevel) {
        this.accessLevel = accessLevel;
    }

    public LocalDate getGrantedDate() {
        return grantedDate;
    }

    public void setGrantedDate(LocalDate grantedDate) {
        this.grantedDate = grantedDate;
    }

    public Set<String> getPrivileges() {
        return privileges;
    }

    public void setPrivileges(Set<String> privileges) {
        this.privileges = privileges;
    }

    public LocalDateTime getLastAccess() {
        return lastAccess;
    }

    public void setLastAccess(LocalDateTime lastAccess) {
        this.lastAccess = lastAccess;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }
}
