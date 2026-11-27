package com.megamart.springboot.controller;

import com.megamart.springboot.entity.Notification;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.service.NotificationService;
import com.megamart.springboot.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationController(
            NotificationService notificationService,
            UserRepository userRepository
    ) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }


    // ==========================================
    // NOTIFICATION PAGE
    // ==========================================

    @GetMapping
    public String notifications(
            Authentication authentication,
            Model model
    ) {

        User user =
                userRepository
                        .findByEmail(authentication.getName())
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        List<Notification> notifications =
                notificationService
                        .getUserNotifications(user);


        model.addAttribute(
                "notifications",
                notifications
        );


        return "notifications";
    }


    // ==========================================
    // MARK AS READ
    // ==========================================

    @PostMapping("/read/{id}")
    public String markAsRead(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {

        User user =
                userRepository
                        .findByEmail(authentication.getName())
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        /*
         * The service currently checks ownership
         * when hiding. For marking read, we can
         * simply use the service method.
         */

        notificationService.markAsRead(id);

        return "redirect:/notifications";
    }


    // ==========================================
    // HIDE NOTIFICATION
    // ==========================================

    @PostMapping("/hide/{id}")
    public String hideNotification(
            @PathVariable("id") Long id,
            Authentication authentication
    ) {

        User user =
                userRepository
                        .findByEmail(authentication.getName())
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "User not found"
                                )
                        );


        notificationService.hideNotification(
                id,
                user
        );


        return "redirect:/notifications";
    }
}