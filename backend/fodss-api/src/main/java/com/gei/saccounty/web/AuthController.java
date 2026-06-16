package com.gei.saccounty.web;

import com.gei.saccounty.dto.AuthDtos;
import com.gei.saccounty.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/service/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;

    public AuthController(AuthenticationManager authenticationManager, UserService userService) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthDtos.LoginResponse> login(@RequestBody AuthDtos.LoginRequest req, HttpServletRequest request) {
        var user = userService.findByEmail(req.username);
        if (user != null && userService.isLocked(user)) {
            return ResponseEntity.status(423).body(new AuthDtos.LoginResponse(false, "Account locked until " + user.getLockoutUntil()));
        }

        UsernamePasswordAuthenticationToken token = new UsernamePasswordAuthenticationToken(req.username, req.password);
        try {
            Authentication auth = authenticationManager.authenticate(token);
            SecurityContextHolder.getContext().setAuthentication(auth);
            request.getSession(true); // ensure session created
            if (user != null) userService.resetFailedAttempts(user);
            return ResponseEntity.ok(new AuthDtos.LoginResponse(true, "Authenticated"));
        } catch (org.springframework.security.core.AuthenticationException ex) {
            // Bad credentials - record failed attempt
            userService.recordFailedLogin(req.username);
            return ResponseEntity.status(401).body(new AuthDtos.LoginResponse(false, "Invalid credentials"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody AuthDtos.RegisterRequest req) {
        var user = userService.register(req.email, req.password);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/request-password-reset")
    public ResponseEntity<?> requestPasswordReset(@RequestBody AuthDtos.RequestReset req) {
        String token = userService.generateResetToken(req.email);
        // In dev, return the token. In production, hook into mailer.
        return ResponseEntity.ok(java.util.Map.of("resetToken", token));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody AuthDtos.ResetPasswordRequest req) {
        boolean ok = userService.resetPasswordByToken(req.token, req.newPassword);
        if (ok) return ResponseEntity.ok().build();
        return ResponseEntity.status(400).body(java.util.Map.of("error", "Invalid or expired token"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        request.getSession(false);
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok().build();
    }

    @GetMapping("/isloggedin")
    public ResponseEntity<?> isLoggedIn() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        boolean loggedIn = auth != null && auth.isAuthenticated() && !(auth instanceof org.springframework.security.authentication.AnonymousAuthenticationToken);
        return ResponseEntity.ok(java.util.Map.of("loggedIn", loggedIn));
    }
}
