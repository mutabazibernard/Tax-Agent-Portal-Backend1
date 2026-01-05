package com.rra.tap.demo.repository;

import com.rra.tap.demo.model.AgentClient;
import com.rra.tap.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AgentClientRepository extends JpaRepository<AgentClient, Long> {
    List<AgentClient> findByAgentAndActive(User agent, Boolean active);
    List<AgentClient> findByTaxpayerAndActive(User taxpayer, Boolean active);
    Optional<AgentClient> findByAgentAndTaxpayerAndActive(User agent, User taxpayer, Boolean active);
    Boolean existsByAgentAndTaxpayerAndActive(User agent, User taxpayer, Boolean active);
    Long countByAgentAndActive(User agent, Boolean active);
}
