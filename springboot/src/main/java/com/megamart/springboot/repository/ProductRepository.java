package com.megamart.springboot.repository;

import com.megamart.springboot.entity.Product;
import com.megamart.springboot.entity.User;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    // =====================================================
    // CATEGORY
    // =====================================================

    // Active products in a category
    // NULL is also treated as active for old products
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.category.categoryId = :categoryId
        AND (p.deleted = false OR p.deleted IS NULL)
    """)
    List<Product> findActiveByCategory(
            @Param("categoryId") Long categoryId
    );


    // =====================================================
    // USER PRODUCTS
    // =====================================================

    // All products belonging to a seller
    // Mainly useful for admin/internal operations
    List<Product> findByUser(User user);


    // Only active products belonging to a seller
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.user = :user
        AND (p.deleted = false OR p.deleted IS NULL)
        ORDER BY p.createdAt DESC
    """)
    List<Product> findActiveByUser(
            @Param("user") User user
    );


    // =====================================================
    // STATUS
    // =====================================================

    // Active products with a specific product status
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.status = :status
        AND (p.deleted = false OR p.deleted IS NULL)
        ORDER BY p.createdAt DESC
    """)
    List<Product> findActiveByStatus(
            @Param("status") String status
    );

 // =====================================================
 // HOME - LATEST 6 ACTIVE PRODUCTS BY STATUS
 // =====================================================

 @Query("""
     SELECT p
     FROM Product p
     WHERE p.status = :status
     AND (p.deleted = false OR p.deleted IS NULL)
     ORDER BY p.createdAt DESC
 """)
 List<Product> findTop6ActiveByStatus(
         @Param("status") String status
 );

    // =====================================================
    // USER SIDE - ACTIVE PRODUCTS
    // =====================================================

    // All active products
    // Old products with NULL deleted are also included
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.deleted = false OR p.deleted IS NULL
        ORDER BY p.createdAt DESC
    """)
    List<Product> findActiveProducts();


 // =====================================================
 // ADMIN - ACTIVE PRODUCTS
 // =====================================================

 @Query("""
     SELECT p
     FROM Product p
     WHERE p.deleted = false OR p.deleted IS NULL
     ORDER BY p.createdAt DESC
 """)
 List<Product> findAdminActiveProducts();


 // =====================================================
 // ADMIN - DELETED PRODUCTS
 // =====================================================

 @Query("""
     SELECT p
     FROM Product p
     WHERE p.deleted = true
     ORDER BY p.createdAt DESC
 """)
 List<Product> findAdminDeletedProducts();


 // =====================================================
 // ADMIN - ALL PRODUCTS
 // =====================================================

 @Query("""
     SELECT p
     FROM Product p
     ORDER BY p.createdAt DESC
 """)
 List<Product> findAllProductsForAdmin();


    // =====================================================
    // LATEST PRODUCTS
    // =====================================================

    // Latest 5 active products
    @Query("""
        SELECT p
        FROM Product p
        WHERE p.deleted = false OR p.deleted IS NULL
        ORDER BY p.createdAt DESC
    """)
    List<Product> findLatestActiveProducts();


    // =====================================================
    // LATEST 6 PRODUCTS
    // =====================================================

    @Query("""
        SELECT p
        FROM Product p
        WHERE p.deleted = false OR p.deleted IS NULL
        ORDER BY p.createdAt DESC
    """)
    List<Product> findTop6ActiveProducts();


    // =====================================================
    // SEARCH ACTIVE PRODUCTS
    // =====================================================

    // Search by:
    // 1. Product name
    // OR
    // 2. Seller full name
    //
    // Deleted products are excluded.
    // Old products with NULL deleted are still searchable.
    @Query("""
        SELECT p
        FROM Product p
        WHERE (p.deleted = false OR p.deleted IS NULL)
        AND (
            LOWER(p.productName)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR
            LOWER(p.user.fullName)
                LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        ORDER BY p.createdAt DESC
    """)
    List<Product> searchActiveProducts(
            @Param("keyword") String keyword
    );


    // =====================================================
    // TOP SELLING PRODUCT IDs
    // =====================================================

    @Query("""
        SELECT oi.product.productId
        FROM OrderItem oi
        JOIN oi.order o
        WHERE o.status = 'CONFIRMED'
        AND (oi.product.deleted = false OR oi.product.deleted IS NULL)
        GROUP BY oi.product.productId
        ORDER BY SUM(oi.quantity) DESC
    """)
    List<Long> findTopSellingProductIds();


    // =====================================================
    // PRODUCT REFERENCES
    // =====================================================

    // Check whether product has order history
    @Query("""
        SELECT COUNT(oi)
        FROM OrderItem oi
        WHERE oi.product.productId = :productId
    """)
    long countOrderItemsByProductId(
            @Param("productId") Long productId
    );


    // Check whether product exists in carts
    @Query("""
        SELECT COUNT(ci)
        FROM CartItem ci
        WHERE ci.product.productId = :productId
    """)
    long countCartItemsByProductId(
            @Param("productId") Long productId
    );

}