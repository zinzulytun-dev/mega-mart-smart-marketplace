package com.megamart.springboot.controller;


import java.time.LocalDateTime;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import com.megamart.springboot.entity.EmailVerificationToken;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.EmailVerificationTokenRepository;
import com.megamart.springboot.repository.UserRepository;


import jakarta.servlet.http.HttpSession;



@Controller
public class VerificationController {



    private final EmailVerificationTokenRepository tokenRepository;

    private final UserRepository userRepository;



    public VerificationController(
            EmailVerificationTokenRepository tokenRepository,
            UserRepository userRepository) {

        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;

    }





    // Open OTP page

    @GetMapping("/verify-otp")
    public String verifyOtpPage(Model model) {

        model.addAttribute("showOtp", true);

        return "verify-otp";
    }



    // Check OTP

    @PostMapping("/verify-otp")
    public String verifyOtp(
            @RequestParam("otpCode") String otpCode,
            HttpSession session,
            Model model) {



        String email =
                (String) session.getAttribute(
                        "verifyEmail"
                );



        if(email == null) {

            model.addAttribute(
                    "error",
                    "Session expired. Please register again."
            );

            return "verify-otp";

        }



        User user =
                userRepository
                .findByEmail(email)
                .orElse(null);



        if(user == null) {

            model.addAttribute(
                    "error",
                    "User not found."
            );

            return "verify-otp";

        }




        EmailVerificationToken verificationToken =
                tokenRepository
                .findByUser(user)
                .orElse(null);




        if(verificationToken == null) {

            model.addAttribute(
                    "error",
                    "OTP not found."
            );

            return "verify-otp";

        }





        // Check expiry

        if(verificationToken.getExpiryDate()
                .isBefore(LocalDateTime.now())) {


            model.addAttribute(
                    "error",
                    "OTP expired."
            );


            return "verify-otp";

        }





        // Check OTP

        if(!verificationToken
                .getToken()
                .equals(otpCode)) {


            model.addAttribute(
                    "error",
                    "Invalid OTP."
            );


            return "verify-otp";

        }





        // Success

        user.setEmailVerified(true);

        userRepository.save(user);


        tokenRepository.delete(verificationToken);


        session.removeAttribute("verifyEmail");


        return "redirect:/login?verified";

    }

}