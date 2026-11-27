package com.megamart.springboot.controller;


import com.megamart.springboot.entity.Product;
import com.megamart.springboot.entity.ProductCategory;
import com.megamart.springboot.entity.ProductImage;
import com.megamart.springboot.entity.User;

import com.megamart.springboot.service.ProductCategoryService;
import com.megamart.springboot.service.ProductService;

import com.megamart.springboot.repository.ProductImageRepository;
import com.megamart.springboot.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;


@Controller
@RequestMapping("/products")
public class ProductController {


    private final ProductService productService;

    private final ProductCategoryService categoryService;

    private final UserRepository userRepository;

    private final ProductImageRepository productImageRepository;


    public ProductController(
            ProductService productService,
            ProductCategoryService categoryService,
            UserRepository userRepository,
            ProductImageRepository productImageRepository) {

        this.productService = productService;
        this.categoryService = categoryService;
        this.userRepository = userRepository;
        this.productImageRepository = productImageRepository;
    }


    // =====================================================
    // SHOW PRODUCT POSTING FORM
    // =====================================================

    @GetMapping("/post")
    public String showPostForm(
            Model model,
            Authentication authentication) {


        Product product = new Product();


        List<ProductCategory> categories =
                categoryService.getAllCategories();


        model.addAttribute(
                "product",
                product
        );


        model.addAttribute(
                "categories",
                categories
        );


        User user = userRepository
                .findByEmail(authentication.getName())
                .orElse(null);


        model.addAttribute(
                "user",
                user
        );


        return "post-product";
    }


    // =====================================================
    // SAVE PRODUCT
    // =====================================================

    @PostMapping("/save")
    public String saveProduct(
            @ModelAttribute("product") Product product,
            @RequestParam("image") MultipartFile image,
            Authentication authentication
    ) throws IOException {


        // -------------------------------------------------
        // Get logged-in user
        // -------------------------------------------------

        String email =
                authentication.getName();


        User user = userRepository
                .findByEmail(email)
                .orElseThrow();


        product.setUser(user);


        // -------------------------------------------------
        // Make sure new product is active
        // -------------------------------------------------

        product.setDeleted(false);


        // -------------------------------------------------
        // Save product
        // -------------------------------------------------

        Product savedProduct =
                productService.saveProduct(product);


        // -------------------------------------------------
        // Save image
        // -------------------------------------------------

        if (!image.isEmpty()) {


            String fileName =
                    System.currentTimeMillis()
                    + "_"
                    + image.getOriginalFilename();


            Path uploadPath =
                    Paths.get("uploads/products");


            if (!Files.exists(uploadPath)) {

                Files.createDirectories(uploadPath);
            }


            Files.copy(
                    image.getInputStream(),
                    uploadPath.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING
            );


            ProductImage productImage =
                    new ProductImage();


            productImage.setProduct(
                    savedProduct
            );


            productImage.setImageUrl(
                    "/uploads/products/" + fileName
            );


            productImageRepository.save(
                    productImage
            );
        }


        return "redirect:/products?success=true";
    }


    // =====================================================
    // USER PRODUCT FEED
    // =====================================================

    @GetMapping
    public String productFeed(
            @RequestParam(required = false) String success,
            Model model) {


        List<Product> products =
                productService.getAllProducts();


        model.addAttribute(
                "products",
                products
        );


        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );


        return "products";
    }


    // =====================================================
    // PRODUCTS BY CATEGORY
    // =====================================================

    @GetMapping("/category/{id}")
    public String productsByCategory(
            @PathVariable Long id,
            Model model) {


        List<Product> products =
                productService.getProductsByCategory(id);


        model.addAttribute(
                "products",
                products
        );


        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );


        return "products";
    }


    // =====================================================
    // PRODUCTS BY STATUS
    // =====================================================

    @GetMapping("/status/{status}")
    public String productsByStatus(
            @PathVariable String status,
            Model model) {


        List<Product> products =
                productService.getProductsByStatus(status);


        model.addAttribute(
                "products",
                products
        );


        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );


        return "products";
    }


    // =====================================================
    // PRODUCT LOCATION
    // =====================================================

    @GetMapping("/location/{id}")
    public String showLocation(
            @PathVariable Long id,
            Model model) {


        Product product =
                productService.getProductById(id);


        if (product == null) {

            return "redirect:/products";
        }


        // Don't show deleted products to normal users
        if (Boolean.TRUE.equals(product.getDeleted())) {

            return "redirect:/products";
        }


        model.addAttribute(
                "product",
                product
        );


        return "product-location";
    }


    // =====================================================
    // SEARCH PRODUCTS
    // =====================================================

    @GetMapping("/search")
    public String searchProducts(
            @RequestParam("keyword") String keyword,
            Model model) {


        List<Product> products;


        if (keyword == null ||
            keyword.isBlank()) {


            products =
                    productService.getAllProducts();


        } else {


            products =
                    productService.searchProducts(
                            keyword
                    );
        }


        model.addAttribute(
                "products",
                products
        );


        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );


        model.addAttribute(
                "searchKeyword",
                keyword
        );


        return "products";
    }


    // =====================================================
    // SELLER DELETE PRODUCT
    // =====================================================

    @PostMapping("/delete/{id}")
    public String deleteProduct(
            @PathVariable Long id,
            Authentication authentication) {


        Product product =
                productService.getProductById(id);


        if (product == null) {

            return "redirect:/profile";
        }


        // -------------------------------------------------
        // Security:
        // Only the owner can delete their product
        // -------------------------------------------------

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow();


        if (!product.getUser().getId()
                .equals(user.getId())) {

            return "redirect:/profile";
        }


        productService.deleteProduct(id);


        return "redirect:/profile";
    }
    
 // =====================================================
 // VIEW PRODUCT
 // =====================================================

 @GetMapping("/{id}")
 public String viewProduct(
         @PathVariable Long id,
         Model model) {

     Product product =
             productService.getProductById(id);

     if (product == null ||
         Boolean.TRUE.equals(product.getDeleted())) {

         return "redirect:/products";
     }

     model.addAttribute(
             "product",
             product
     );

     return "product-view";
 }
 
//=====================================================
//USER - SHOW EDIT PRODUCT FORM
//=====================================================

@GetMapping("/edit/{id}")
public String editProduct(
      @PathVariable Long id,
      Model model,
      Authentication authentication) {

  // -------------------------------------------------
  // Get logged-in user
  // -------------------------------------------------

  User user = userRepository
          .findByEmail(authentication.getName())
          .orElseThrow(() ->
                  new RuntimeException("User not found")
          );

  // -------------------------------------------------
  // Get product
  // -------------------------------------------------

  Product product =
          productService.getProductById(id);

  if (product == null ||
      Boolean.TRUE.equals(product.getDeleted())) {

      return "redirect:/profile";
  }

  // -------------------------------------------------
  // SECURITY:
  // Only product owner can edit
  // -------------------------------------------------

  if (product.getUser() == null ||
      !product.getUser()
              .getId()
              .equals(user.getId())) {

      return "redirect:/profile";
  }

  // -------------------------------------------------
  // Categories
  // -------------------------------------------------

  model.addAttribute(
          "categories",
          categoryService.getAllCategories()
  );

  model.addAttribute(
          "product",
          product
  );

  return "edit-product";
}


//=====================================================
//USER - UPDATE PRODUCT
//=====================================================

@PostMapping("/update/{id}")
public String updateProduct(
      @PathVariable Long id,
      @ModelAttribute("product") Product updatedProduct,
      @RequestParam(value = "image", required = false)
      MultipartFile image,
      Authentication authentication) throws IOException {

  // -------------------------------------------------
  // Get logged-in user
  // -------------------------------------------------

  User user = userRepository
          .findByEmail(authentication.getName())
          .orElseThrow(() ->
                  new RuntimeException("User not found")
          );

  // -------------------------------------------------
  // Get existing product
  // -------------------------------------------------

  Product existingProduct =
          productService.getProductById(id);

  if (existingProduct == null ||
      Boolean.TRUE.equals(existingProduct.getDeleted())) {

      return "redirect:/profile";
  }

  // -------------------------------------------------
  // SECURITY:
  // Only owner can update
  // -------------------------------------------------

  if (existingProduct.getUser() == null ||
      !existingProduct.getUser()
              .getId()
              .equals(user.getId())) {

      return "redirect:/profile";
  }

  // -------------------------------------------------
  // UPDATE PRODUCT
  // -------------------------------------------------

  Product savedProduct =
          productService.updateProduct(
                  id,
                  updatedProduct,
                  user
          );

  // -------------------------------------------------
  // UPDATE IMAGE
  // -------------------------------------------------
  //
  // If user selected a new image:
  // save it as a new ProductImage.
  //
  // If no new image:
  // keep the existing image.
  // -------------------------------------------------

  if (image != null && !image.isEmpty()) {

      String fileName =
              System.currentTimeMillis()
              + "_"
              + image.getOriginalFilename();

      Path uploadPath =
              Paths.get("uploads/products");

      if (!Files.exists(uploadPath)) {
          Files.createDirectories(uploadPath);
      }

      Files.copy(
              image.getInputStream(),
              uploadPath.resolve(fileName),
              StandardCopyOption.REPLACE_EXISTING
      );

      ProductImage productImage =
              new ProductImage();

      productImage.setProduct(savedProduct);

      productImage.setImageUrl(
              "/uploads/products/" + fileName
      );

      productImageRepository.save(productImage);
  }

  return "redirect:/profile";
}
}