package com.megamart.springboot.controller;

import com.megamart.springboot.dto.LoginRequest;
import com.megamart.springboot.dto.RegisterRequest;
import com.megamart.springboot.entity.EmailVerificationToken;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.EmailVerificationTokenRepository;
import com.megamart.springboot.service.EmailService;
import com.megamart.springboot.service.UserService;

import jakarta.servlet.http.HttpSession;

import java.time.LocalDateTime;
import java.util.Random;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    private final EmailService emailService;

    private final EmailVerificationTokenRepository tokenRepository;

    // Constructor
    public AuthController(
            UserService userService,
            EmailService emailService,
            EmailVerificationTokenRepository tokenRepository) {

        this.userService = userService;
        this.emailService = emailService;
        this.tokenRepository = tokenRepository;
    }

    // =====================================================
    // REGISTER PAGE
    // =====================================================

    @GetMapping("/register")
    public String registerPage(Model model) {

        model.addAttribute(
                "registerRequest",
                new RegisterRequest()
        );

        return "register";
    }

    // =====================================================
    // REGISTER NEW USER
    // =====================================================

    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute RegisterRequest request,
            Model model,
            RedirectAttributes redirectAttributes,
            HttpSession session) {

        String password = request.getPassword();

        // =====================================================
        // PASSWORD VALIDATION
        // =====================================================

        if (password == null || password.length() < 8) {

            model.addAttribute(
                    "error",
                    "Password must be at least 8 characters."
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";
        }

        if (!password.matches(".*[A-Z].*")) {

            model.addAttribute(
                    "error",
                    "Password must contain at least one uppercase letter."
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";
        }

        if (!password.matches(".*[a-z].*")) {

            model.addAttribute(
                    "error",
                    "Password must contain at least one lowercase letter."
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";
        }

        if (!password.matches(".*\\d.*")) {

            model.addAttribute(
                    "error",
                    "Password must contain at least one number."
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";
        }

        // =====================================================
        // CHECK OTP METHOD
        // =====================================================

        if ("EMAIL".equalsIgnoreCase(request.getOtpMethod())) {

            if (request.getEmail() == null ||
                    request.getEmail().trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Please enter your email address."
                );

                model.addAttribute(
                        "registerRequest",
                        request
                );

                return "register";
            }

        } else if ("SMS".equalsIgnoreCase(request.getOtpMethod())) {

            if (request.getPhone() == null ||
                    request.getPhone().trim().isEmpty()) {

                model.addAttribute(
                        "error",
                        "Please enter your phone number."
                );

                model.addAttribute(
                        "registerRequest",
                        request
                );

                return "register";
            }

            // =================================================
            // SMS NOT AVAILABLE YET
            // =================================================

            model.addAttribute(
                    "error",
                    "SMS verification is currently unavailable. Please use Email OTP."
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";

        } else {

            model.addAttribute(
                    "error",
                    "Please select Email or Phone."
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";
        }

        // =====================================================
        // CREATE USER
        // =====================================================

        try {

            User user = new User();

            user.setFullName(
                    request.getName()
            );

            user.setEmail(
                    request.getEmail()
            );

            user.setPhone(
                    request.getPhone()
            );

            user.setAddress(
                    request.getAddress()
            );

            user.setPassword(
                    request.getPassword()
            );

            user.setEmailVerified(false);

            // =================================================
            // SAVE USER
            // =================================================

            User savedUser =
                    userService.registerUser(user);

            // =================================================
            // GENERATE 6 DIGIT OTP
            // =================================================

            String otp =
                    String.format(
                            "%06d",
                            new Random().nextInt(1000000)
                    );

            // =================================================
            // SAVE OTP
            // =================================================

            EmailVerificationToken verificationToken =
                    new EmailVerificationToken();

            verificationToken.setToken(otp);

            verificationToken.setUser(savedUser);

            verificationToken.setExpiryDate(
                    LocalDateTime.now().plusMinutes(5)
            );

            verificationToken.setPurpose(
                    EmailVerificationToken.TokenPurpose.EMAIL_VERIFICATION
            );

            tokenRepository.save(
                    verificationToken
            );

            // =================================================
            // EMAIL OTP
            // =================================================

            emailService.sendOtpEmail(
                    savedUser.getEmail(),
                    otp
            );

            // =================================================
            // SAVE EMAIL IN SESSION
            // =================================================

            session.setAttribute(
                    "verifyEmail",
                    savedUser.getEmail()
            );

            session.setAttribute(
                    "otpMethod",
                    "EMAIL"
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "OTP sent to your email."
            );

            return "redirect:/verify-otp";

        } catch (RuntimeException e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            model.addAttribute(
                    "registerRequest",
                    request
            );

            return "register";
        }
    }

    // =====================================================
    // SHOW LOGIN PAGE
    // =====================================================

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(
                    value = "error",
                    required = false
            )
            String error,

            @RequestParam(
                    value = "locked",
                    required = false
            )
            String locked,

            Model model) {

        model.addAttribute(
                "loginRequest",
                new LoginRequest()
        );

        // =================================================
        // LOCKED ACCOUNT MESSAGE
        // =================================================

        if (locked != null) {

            model.addAttribute(
                    "error",
                    "This email is locked. Please use another email address and phone number."
            );

        }

        // =================================================
        // NORMAL LOGIN ERROR
        // =================================================

        else if (error != null) {

            model.addAttribute(
                    "error",
                    "Invalid email or password."
            );
        }

        return "login";
    }
}