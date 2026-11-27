package com.megamart.springboot.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "EMAIL_VERIFICATION_TOKEN")
public class EmailVerificationToken {

    public enum TokenPurpose {
        EMAIL_VERIFICATION,
        PASSWORD_RESET
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Store 6 digit OTP here
    @Column(name = "TOKEN", nullable = false, unique = true)
    private String token;

    @OneToOne
    @JoinColumn(
        name = "USER_ID",
        nullable = false
    )
    private User user;

    @Column(
        name = "EXPIRY_DATE",
        nullable = false
    )
    private LocalDateTime expiryDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "PURPOSE")
    private TokenPurpose purpose;

    public EmailVerificationToken() {
    }

    public EmailVerificationToken(
            String token,
            User user,
            LocalDateTime expiryDate,
            TokenPurpose purpose) {

        this.token = token;
        this.user = user;
        this.expiryDate = expiryDate;
        this.purpose = purpose;
    }

    public Long getId() {
        return id;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDateTime expiryDate) {
        this.expiryDate = expiryDate;
    }

    public TokenPurpose getPurpose() {
        return purpose;
    }

    public void setPurpose(TokenPurpose purpose) {
        this.purpose = purpose;
    }
}