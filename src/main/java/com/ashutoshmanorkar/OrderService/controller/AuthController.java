package com.ashutoshmanorkar.OrderService.controller;

import com.ashutoshmanorkar.OrderService.config.JwtUtil;
import com.ashutoshmanorkar.OrderService.dto.LoginRequest;
import com.ashutoshmanorkar.OrderService.dto.LoginResponse;
import com.ashutoshmanorkar.OrderService.service.UserAuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UserAuthService userAuthService;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, UserAuthService userAuthService) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.userAuthService = userAuthService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest req) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
        );

        // Get roles from custom UserAuthService
        var roles = userAuthService.getRoles(req.getUsername());

        String token = jwtUtil.generateToken(req.getUsername(), Map.of("roles", roles));

        return ResponseEntity.ok(new LoginResponse(token));
    }
}
