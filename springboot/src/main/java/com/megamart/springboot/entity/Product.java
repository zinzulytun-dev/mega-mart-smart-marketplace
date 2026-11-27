package com.megamart.springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Entity
@Table(name = "PRODUCTS")
public class Product {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PRODUCT_ID")
    private Long productId;

	/* relationship of user and product */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "CATEGORY_ID", nullable = false)
    private ProductCategory category;


    @OneToMany(
    	    mappedBy = "product",
    	    cascade = CascadeType.ALL,
    	    orphanRemoval = true,
    	    fetch = FetchType.EAGER
    	)
    private List<ProductImage> images = new ArrayList<>();
    
    @Column(name = "PRODUCT_NAME", nullable = false)
    private String productName;

    @OneToMany(mappedBy = "product")
    private List<CartItem> cartItems = new ArrayList<>();
    
    @Lob
    @Column(name = "DESCRIPTION")
    private String description;


    @Column(name = "PRICE", nullable = false)
    private BigDecimal price;

    @Column(name = "PACKAGING_FEE", nullable = false)
    private BigDecimal packagingFee = BigDecimal.ZERO;

    @Column(name = "DELIVERY_FEE", nullable = false)
    private BigDecimal deliveryFee = BigDecimal.ZERO;

    @Column(name = "QUANTITY", nullable = false)
    private Integer quantity;


    @Column(name = "UNIT", nullable = false)
    private String unit;


    @Column(name = "AVAILABLE_DATE")
    private LocalDate availableDate;


    @Column(name = "EXPIRE_DATE")
    private LocalDate expireDate;


    @Column(name = "STATUS", nullable = false)
    private String status;


    @Column(name = "CREATED_AT")
    private LocalDateTime createdAt;

    @Column(name = "ORDER_START_TIME")
    private String orderStartTime;


    @Column(name = "ORDER_END_TIME")
    private String orderEndTime;


    @Column(name = "SHOP_LOCATION")
    private String shopLocation;


    @Column(name = "LATITUDE")
    private BigDecimal latitude;


    @Column(name = "LONGITUDE")
    private BigDecimal longitude;
    
    @Column(name = "DELETED")
    private Boolean deleted = false;
    
    @PrePersist
    public void prePersist() {

        createdAt = LocalDateTime.now();

        if (status == null || status.isBlank()) {
            status = "IN_STOCK";
        }

        if (deleted == null) {
            deleted = false;
        }

        if (packagingFee == null) {
            packagingFee = BigDecimal.ZERO;
        }

        if (deliveryFee == null) {
            deliveryFee = BigDecimal.ZERO;
        }
    }

    // Constructors

    public Product() {
    }


    // Getters and Setters

    public Long getProductId() {
        return productId;
    }


    public void setProductId(Long productId) {
        this.productId = productId;
    }


    public User getUser() {
        return user;
    }


    public void setUser(User user) {
        this.user = user;
    }


    public ProductCategory getCategory() {
        return category;
    }


    public void setCategory(ProductCategory category) {
        this.category = category;
    }


    public String getProductName() {
        return productName;
    }


    public void setProductName(String productName) {
        this.productName = productName;
    }


    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }


    public BigDecimal getPrice() {
        return price;
    }


    public void setPrice(BigDecimal price) {
        this.price = price;
    }


    public Integer getQuantity() {
        return quantity;
    }


    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }


    public String getUnit() {
        return unit;
    }


    public void setUnit(String unit) {
        this.unit = unit;
    }


    public LocalDate getAvailableDate() {
        return availableDate;
    }


    public void setAvailableDate(LocalDate availableDate) {
        this.availableDate = availableDate;
    }


    public LocalDate getExpireDate() {
        return expireDate;
    }


    public void setExpireDate(LocalDate expireDate) {
        this.expireDate = expireDate;
    }


    public String getStatus() {
        return status;
    }


    public void setStatus(String status) {
        this.status = status;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    public String getOrderStartTime() {
        return orderStartTime;
    }


    public void setOrderStartTime(String orderStartTime) {
        this.orderStartTime = orderStartTime;
    }


    public String getOrderEndTime() {
        return orderEndTime;
    }


    public void setOrderEndTime(String orderEndTime) {
        this.orderEndTime = orderEndTime;
    }


    public String getShopLocation() {
        return shopLocation;
    }


    public void setShopLocation(String shopLocation) {
        this.shopLocation = shopLocation;
    }


    public BigDecimal getLatitude() {
        return latitude;
    }


    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }


    public BigDecimal getLongitude() {
        return longitude;
    }


    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }
    
    public List<ProductImage> getImages() {
        return images;
    }


    public void setImages(List<ProductImage> images) {
        this.images = images;
    }
    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
    public BigDecimal getPackagingFee() {
        return packagingFee;
    }

    public void setPackagingFee(BigDecimal packagingFee) {
        this.packagingFee = packagingFee;
    }

    public BigDecimal getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }    
}