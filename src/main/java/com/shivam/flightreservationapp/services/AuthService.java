package com.shivam.flightreservationapp.services;

import com.shivam.flightreservationapp.entities.User;
import com.shivam.flightreservationapp.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public String handleForgotPassword(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            return "User not found";
        }

        String token = UUID.randomUUID().toString();
        user.setResetToken(token);
        userRepository.save(user);

        String resetLink = "http://localhost:5173/reset-password?token=" + token;
        emailService.sendResetPasswordEmail(user.getEmail(), resetLink);

        return "Reset link sent to email";
    }

    public String resetPassword(String token, String newPassword) {
        User user = userRepository.findByResetToken(token);
        if (user == null) {
            return "Invalid or expired token";
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null); // clear the token
        userRepository.save(user);

        return "Password reset successful";
    }
}
