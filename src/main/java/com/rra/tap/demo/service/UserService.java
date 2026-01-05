package com.rra.tap.demo.service;

import com.rra.tap.demo.dto.*;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public UserDTO createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());
        User savedUser = userRepository.save(user);
        return convertToDTO(savedUser);
    }

    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToDTO(user);
    }

    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return convertToDTO(user);
    }

    public UserDTO getUserByLicenseId(String licenseId) {
        User user = userRepository.findByLicenseId(licenseId)
                .orElseThrow(() -> new RuntimeException("Agent not found"));
        return convertToDTO(user);
    }

    public List<UserDTO> getAllAgents() {
        return userRepository.findByRole(User.UserRole.AGENT)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getActiveAgents() {
        return userRepository.findByRoleAndActive(User.UserRole.AGENT, true)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<UserDTO> getAgentsByStatus(String status) {
        User.LicenseStatus licenseStatus = User.LicenseStatus.valueOf(status.toUpperCase());
        return userRepository.findByRoleAndLicenseStatus(User.UserRole.AGENT, licenseStatus)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserDTO updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (userDetails.getFullName() != null) user.setFullName(userDetails.getFullName());
        if (userDetails.getPhone() != null) user.setPhone(userDetails.getPhone());
        if (userDetails.getRegion() != null) user.setRegion(userDetails.getRegion());
        if (userDetails.getLicenseStatus() != null) user.setLicenseStatus(userDetails.getLicenseStatus());
        
        user.setUpdatedAt(LocalDateTime.now());
        User updatedUser = userRepository.save(user);
        return convertToDTO(updatedUser);
    }

    @Transactional
    public void updateLicenseStatus(Long userId, User.LicenseStatus status) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setLicenseStatus(status);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Transactional
    public void incrementViolations(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setViolations(user.getViolations() + 1);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    public UserDTO convertToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setTin(user.getTin());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole().name().toLowerCase());
        dto.setLicenseId(user.getLicenseId());
        dto.setLicenseExpiry(user.getLicenseExpiry());
        dto.setRegion(user.getRegion());
        dto.setLicenseStatus(user.getLicenseStatus() != null ? user.getLicenseStatus().name().toLowerCase() : null);
        dto.setViolations(user.getViolations());
        dto.setActive(user.getActive());
        return dto;
    }
}
