package com.megamart.springboot.controller;

import com.megamart.springboot.entity.EmailVerificationToken;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.EmailVerificationTokenRepository;
import com.megamart.springboot.repository.UserRepository;
import com.megamart.springboot.service.EmailService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Random;

@Controller
public class ForgotPasswordController {

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public ForgotPasswordController(
            UserRepository userRepository,
            EmailVerificationTokenRepository tokenRepository,
            EmailService emailService,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }


    // =========================================
    // FORGOT PASSWORD PAGE
    // =========================================

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {

        return "forgot-password";
    }


    // =========================================
    // SEND OTP
    // =========================================

    @PostMapping("/forgot-password")
    public String sendResetOtp(
            @RequestParam("email") String email,
            Model model) {

        // Find user
        User user = userRepository.findByEmail(email)
                .orElse(null);


        // Do not reveal whether an email exists
        if (user == null) {

            model.addAttribute(
                    "error",
                    "If an account exists with this email, a verification code has been sent."
            );

            return "forgot-password";
        }

        // CHECK ACCOUNT LOCK
        if (user.isAccountLocked()) {

            model.addAttribute(
                    "error",
                    "This account is locked. Password reset is unavailable."
            );

            return "forgot-password";
        }

        // Remove old OTP
        tokenRepository.deleteByUser(user);


        // Generate 6-digit OTP
        String otp = String.format(
                "%06d",
                new Random().nextInt(1000000)
        );


        // OTP expires in 5 minutes
        LocalDateTime expiryDate =
                LocalDateTime.now().plusMinutes(5);


        // Save OTP
        EmailVerificationToken token =
                new EmailVerificationToken(
                        otp,
                        user,
                        expiryDate,
                        EmailVerificationToken.TokenPurpose.PASSWORD_RESET
                );
        tokenRepository.save(token);


        // Send OTP
        emailService.sendOtpEmail(
                user.getEmail(),
                otp
        );


        // Store email temporarily for next step
        model.addAttribute(
                "email",
                user.getEmail()
        );


        return "verify-reset-otp";
    }


    // =========================================
    // VERIFY OTP PAGE
    // =========================================

    @GetMapping("/verify-reset-otp")
    public String verifyOtpPage() {
        return "verify-reset-otp";
    }


    // =========================================
    // VERIFY OTP
    // =========================================

    @PostMapping("/verify-reset-otp")
    public String verifyOtp(
            @RequestParam("otp") String otp,
            Model model) {

        EmailVerificationToken token =
                tokenRepository.findByToken(otp)
                        .orElse(null);


        // OTP doesn't exist
        if (token == null) {

            model.addAttribute(
                    "error",
                    "Invalid verification code."
            );

            return "verify-reset-otp";
        }


        // OTP expired
        if (token.getExpiryDate()
                .isBefore(LocalDateTime.now())) {

            tokenRepository.delete(token);

            model.addAttribute(
                    "error",
                    "This verification code has expired. Please request a new code."
            );

            return "verify-reset-otp";
        }


        // OTP is correct
        User user = token.getUser();


        // Pass email to reset-password page
        model.addAttribute(
                "email",
                user.getEmail()
        );


        // Delete used OTP
        tokenRepository.delete(token);


        return "reset-password";
    }


    // =========================================
    // RESET PASSWORD PAGE
    // =========================================

    @GetMapping("/reset-password")
    public String resetPasswordPage() {

        return "reset-password";
    }
 // =========================================
 // RESET PASSWORD
 // =========================================

 @PostMapping("/reset-password")
 public String resetPassword(
         @RequestParam("email") String email,
         @RequestParam("password") String password,
         @RequestParam("confirmPassword") String confirmPassword,
         Model model) {

     // Check passwords match
     if (!password.equals(confirmPassword)) {

         model.addAttribute(
                 "error",
                 "Passwords do not match."
         );

         model.addAttribute("email", email);

         return "reset-password";
     }

     // Find user
     User user = userRepository.findByEmail(email)
             .orElse(null);

     if (user == null) {

         model.addAttribute(
                 "error",
                 "Unable to reset password."
         );

         return "reset-password";
     }

     // Encode new password
     user.setPassword(passwordEncoder.encode(password));

     // Save user
     userRepository.save(user);

     // Success
     return "redirect:/login?reset=success";
 }
}