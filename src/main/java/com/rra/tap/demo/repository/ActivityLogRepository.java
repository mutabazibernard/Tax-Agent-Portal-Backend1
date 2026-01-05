package com.rra.tap.demo.repository;

import com.rra.tap.demo.model.ActivityLog;
import com.rra.tap.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {
    List<ActivityLog> findByAgentOrderByTimestampDesc(User agent);
    List<ActivityLog> findByTaxpayerOrderByTimestampDesc(User taxpayer);
    List<ActivityLog> findTop10ByAgentOrderByTimestampDesc(User agent);
    List<ActivityLog> findTop10ByTaxpayerOrderByTimestampDesc(User taxpayer);
}
