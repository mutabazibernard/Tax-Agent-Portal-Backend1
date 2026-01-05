package com.rra.tap.demo.service;

import com.rra.tap.demo.dto.LoginRequest;
import com.rra.tap.demo.dto.LoginResponse;
import com.rra.tap.demo.dto.UserDTO;
import com.rra.tap.demo.model.User;
import com.rra.tap.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    public LoginResponse login(LoginRequest loginRequest) {
        // Find user by email or TIN
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .or(() -> userRepository.findByTin(loginRequest.getEmail()))
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        // Verify password
        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        // Verify role matches
        if (!user.getRole().name().equalsIgnoreCase(loginRequest.getRole())) {
            throw new RuntimeException("Invalid role for this user");
        }

        // Check if user is active
        if (!user.getActive()) {
            throw new RuntimeException("Account is inactive");
        }

        // For agents, check license status
        if (user.getRole() == User.UserRole.AGENT) {
            if (user.getLicenseStatus() != User.LicenseStatus.ACTIVE) {
                throw new RuntimeException("Agent license is not active");
            }
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);

        // Convert to DTO
        UserDTO userDTO = userService.convertToDTO(user);

        return new LoginResponse(token, userDTO);
    }

    public UserDTO register(User user) {
        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        // Check if TIN already exists (for taxpayers)
        if (user.getTin() != null && userRepository.existsByTin(user.getTin())) {
            throw new RuntimeException("TIN already registered");
        }

        // Check if National ID already exists
        if (user.getNationalId() != null && userRepository.existsByNationalId(user.getNationalId())) {
            throw new RuntimeException("National ID already registered");
        }

        return userService.createUser(user);
    }
}
