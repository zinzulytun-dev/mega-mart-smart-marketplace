package com.megamart.springboot.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import com.megamart.springboot.entity.EmailVerificationToken;
import com.megamart.springboot.entity.User;


public interface EmailVerificationTokenRepository 
        extends JpaRepository<EmailVerificationToken, Long> {


    Optional<EmailVerificationToken> findByToken(String token);



    Optional<EmailVerificationToken> findByUser(User user);



    @Transactional
    void deleteByUser(User user);

}