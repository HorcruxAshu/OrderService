package com.ashutoshmanorkar.OrderService.service;

import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class UserAuthService implements UserDetailsService {

    private final PasswordEncoder encoder;

    private final Map<String, UserDetails> users = new HashMap<>();
    private final Map<String, List<String>> roleMap = new HashMap<>();

    public UserAuthService(PasswordEncoder encoder) {
        this.encoder = encoder;

        // Create USER
        users.put("user1", User.builder()
                .username("user1")
                .password(encoder.encode("password"))
                .roles("USER")
                .build()
        );
        roleMap.put("user1", List.of("USER"));

        // Create ADMIN
        users.put("admin1", User.builder()
                .username("admin1")
                .password(encoder.encode("password"))
                .roles("ADMIN")
                .build()
        );
        roleMap.put("admin1", List.of("ADMIN"));
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {
        if (!users.containsKey(username)) {
            throw new UsernameNotFoundException("User not found");
        }
        return users.get(username);
    }

    public List<String> getRoles(String username) {
        return roleMap.getOrDefault(username, List.of());
    }
}
