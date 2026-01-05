package com.rra.tap.demo.dto;

import java.util.Set;

public class GrantAccessRequest {
    private String agentLicenseId;
    private String accessLevel;
    private Set<String> privileges;

    // Getters and Setters
    public String getAgentLicenseId() {
        return agentLicenseId;
    }

    public void setAgentLicenseId(String agentLicenseId) {
        this.agentLicenseId = agentLicenseId;
    }

    public String getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(String accessLevel) {
        this.accessLevel = accessLevel;
    }

    public Set<String> getPrivileges() {
        return privileges;
    }

    public void setPrivileges(Set<String> privileges) {
        this.privileges = privileges;
    }
}
