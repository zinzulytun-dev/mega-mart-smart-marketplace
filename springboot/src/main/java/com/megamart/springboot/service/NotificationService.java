package com.megamart.springboot.service;

import com.megamart.springboot.entity.Notification;
import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.NotificationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(
            NotificationRepository notificationRepository
    ) {
        this.notificationRepository = notificationRepository;
    }


    // ==========================================
    // CREATE NOTIFICATION
    // ==========================================

    @Transactional
    public Notification createNotification(
            User user,
            Order order,
            String message,
            String type
    ) {

        Notification notification =
                new Notification();

        notification.setUser(user);
        notification.setOrder(order);
        notification.setMessage(message);
        notification.setType(type);

        // New notification = unread
        notification.setIsRead(0);

        // New notification = visible
        notification.setIsHidden(0);

        return notificationRepository.save(notification);
    }


    // ==========================================
    // GET VISIBLE NOTIFICATIONS
    // ==========================================

    public List<Notification> getUserNotifications(
            User user
    ) {

        return notificationRepository
                .findByUserAndIsHiddenOrderByCreatedAtDesc(
                        user,
                        0
                );
    }


    // ==========================================
    // GET VISIBLE + UNREAD NOTIFICATIONS
    // ==========================================

    public List<Notification> getUnreadNotifications(
            User user
    ) {

        return notificationRepository
                .findByUserAndIsReadAndIsHiddenOrderByCreatedAtDesc(
                        user,
                        0,
                        0
                );
    }


    // ==========================================
    // GET UNREAD COUNT
    // ==========================================

    public long getUnreadNotificationCount(
            User user
    ) {

        return notificationRepository
                .countByUserAndIsReadAndIsHidden(
                        user,
                        0,
                        0
                );
    }


    // ==========================================
    // MARK AS READ
    // ==========================================

    @Transactional
    public void markAsRead(
            Long notificationId
    ) {

        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Notification not found"
                                )
                        );

        notification.setIsRead(1);

        notificationRepository.save(notification);
    }


    // ==========================================
    // HIDE NOTIFICATION
    // ==========================================

    @Transactional
    public void hideNotification(
            Long notificationId,
            User user
    ) {

        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Notification not found"
                                )
                        );


        // Security check
        if (!notification.getUser()
                .getId()
                .equals(user.getId())) {

            throw new RuntimeException(
                    "You are not allowed to hide this notification"
            );
        }


        // Hide instead of deleting
        notification.setIsHidden(1);

        notificationRepository.save(notification);
    }


    // ==========================================
    // REMOVE ORDER REQUEST NOTIFICATION
    // ==========================================

    @Transactional
    public void removeOrderRequestNotification(
            User seller,
            Order order
    ) {

        notificationRepository
                .findByUserAndOrderAndType(
                        seller,
                        order,
                        "ORDER_REQUEST"
                )
                .ifPresent(notification -> {

                    // Hide instead of delete
                    notification.setIsHidden(1);

                    notificationRepository.save(notification);
                });
    }
}