package com.rra.tap.demo.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String fullName;

    @Column(unique = true)
    private String tin; // Tax Identification Number

    @Column(unique = true)
    private String nationalId;

    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    @Column(nullable = false)
    private Boolean active = true;

    @Column(nullable = false)
    private Boolean mfaEnabled = false;

    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    // Agent-specific fields
    private String licenseId;
    private LocalDate licenseExpiry;
    private String region;
    private Integer violations = 0;

    @Enumerated(EnumType.STRING)
    private LicenseStatus licenseStatus;

    // Additional agent fields
    private String companyName;
    private String businessRegistration;
    
    @ElementCollection
    @CollectionTable(name = "agent_specializations", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "specialization")
    private Set<String> specializations = new HashSet<>();
    
    private String address;
    private Boolean verified = false;
    private Double rating = 0.0;
    private LocalDateTime lastLogin;

    // Relationships
    @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
    private Set<AgentClient> clients = new HashSet<>();

    @OneToMany(mappedBy = "taxpayer", cascade = CascadeType.ALL)
    private Set<AgentClient> authorizedAgents = new HashSet<>();

    @OneToMany(mappedBy = "agent", cascade = CascadeType.ALL)
    private Set<ActivityLog> activities = new HashSet<>();

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getTin() {
        return tin;
    }

    public void setTin(String tin) {
        this.tin = tin;
    }

    public String getNationalId() {
        return nationalId;
    }

    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Boolean getMfaEnabled() {
        return mfaEnabled;
    }

    public void setMfaEnabled(Boolean mfaEnabled) {
        this.mfaEnabled = mfaEnabled;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getLicenseId() {
        return licenseId;
    }

    public void setLicenseId(String licenseId) {
        this.licenseId = licenseId;
    }

    public LocalDate getLicenseExpiry() {
        return licenseExpiry;
    }

    public void setLicenseExpiry(LocalDate licenseExpiry) {
        this.licenseExpiry = licenseExpiry;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public Integer getViolations() {
        return violations;
    }

    public void setViolations(Integer violations) {
        this.violations = violations;
    }

    public LicenseStatus getLicenseStatus() {
        return licenseStatus;
    }

    public void setLicenseStatus(LicenseStatus licenseStatus) {
        this.licenseStatus = licenseStatus;
    }

    public Set<AgentClient> getClients() {
        return clients;
    }

    public void setClients(Set<AgentClient> clients) {
        this.clients = clients;
    }

    public Set<AgentClient> getAuthorizedAgents() {
        return authorizedAgents;
    }

    public void setAuthorizedAgents(Set<AgentClient> authorizedAgents) {
        this.authorizedAgents = authorizedAgents;
    }

    public Set<ActivityLog> getActivities() {
        return activities;
    }

    public void setActivities(Set<ActivityLog> activities) {
        this.activities = activities;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getBusinessRegistration() {
        return businessRegistration;
    }

    public void setBusinessRegistration(String businessRegistration) {
        this.businessRegistration = businessRegistration;
    }

    public Set<String> getSpecializations() {
        return specializations;
    }

    public void setSpecializations(Set<String> specializations) {
        this.specializations = specializations;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Boolean getVerified() {
        return verified;
    }

    public void setVerified(Boolean verified) {
        this.verified = verified;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public void setLastLogin(LocalDateTime lastLogin) {
        this.lastLogin = lastLogin;
    }

    public enum UserRole {
        ADMIN, AGENT, TAXPAYER
    }

    public enum LicenseStatus {
        PENDING, ACTIVE, SUSPENDED, REVOKED
    }
}
