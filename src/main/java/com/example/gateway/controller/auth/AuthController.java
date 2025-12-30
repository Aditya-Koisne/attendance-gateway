package com.example.gateway.controller.auth;

import com.example.gateway.model.request.LoginRequest;
import com.example.gateway.model.response.LoginResponse;
import com.example.gateway.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        try {
            // Authenticate user
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            // Generate JWT token
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            log.info("User logged in successfully: {}", request.getUsername());

            return ResponseEntity.ok(new LoginResponse(
                    token,
                    userDetails.getUsername(),
                    "Login successful"
            ));

        } catch (Exception e) {
            log.error("Login failed for user: {}", request.getUsername());
            return ResponseEntity.status(401).body(new LoginResponse(
                    null,
                    null,
                    "Invalid username or password"
            ));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // JWT is stateless, logout is handled on client side by removing token
        log.info("User logged out");
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/validate")
    public ResponseEntity<String> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            String token = authHeader.substring(7);
            String username = jwtUtil.extractUsername(token);

            if (!jwtUtil.isTokenExpired(token)) {
                return ResponseEntity.ok("Token is valid for user: " + username);
            }
            return ResponseEntity.status(401).body("Token expired");
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }
}
