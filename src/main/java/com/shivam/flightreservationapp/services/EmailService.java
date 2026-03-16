package com.shivam.flightreservationapp.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendResetPasswordEmail(String toEmail, String resetLink) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Reset Your Password - Flight Reservation App");
        message.setText("Hi,\n\nTo reset your password, click the link below:\n" + resetLink +
                "\n\nIf you didn't request this, please ignore this email.");
        mailSender.send(message);
    }
}