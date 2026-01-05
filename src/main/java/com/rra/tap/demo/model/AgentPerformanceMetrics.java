package com.rra.tap.demo.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "agent_performance_metrics")
public class AgentPerformanceMetrics {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tax_agent_id", nullable = false)
    private User taxAgent;

    @Column(nullable = false)
    private String period; // e.g., '2024-12'

    private Integer activeClients = 0;
    private Integer transactionsProcessed = 0;
    private BigDecimal complianceRate = BigDecimal.ZERO;
    private Integer averageResponseTime = 0; // in hours
    private BigDecimal clientSatisfaction = BigDecimal.ZERO;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getTaxAgent() {
        return taxAgent;
    }

    public void setTaxAgent(User taxAgent) {
        this.taxAgent = taxAgent;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public Integer getActiveClients() {
        return activeClients;
    }

    public void setActiveClients(Integer activeClients) {
        this.activeClients = activeClients;
    }

    public Integer getTransactionsProcessed() {
        return transactionsProcessed;
    }

    public void setTransactionsProcessed(Integer transactionsProcessed) {
        this.transactionsProcessed = transactionsProcessed;
    }

    public BigDecimal getComplianceRate() {
        return complianceRate;
    }

    public void setComplianceRate(BigDecimal complianceRate) {
        this.complianceRate = complianceRate;
    }

    public Integer getAverageResponseTime() {
        return averageResponseTime;
    }

    public void setAverageResponseTime(Integer averageResponseTime) {
        this.averageResponseTime = averageResponseTime;
    }

    public BigDecimal getClientSatisfaction() {
        return clientSatisfaction;
    }

    public void setClientSatisfaction(BigDecimal clientSatisfaction) {
        this.clientSatisfaction = clientSatisfaction;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
