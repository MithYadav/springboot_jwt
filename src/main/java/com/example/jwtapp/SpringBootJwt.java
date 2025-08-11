package com.example.jwtapp;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.security.Key;
import java.util.Base64;

@SpringBootApplication
public class SpringBootJwt {

    public static void main(String[] args) {

        SpringApplication.run(SpringBootJwt.class,args);

 /*       Key key = Keys.secretKeyFor(SignatureAlgorithm.HS512); // Generates a 512-bit key
        String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());
        System.out.println("Your secure Base64-encoded key: " + base64Key);*/
    }
}
