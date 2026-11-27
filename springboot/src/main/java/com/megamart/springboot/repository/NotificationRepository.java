package com.megamart.springboot.repository;

import com.megamart.springboot.entity.Notification;
import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    // ==========================================
    // VISIBLE NOTIFICATIONS
    // ==========================================

    List<Notification>
    findByUserAndIsHiddenOrderByCreatedAtDesc(
            User user,
            Integer isHidden
    );


    // ==========================================
    // VISIBLE + UNREAD NOTIFICATIONS
    // ==========================================

    List<Notification>
    findByUserAndIsReadAndIsHiddenOrderByCreatedAtDesc(
            User user,
            Integer isRead,
            Integer isHidden
    );


    // ==========================================
    // UNREAD COUNT
    // ==========================================

    long countByUserAndIsReadAndIsHidden(
            User user,
            Integer isRead,
            Integer isHidden
    );


    // ==========================================
    // FIND ORDER NOTIFICATION
    // ==========================================

    Optional<Notification>
    findByUserAndOrderAndType(
            User user,
            Order order,
            String type
    );
}