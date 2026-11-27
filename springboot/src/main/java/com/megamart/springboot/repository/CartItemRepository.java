package com.megamart.springboot.repository;

import com.megamart.springboot.entity.Cart;
import com.megamart.springboot.entity.CartItem;
import com.megamart.springboot.entity.Product;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {


    CartItem findByCartAndProduct(Cart cart, Product product);
    List<CartItem> findByCart(Cart cart);
    CartItem findByCartItemId(Long cartItemId);
    void deleteByProduct(Product product);



}