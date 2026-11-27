package com.megamart.springboot.controller;


import com.megamart.springboot.entity.Cart;
import com.megamart.springboot.entity.CartItem;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.CartRepository;
import com.megamart.springboot.repository.UserRepository;
import com.megamart.springboot.service.CartService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.Map;


@Controller
@RequestMapping("/cart")
public class CartController {


    private final CartService cartService;
    private final CartRepository cartRepository;

    private final UserRepository userRepository;


    public CartController(
            CartService cartService,
            CartRepository cartRepository,
            UserRepository userRepository
    ){

        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;

    }



    @PostMapping("/add")
    @ResponseBody
    public ResponseEntity<?> addToCart(
            @RequestBody Map<String, Long> request
    ){

        Long productId = request.get("productId");


        int cartCount = cartService.addToCart(productId);


        return ResponseEntity.ok(
                Map.of(
                        "message", "Added to cart",
                        "cartCount", cartCount
                )
        );

    }


    @GetMapping
    public String viewCart(Model model){


        Authentication authentication =
                SecurityContextHolder
                .getContext()
                .getAuthentication();



        User user =
            userRepository.findByEmail(authentication.getName())
            .orElseThrow();



        Cart cart = cartRepository.findByUser(user).orElse(null);

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal deliveryFee = BigDecimal.ZERO;
        BigDecimal packagingTax = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;

        if (cart != null && !cart.getCartItems().isEmpty()) {

            subtotal = cartService.getSubtotal(cart);

            deliveryFee = new BigDecimal("3500");

            packagingTax = new BigDecimal("500");

            total = subtotal
                    .add(deliveryFee)
                    .add(packagingTax);
        }



        model.addAttribute("cart", cart);

        model.addAttribute("subtotal", subtotal);

        model.addAttribute("deliveryFee", deliveryFee);

        model.addAttribute("packagingTax", packagingTax);

        model.addAttribute("total", total);



        return "cart";

    }
    @PostMapping("/update")
    @ResponseBody
    public ResponseEntity<?> updateQuantity(
            @RequestBody Map<String, Object> request) {

        try {

            Long cartItemId =
                    Long.valueOf(
                            request.get("cartItemId").toString()
                    );

            int change =
                    Integer.parseInt(
                            request.get("change").toString()
                    );


            CartItem item =
                    cartService.updateQuantity(
                            cartItemId,
                            change
                    );


            Cart cart =
                    item.getCart();


            BigDecimal subtotal =
                    cartService.getSubtotal(cart);


            BigDecimal deliveryFee =
                    new BigDecimal("3500");


            BigDecimal packagingTax =
                    new BigDecimal("500");


            BigDecimal total =
                    subtotal
                            .add(deliveryFee)
                            .add(packagingTax);


            int cartCount =
                    cartService.getCartCount(cart);


            return ResponseEntity.ok(
                    Map.of(
                            "quantity",
                            item.getQuantity(),

                            "itemTotal",
                            item.getTotalPrice(),

                            "subtotal",
                            subtotal,

                            "total",
                            total,

                            "cartCount",
                            cartCount
                    )
            );

        } catch (Exception e) {

            e.printStackTrace();

            return ResponseEntity
                    .badRequest()
                    .body(
                            Map.of(
                                    "error",
                                    e.getMessage() != null
                                            ? e.getMessage()
                                            : "Unable to update cart"
                            )
                    );

        }

    }
    
    @PostMapping("/remove")
    public String removeCartItem(
            @RequestParam("cartItemId") Long cartItemId,
            Authentication authentication) {

        User user = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        cartService.removeItem(cartItemId, user);

        return "redirect:/cart";
    }
    @GetMapping("/count")
    @ResponseBody
    public int getCartCount(){

        return cartService.getCurrentUserCartCount();

    }
}