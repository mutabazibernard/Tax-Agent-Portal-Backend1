package com.rra.tap.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "agent_clients")
public class AgentClient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "agent_id", nullable = false)
    private User agent;

    @ManyToOne
    @JoinColumn(name = "taxpayer_id", nullable = false)
    private User taxpayer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccessLevel accessLevel;

    @Column(nullable = false)
    private LocalDate grantedDate = LocalDate.now();

    private LocalDate revokedDate;

    @Column(nullable = false)
    private Boolean active = true;

    @ElementCollection
    @CollectionTable(name = "agent_privileges", joinColumns = @JoinColumn(name = "agent_client_id"))
    @Column(name = "privilege")
    private Set<String> privileges = new HashSet<>();

    private LocalDateTime lastAccess;

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getAgent() {
        return agent;
    }

    public void setAgent(User agent) {
        this.agent = agent;
    }

    public User getTaxpayer() {
        return taxpayer;
    }

    public void setTaxpayer(User taxpayer) {
        this.taxpayer = taxpayer;
    }

    public AccessLevel getAccessLevel() {
        return accessLevel;
    }

    public void setAccessLevel(AccessLevel accessLevel) {
        this.accessLevel = accessLevel;
    }

    public LocalDate getGrantedDate() {
        return grantedDate;
    }

    public void setGrantedDate(LocalDate grantedDate) {
        this.grantedDate = grantedDate;
    }

    public LocalDate getRevokedDate() {
        return revokedDate;
    }

    public void setRevokedDate(LocalDate revokedDate) {
        this.revokedDate = revokedDate;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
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

    public enum AccessLevel {
        VIEW_ONLY, EDIT_IMPORTS, FULL_ACCESS
    }
}
