package com.megamart.springboot.controller;

import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.UserRepository;
import com.megamart.springboot.service.NotificationService;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import org.springframework.security.core.Authentication;

@ControllerAdvice
public class NotificationAdvice {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public NotificationAdvice(
            NotificationService notificationService,
            UserRepository userRepository
    ) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }


    @ModelAttribute("unreadNotificationCount")
    public long unreadNotificationCount(
            Authentication authentication
    ) {

        if (authentication == null ||
            !authentication.isAuthenticated()) {

            return 0;
        }


        User user =
                userRepository
                        .findByEmail(authentication.getName())
                        .orElse(null);


        if (user == null) {
            return 0;
        }


        return notificationService
                .getUnreadNotificationCount(user);
    }
}