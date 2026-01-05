package com.rra.tap.demo.config;

import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Check if data already exists
        if (userRepository.count() > 0) {
            return;
        }

        // Create Admin User
        User admin = new User();
        admin.setEmail("admin@rra.gov.rw");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setFullName("Admin User");
        admin.setRole(User.UserRole.ADMIN);
        admin.setActive(true);
        admin.setMfaEnabled(false);
        userRepository.save(admin);

        // Create Sample Tax Agent
        User agent = new User();
        agent.setEmail("j.uwimana@taxagent.rw");
        agent.setPassword(passwordEncoder.encode("agent123"));
        agent.setFullName("Jean Uwimana");
        agent.setNationalId("1199080012345678");
        agent.setPhone("+250788123456");
        agent.setRole(User.UserRole.AGENT);
        agent.setLicenseId("RRA-TAL-2024-1247");
        agent.setLicenseExpiry(LocalDate.of(2025, 12, 31));
        agent.setLicenseStatus(User.LicenseStatus.ACTIVE);
        agent.setRegion("Kigali");
        agent.setViolations(0);
        agent.setActive(true);
        agent.setMfaEnabled(false);
        userRepository.save(agent);

        // Create Another Sample Tax Agent
        User agent2 = new User();
        agent2.setEmail("m.mukamana@taxagent.rw");
        agent2.setPassword(passwordEncoder.encode("agent123"));
        agent2.setFullName("Marie Mukamana");
        agent2.setNationalId("1198570012345679");
        agent2.setPhone("+250788234567");
        agent2.setRole(User.UserRole.AGENT);
        agent2.setLicenseId("RRA-TAL-2024-1246");
        agent2.setLicenseExpiry(LocalDate.of(2025, 11, 30));
        agent2.setLicenseStatus(User.LicenseStatus.ACTIVE);
        agent2.setRegion("Eastern");
        agent2.setViolations(0);
        agent2.setActive(true);
        agent2.setMfaEnabled(false);
        userRepository.save(agent2);

        // Create Sample Taxpayer
        User taxpayer = new User();
        taxpayer.setEmail("taxpayer@example.com");
        taxpayer.setPassword(passwordEncoder.encode("taxpayer123"));
        taxpayer.setFullName("Marie Mukamana");
        taxpayer.setTin("100234567");
        taxpayer.setNationalId("1199580012345680");
        taxpayer.setPhone("+250788345678");
        taxpayer.setRole(User.UserRole.TAXPAYER);
        taxpayer.setActive(true);
        taxpayer.setMfaEnabled(false);
        userRepository.save(taxpayer);

        System.out.println("Sample data initialized successfully!");
        System.out.println("Admin: admin@rra.gov.rw / admin123");
        System.out.println("Agent: j.uwimana@taxagent.rw / agent123");
        System.out.println("Taxpayer: taxpayer@example.com / taxpayer123");
    }
}
