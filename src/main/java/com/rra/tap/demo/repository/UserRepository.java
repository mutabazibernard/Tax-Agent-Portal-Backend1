package com.rra.tap.demo.repository;

import com.rra.tap.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByTin(String tin);
    Optional<User> findByNationalId(String nationalId);
    Optional<User> findByLicenseId(String licenseId);
    List<User> findByRole(User.UserRole role);
    List<User> findByRoleAndActive(User.UserRole role, Boolean active);
    List<User> findByRoleAndLicenseStatus(User.UserRole role, User.LicenseStatus licenseStatus);
    Boolean existsByEmail(String email);
    Boolean existsByTin(String tin);
    Boolean existsByNationalId(String nationalId);
}
