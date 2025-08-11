package com.example.jwtapp;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping
public class TestAuthController {

    @GetMapping("/admin")
    public ResponseEntity<?> adminAccess() {
        return ResponseEntity.ok("admin API called");
    }

    @GetMapping("/user")
    public ResponseEntity<?> getUserAccess() {
        return ResponseEntity.ok("user API called");
    }

    @GetMapping("/hello")
    public ResponseEntity<?> getHello() {
        return ResponseEntity.ok("Hello is successful");
    }
}
