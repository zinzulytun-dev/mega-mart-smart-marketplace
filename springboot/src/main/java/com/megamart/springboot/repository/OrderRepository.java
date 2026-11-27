package com.megamart.springboot.repository;

import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {


    // Get all orders of a customer
    List<Order> findByUser(User user);


    // Latest orders first
    List<Order> findByUserOrderByOrderDateDesc(User user);
    
    @Query("""
    	    SELECT DISTINCT o
    	    FROM Order o
    	    JOIN FETCH o.orderItems oi
    	    JOIN FETCH oi.product p
    	    WHERE o.orderId = :orderId
    	""")
    	Optional<Order> findOrderWithItems(@Param("orderId") Long orderId);
    
 // Count orders excluding a specific status
    long countByUser(User user);

 // Calculate total expense excluding cancelled orders
    long countByUserAndStatusNot(User user, String status);

    @Query("""
        SELECT COALESCE(SUM(o.totalAmount), 0)
        FROM Order o
        WHERE o.user = :user
        AND o.status <> 'CANCELLED'
    """)
    BigDecimal getTotalExpense(@Param("user") User user);
    
    @Query("""
        SELECT COALESCE(SUM(o.totalAmount), 0)
        FROM Order o
        WHERE o.user = :user
        AND o.status <> 'CANCELLED'
        AND o.orderDate >= :startDate
        AND o.orderDate < :endDate
    """)
    BigDecimal getMonthlyExpense(
            @Param("user") User user,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
 // Get user's recent orders
 List<Order> findTop5ByUserOrderByOrderDateDesc(User user);


 // Get monthly expense grouped by product category
 @Query("""
     SELECT c.categoryName, COALESCE(SUM(oi.totalPrice), 0)
     FROM Order o
     JOIN o.orderItems oi
     JOIN oi.product p
     JOIN p.category c
     WHERE o.user = :user
     AND o.status <> 'CANCELLED'
     AND o.orderDate >= :startDate
     AND o.orderDate < :endDate
     GROUP BY c.categoryName
     ORDER BY SUM(oi.totalPrice) DESC
 """)
 List<Object[]> getMonthlyExpenseByCategory(
         @Param("user") User user,
         @Param("startDate") LocalDateTime startDate,
         @Param("endDate") LocalDateTime endDate
 );
 List<Order> findByUser_IdOrderByOrderDateDesc(Long userId);
 List<Order> findDistinctByOrderItems_Product_User_IdAndStatusOrderByOrderDateDesc(
	        Long userId,
	        String status
	);
 
//=====================================================
//ADMIN DASHBOARD
//=====================================================

 // Get Confirmed Order
 @Query("""
		    SELECT o
		    FROM Order o
		    WHERE o.status = 'CONFIRMED'
		    ORDER BY o.orderDate ASC
		""")
		List<Order> findConfirmedOrdersForDashboard();
 //Get total sale by Category
 @Query("""
		    SELECT c.categoryName, COALESCE(SUM(oi.totalPrice), 0)
		    FROM Order o
		    JOIN o.orderItems oi
		    JOIN oi.product p
		    JOIN p.category c
		    WHERE o.status = 'CONFIRMED'
		    GROUP BY c.categoryName
		    ORDER BY SUM(oi.totalPrice) DESC
		""")
		List<Object[]> getSalesByCategoryForDashboard();
		
		//=====================================================
		// ADMIN ORDER MANAGEMENT
		//=====================================================

		// Get all orders - newest first
		List<Order> findAllByOrderByOrderDateDesc();

		// Get orders by status - newest first
		List<Order> findByStatusOrderByOrderDateDesc(String status);

		// Get one order with its items
		@Query("""
		    SELECT DISTINCT o
		    FROM Order o
		    LEFT JOIN FETCH o.orderItems oi
		    LEFT JOIN FETCH oi.product p
		    WHERE o.orderId = :orderId
		""")
		Optional<Order> findAdminOrderWithItems(@Param("orderId") Long orderId);
}