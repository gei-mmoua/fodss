package com.gei.saccounty.service;

import com.gei.saccounty.domain.Role;
import com.gei.saccounty.domain.User;
import com.gei.saccounty.repository.RoleRepository;
import com.gei.saccounty.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    private static final int MAX_FAILED = 5;
    private static final int LOCKOUT_MINUTES = 15;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String email, String rawPassword) {
        User u = new User();
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(rawPassword));
        u.setCreatedAt(Instant.now());
        // assign default role if present
        Optional<Role> r = roleRepository.findAll().stream().findFirst();
        r.ifPresent(role -> u.getRoles().add(role));
        return userRepository.save(u);
    }

    public User findByEmail(String email) { return userRepository.findByEmail(email); }

    public void recordFailedLogin(String email) {
        User u = userRepository.findByEmail(email);
        if (u == null) return;
        Instant now = Instant.now();
        if (u.getLockoutUntil() != null && now.isBefore(u.getLockoutUntil())) return; // already locked
        int failed = (u.getFailedAttempts() == null) ? 1 : u.getFailedAttempts() + 1;
        u.setFailedAttempts(failed);
        if (failed >= MAX_FAILED) {
            u.setLockoutUntil(now.plus(LOCKOUT_MINUTES, ChronoUnit.MINUTES));
        }
        userRepository.save(u);
    }

    public void resetFailedAttempts(User u) {
        u.setFailedAttempts(0);
        u.setLockoutUntil(null);
        userRepository.save(u);
    }

    public boolean isLocked(User u) {
        if (u == null) return false;
        Instant now = Instant.now();
        return u.getLockoutUntil() != null && now.isBefore(u.getLockoutUntil());
    }

    public String generateResetToken(String email) {
        User u = userRepository.findByEmail(email);
        if (u == null) return null;
        String token = UUID.randomUUID().toString();
        u.setResetToken(token);
        u.setResetTokenExpiry(Instant.now().plus(1, ChronoUnit.HOURS));
        userRepository.save(u);
        return token;
    }

    public boolean resetPasswordByToken(String token, String newPassword) {
        User u = userRepository.findByResetToken(token);
        if (u == null) return false;
        if (u.getResetTokenExpiry() == null || Instant.now().isAfter(u.getResetTokenExpiry())) return false;
        u.setPassword(passwordEncoder.encode(newPassword));
        u.setResetToken(null);
        u.setResetTokenExpiry(null);
        u.setFailedAttempts(0);
        u.setLockoutUntil(null);
        userRepository.save(u);
        return true;
    }
}
