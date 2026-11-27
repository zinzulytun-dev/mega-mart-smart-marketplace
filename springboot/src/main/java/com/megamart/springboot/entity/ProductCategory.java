package com.megamart.springboot.entity;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "PRODUCT_CATEGORIES")
public class ProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CATEGORY_ID")
    private Long categoryId;


    @Column(name = "CATEGORY_NAME", nullable = false, unique = true)
    private String categoryName;


    @Column(name = "DESCRIPTION")
    private String description;


    @Column(name = "ACTIVE")
    private Integer active;


    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products;


    // Constructors

    public ProductCategory() {
    }


    public ProductCategory(String categoryName, String description, Integer active) {
        this.categoryName = categoryName;
        this.description = description;
        this.active = active;
    }


    // Getters and Setters

    public Long getCategoryId() {
        return categoryId;
    }


    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }


    public String getCategoryName() {
        return categoryName;
    }


    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }


    public String getDescription() {
        return description;
    }


    public void setDescription(String description) {
        this.description = description;
    }


    public Integer getActive() {
        return active;
    }


    public void setActive(Integer active) {
        this.active = active;
    }


    public List<Product> getProducts() {
        return products;
    }


    public void setProducts(List<Product> products) {
        this.products = products;
    }
}