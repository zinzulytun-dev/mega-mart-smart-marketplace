package com.megamart.springboot.repository;

import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.OrderItem;
import com.megamart.springboot.entity.Product;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface OrderItemRepository 
        extends JpaRepository<OrderItem, Long> {


    // Get items inside one order
    List<OrderItem> findByOrder(Order order);
    
    boolean existsByProduct(Product product);

}

