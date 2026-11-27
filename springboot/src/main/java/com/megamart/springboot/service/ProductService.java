package com.megamart.springboot.service;

import com.megamart.springboot.entity.Product;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.CartItemRepository;
import com.megamart.springboot.repository.OrderItemRepository;
import com.megamart.springboot.repository.ProductRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;


    public ProductService(
            ProductRepository productRepository,
            CartItemRepository cartItemRepository,
            OrderItemRepository orderItemRepository) {

        this.productRepository = productRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }


    // =====================================================
    // SAVE PRODUCT
    // =====================================================

    public Product saveProduct(Product product) {

        // New products are active
        if (product.getDeleted() == null) {
            product.setDeleted(false);
        }

        return productRepository.save(product);
    }


    // =====================================================
    // GET ALL ACTIVE PRODUCTS
    // =====================================================

    public List<Product> getAllProducts() {

        return productRepository.findActiveProducts();
    }


    // =====================================================
    // GET PRODUCT BY ID
    // =====================================================

    public Product getProductById(Long id) {

        return productRepository.findById(id)
                .orElse(null);
    }


    // =====================================================
    // GET PRODUCTS BY CATEGORY
    // =====================================================

    public List<Product> getProductsByCategory(Long categoryId) {

        return productRepository.findActiveByCategory(categoryId);
    }


    // =====================================================
    // GET PRODUCTS BY STATUS
    // =====================================================

    public List<Product> getProductsByStatus(String status) {

        return productRepository.findActiveByStatus(status);
    }


    // =====================================================
    // SEARCH PRODUCTS
    // =====================================================

    public List<Product> searchProducts(String keyword) {

        if (keyword == null || keyword.isBlank()) {

            return getAllProducts();
        }

        return productRepository.searchActiveProducts(
                keyword.trim()
        );
    }


    // =====================================================
    // GET SELLER'S ACTIVE PRODUCTS
    // =====================================================

    public List<Product> getUserProducts(User user) {

        return productRepository.findActiveByUser(user);
    }


    // =====================================================
    // DELETE PRODUCT
    // =====================================================

    @Transactional
    public void deleteProduct(Long id) {

        Product product = productRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Product not found")
                );


        // -------------------------------------------------
        // Already deleted
        // -------------------------------------------------

        if (Boolean.TRUE.equals(product.getDeleted())) {
            return;
        }


        // -------------------------------------------------
        // Remove from customers' carts
        // -------------------------------------------------

        cartItemRepository.deleteByProduct(product);


        // -------------------------------------------------
        // SOFT DELETE
        // -------------------------------------------------
        //
        // Do NOT:
        //
        // productRepository.delete(product);
        //
        // Do NOT:
        //
        // product.setStatus("REMOVED");
        //
        // We keep the product in the database because
        // ORDER_ITEMS may still reference it.
        //
        // deleted = true means:
        //
        // User side  -> hidden
        // Admin side -> shown under Deleted
        //

        product.setDeleted(true);

        productRepository.save(product);
    }


 // =====================================================
 // ADMIN - ACTIVE PRODUCTS
 // =====================================================

 public List<Product> getActiveProducts() {

     return productRepository.findAdminActiveProducts();

 }


 // =====================================================
 // ADMIN - DELETED PRODUCTS
 // =====================================================

 public List<Product> getDeletedProducts() {

     return productRepository.findAdminDeletedProducts();

 }


 // =====================================================
 // ADMIN - ALL PRODUCTS
 // =====================================================

 public List<Product> getAllProductsAdmin() {

     return productRepository.findAllProductsForAdmin();

 }

    // =====================================================
    // CHECK ORDER HISTORY
    // =====================================================

    public boolean hasOrderHistory(Long productId) {

        return productRepository
                .countOrderItemsByProductId(productId) > 0;
    }


    // =====================================================
    // CHECK CART REFERENCES
    // =====================================================

    public boolean existsInCart(Long productId) {

        return productRepository
                .countCartItemsByProductId(productId) > 0;
    }
    
 // =====================================================
 // USER - UPDATE PRODUCT
 // =====================================================

 @Transactional
 public Product updateProduct(
         Long productId,
         Product updatedProduct,
         User user) {

     Product existingProduct =
             productRepository.findById(productId)
                     .orElseThrow(() ->
                             new RuntimeException("Product not found")
                     );

     // -------------------------------------------------
     // SECURITY CHECK
     // -------------------------------------------------

     if (existingProduct.getUser() == null ||
         !existingProduct.getUser()
                 .getId()
                 .equals(user.getId())) {

         throw new RuntimeException(
                 "You cannot update this product"
         );
     }

     // -------------------------------------------------
     // UPDATE PRODUCT INFORMATION
     // -------------------------------------------------

     existingProduct.setProductName(
             updatedProduct.getProductName()
     );

     existingProduct.setDescription(
             updatedProduct.getDescription()
     );

     existingProduct.setCategory(
             updatedProduct.getCategory()
     );

     existingProduct.setPrice(
             updatedProduct.getPrice()
     );

     existingProduct.setPackagingFee(
             updatedProduct.getPackagingFee()
     );

     existingProduct.setDeliveryFee(
             updatedProduct.getDeliveryFee()
     );

     existingProduct.setQuantity(
             updatedProduct.getQuantity()
     );

     existingProduct.setUnit(
             updatedProduct.getUnit()
     );

     existingProduct.setAvailableDate(
             updatedProduct.getAvailableDate()
     );

     existingProduct.setExpireDate(
             updatedProduct.getExpireDate()
     );

     existingProduct.setStatus(
             updatedProduct.getStatus()
     );

     existingProduct.setOrderStartTime(
             updatedProduct.getOrderStartTime()
     );

     existingProduct.setOrderEndTime(
             updatedProduct.getOrderEndTime()
     );

     existingProduct.setShopLocation(
             updatedProduct.getShopLocation()
     );

     existingProduct.setLatitude(
             updatedProduct.getLatitude()
     );

     existingProduct.setLongitude(
             updatedProduct.getLongitude()
     );


     return productRepository.save(existingProduct);
 }
}