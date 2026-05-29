package com.petpuja.controller;

import com.petpuja.dto.LoginRequestDTO;
import com.petpuja.model.User;
import com.petpuja.service.AuthService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/register")
    public String register(@RequestBody User user) {

        return authService.register(user);
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginRequestDTO dto) {

        return authService.login(
                dto.getEmail(),
                dto.getPassword()
        );
    }
}