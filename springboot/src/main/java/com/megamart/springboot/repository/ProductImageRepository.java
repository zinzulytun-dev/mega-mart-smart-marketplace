package com.megamart.springboot.repository;


import com.megamart.springboot.entity.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface ProductImageRepository 
        extends JpaRepository<ProductImage, Long> {

}