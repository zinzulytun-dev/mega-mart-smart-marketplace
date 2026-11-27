package com.megamart.springboot.entity;


import jakarta.persistence.*;
import java.time.LocalDateTime;


@Entity
@Table(name="PRODUCT_IMAGES")
public class ProductImage {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="IMAGE_ID")
    private Long imageId;



    @ManyToOne
    @JoinColumn(
        name="PRODUCT_ID",
        nullable=false
    )
    private Product product;



    @Column(name="IMAGE_URL", nullable=false)
    private String imageUrl;



    @Column(name="CREATED_AT")
    private LocalDateTime createdAt;



    @PrePersist
    public void prePersist(){

        createdAt = LocalDateTime.now();

    }



    public ProductImage(){

    }



    public Long getImageId() {
        return imageId;
    }


    public void setImageId(Long imageId) {
        this.imageId = imageId;
    }


    public Product getProduct() {
        return product;
    }


    public void setProduct(Product product) {
        this.product = product;
    }


    public String getImageUrl() {
        return imageUrl;
    }


    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }


    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

}