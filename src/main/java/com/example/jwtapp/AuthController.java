package com.example.jwtapp;

import com.example.jwtapp.dto.AuthRequest;
import io.jsonwebtoken.JwtException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserDetailsService userDetailsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody AuthRequest authRequest) {
        try {
            userDetailsService.loadUserByUsername(authRequest.username());
            // User exists
            return ResponseEntity.badRequest().body("Username already exists");
        } catch (UsernameNotFoundException e) {
            // User does not exist - proceed to register
            User user = new User();
            user.setUsername(authRequest.username());
            user.setPassword(passwordEncoder.encode(authRequest.password()));
            user.setRole("ROLE_USER"); //By default
            userRepository.save(user);
            return ResponseEntity.ok("User Registered Successfully");
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.username(), authRequest.password())
            );
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.username());

        List<String> roles = userDetails.getAuthorities().stream().map(auth->auth.getAuthority()).toList();

        final String accessToken = jwtUtil.generateAccessToken(userDetails.getUsername(),roles);
        final String refreshToken = jwtUtil.generateRefreshToken(userDetails.getUsername(),roles);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);

        return ResponseEntity.ok(tokens);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        if (refreshToken == null || refreshToken.isEmpty()) {
            return ResponseEntity.badRequest().body("Refresh token is missing");
        }

        String username;
        try {
            username = jwtUtil.extractUsername(refreshToken);
        } catch (JwtException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid refresh token");
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (!jwtUtil.validateToken(refreshToken, userDetails)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired refresh token");
        }
       List<String> roles= userDetails.getAuthorities().stream().map(auth->auth.getAuthority()).toList();
        String newAccessToken = jwtUtil.generateAccessToken(username,roles);
        Map<String, String> tokenResponse = new HashMap<>();
        tokenResponse.put("accessToken", newAccessToken);

        return ResponseEntity.ok(tokenResponse);
    }

    @PostMapping("/assign-role")
    public ResponseEntity<?> assignRole(@RequestBody  Map<String,String> map) {
        String username = map.get("username");
        String role = map.get("role");
        Optional<User> userOpt = userRepository.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.badRequest().body("User not found");
        }

        User user = userOpt.get();
        user.setRole(role);  // e.g. ROLE_ADMIN, ROLE_USER
        userRepository.save(user);

        return ResponseEntity.ok("Role assigned successfully");
    }

}
