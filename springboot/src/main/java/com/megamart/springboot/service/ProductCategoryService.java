package com.megamart.springboot.service;


import com.megamart.springboot.entity.ProductCategory;
import com.megamart.springboot.repository.ProductCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ProductCategoryService {


    private final ProductCategoryRepository categoryRepository;


    public ProductCategoryService(ProductCategoryRepository categoryRepository) {

        this.categoryRepository = categoryRepository;

    }


    // Get all categories
    public List<ProductCategory> getAllCategories(){

        return categoryRepository.findAll();

    }


    // Save category
    public ProductCategory saveCategory(ProductCategory category){

        return categoryRepository.save(category);

    }


    // Find category
    public ProductCategory getCategoryById(Long id){

        return categoryRepository.findById(id)
                .orElse(null);

    }

}