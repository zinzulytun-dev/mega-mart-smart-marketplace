package com.megamart.springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;


@Entity
@Table(name = "CART_ITEMS")
public class CartItem {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CART_ITEM_ID")
    private Long cartItemId;



    // Many items belong to one cart
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CART_ID", nullable = false)
    private Cart cart;



    // Many cart items can reference one product
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PRODUCT_ID", nullable = false)
    private Product product;



    @Column(name = "QUANTITY", nullable = false)
    private Integer quantity;



    // Save product price when added
    @Column(name = "PRICE", nullable = false)
    private BigDecimal price;



    @Column(name = "ADDED_AT")
    private LocalDateTime addedAt;



    @PrePersist
    public void prePersist() {
        addedAt = LocalDateTime.now();
    }



    // Constructor

    public CartItem() {

    }



    // Getters and Setters

    public Long getCartItemId() {
        return cartItemId;
    }


    public void setCartItemId(Long cartItemId) {
        this.cartItemId = cartItemId;
    }


    public Cart getCart() {
        return cart;
    }


    public void setCart(Cart cart) {
        this.cart = cart;
    }


    public Product getProduct() {
        return product;
    }


    public void setProduct(Product product) {
        this.product = product;
    }


    public Integer getQuantity() {
        return quantity;
    }


    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }


    public BigDecimal getPrice() {
        return price;
    }


    public void setPrice(BigDecimal price) {
        this.price = price;
    }


    public LocalDateTime getAddedAt() {
        return addedAt;
    }


    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
    public BigDecimal getTotalPrice() {
        if (price == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return price.multiply(BigDecimal.valueOf(quantity));
    }

}