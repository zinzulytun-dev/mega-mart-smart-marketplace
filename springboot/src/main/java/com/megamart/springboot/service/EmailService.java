package com.megamart.springboot.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Value("${megamart.mail.from}")
    private String senderName;


    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }


    public void sendOtpEmail(
            String email,
            String otp) {

        SimpleMailMessage message =
                new SimpleMailMessage();


        // Recipient
        message.setTo(email);


        // Sender email
        message.setFrom(
                senderEmail
        );


        // Display name
        message.setSubject(
                "MegaMart Email Verification OTP"
        );


        message.setText(
                "Welcome to MegaMart!\n\n"
                +
                "Your verification code is: "
                +
                otp
                +
                "\n\n"
                +
                "This code will expire in 5 minutes.\n\n"
                +
                "MegaMart no-reply"
        );


        mailSender.send(message);

    }

}