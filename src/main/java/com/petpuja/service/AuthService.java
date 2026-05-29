package com.petpuja.service;

import com.petpuja.model.User;
import com.petpuja.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    public String register(User user) {

        userRepository.save(user);

        return "User Registered Successfully";
    }

    public String login(String email, String password) {

        User user = userRepository.findByEmail(email)
                .orElse(null);

        if (user != null &&
                user.getPassword().equals(password)) {

            return "Login Successful";
        }

        return "Invalid Credentials";
    }
}