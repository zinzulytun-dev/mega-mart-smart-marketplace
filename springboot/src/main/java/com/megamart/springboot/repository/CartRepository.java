package com.megamart.springboot.repository;

import com.megamart.springboot.entity.Cart;
import com.megamart.springboot.entity.User;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {


	  Optional<Cart> findByUser(User user);
    


}