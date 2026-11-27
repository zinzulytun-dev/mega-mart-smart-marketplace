package com.megamart.springboot.service;

import com.megamart.springboot.entity.*;
import com.megamart.springboot.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;


@Service
public class CartService {


    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;


    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository
    ) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;

    }


    // =========================================================
    // ADD PRODUCT TO CART
    // =========================================================

    @Transactional
    public int addToCart(Long productId) {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null ||
                authentication.getName().equals("anonymousUser")) {

            throw new RuntimeException(
                    "User not authenticated"
            );

        }


        String email = authentication.getName();


        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                )
                        );


        Product product =
                productRepository.findById(productId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Product not found"
                                )
                        );


        Cart cart =
                cartRepository.findByUser(user)
                        .orElse(null);


        if (cart == null) {

            cart = new Cart();

            cart.setUser(user);

            cartRepository.saveAndFlush(cart);

        }


        CartItem item =
                cartItemRepository
                        .findByCartAndProduct(cart, product);


        if (item != null) {

            item.setQuantity(
                    item.getQuantity() + 1
            );

            cartItemRepository.saveAndFlush(item);

        } else {

            CartItem newItem =
                    new CartItem();

            newItem.setCart(cart);

            newItem.setProduct(product);

            newItem.setQuantity(1);

            newItem.setPrice(
                    product.getPrice()
            );

            cartItemRepository.saveAndFlush(newItem);

        }


        return getCartCount(cart);

    }


    // =========================================================
    // GET CART COUNT
    // =========================================================

    public int getCartCount(Cart cart) {

        if (cart == null) {

            return 0;

        }


        return cartItemRepository
                .findByCart(cart)
                .stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

    }


    // =========================================================
    // GET CURRENT USER CART
    // =========================================================

    @Transactional(readOnly = true)
    public Cart getUserCart() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null ||
                authentication.getName().equals("anonymousUser")) {

            return null;

        }


        String email = authentication.getName();


        User user =
                userRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                )
                        );


        return cartRepository.findByUser(user)
                .orElse(null);

    }


    // =========================================================
    // GET CURRENT USER CART COUNT
    // =========================================================

    @Transactional(readOnly = true)
    public int getCurrentUserCartCount() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null ||
                authentication.getName().equals("anonymousUser")) {

            return 0;

        }


        User user =
                userRepository
                        .findByEmail(authentication.getName())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                )
                        );


        Cart cart =
                cartRepository.findByUser(user)
                        .orElse(null);


        if (cart == null) {

            return 0;

        }


        return getCartCount(cart);

    }


    // =========================================================
    // GET CART SUBTOTAL
    // =========================================================

    public BigDecimal getSubtotal(Cart cart) {

        if (cart == null) {

            return BigDecimal.ZERO;

        }


        return cart.getCartItems()
                .stream()
                .map(item ->
                        item.getPrice()
                                .multiply(
                                        BigDecimal.valueOf(
                                                item.getQuantity()
                                        )
                                )
                )
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add
                );

    }


    // =========================================================
    // UPDATE CART ITEM QUANTITY
    // =========================================================

    @Transactional
    public CartItem updateQuantity(
            Long cartItemId,
            int change
    ) {

        // -----------------------------------------------------
        // GET CURRENT USER
        // -----------------------------------------------------

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null ||
                authentication.getName().equals("anonymousUser")) {

            throw new RuntimeException(
                    "User not authenticated"
            );

        }


        User user =
                userRepository
                        .findByEmail(authentication.getName())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "User not found"
                                )
                        );


        // -----------------------------------------------------
        // FIND USER CART
        // -----------------------------------------------------

        Cart cart =
                cartRepository.findByUser(user)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Cart not found"
                                )
                        );


        // -----------------------------------------------------
        // FIND CART ITEM
        // -----------------------------------------------------

        CartItem item =
                cartItemRepository
                        .findByCartItemId(cartItemId);


        if (item == null) {

            throw new RuntimeException(
                    "Cart item not found"
            );

        }


        // -----------------------------------------------------
        // SECURITY CHECK
        // -----------------------------------------------------

        if (item.getCart() == null ||
                item.getCart().getCartId() == null ||
                !item.getCart()
                        .getCartId()
                        .equals(cart.getCartId())) {

            throw new RuntimeException(
                    "You cannot modify this cart item"
            );

        }


        // -----------------------------------------------------
        // CALCULATE NEW QUANTITY
        // -----------------------------------------------------

        int currentQuantity =
                item.getQuantity();


        int newQuantity =
                currentQuantity + change;


        // -----------------------------------------------------
        // MINIMUM QUANTITY = 1
        // -----------------------------------------------------

        if (newQuantity < 1) {

            newQuantity = 1;

        }


        // -----------------------------------------------------
        // UPDATE QUANTITY
        // -----------------------------------------------------

        item.setQuantity(newQuantity);


        // -----------------------------------------------------
        // SAVE
        // -----------------------------------------------------

        CartItem savedItem =
                cartItemRepository.saveAndFlush(item);


        return savedItem;

    }


    // =========================================================
    // REMOVE CART ITEM
    // =========================================================

    @Transactional
    public void removeItem(
            Long cartItemId,
            User user
    ) {

        Cart cart =
                cartRepository.findByUser(user)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Cart not found"
                                )
                        );


        CartItem item =
                cart.getCartItems()
                        .stream()
                        .filter(cartItem ->
                                cartItem
                                        .getCartItemId()
                                        .equals(cartItemId))
                        .findFirst()
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Cart item not found"
                                )
                        );


        cart.getCartItems().remove(item);


        cartRepository.save(cart);

    }

}