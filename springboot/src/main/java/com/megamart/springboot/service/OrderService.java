package com.megamart.springboot.service;

import com.megamart.springboot.entity.*;
import com.megamart.springboot.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final NotificationService notificationService;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            NotificationService notificationService
    ) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.notificationService = notificationService;
    }

    @Transactional
    public Order createOrder(
            User user,
            String address,
            String phone,
            String fulfillmentMethod
    ) {

        // ==============================
        // 1. FIND USER CART
        // ==============================

        Cart cart =
                cartRepository.findByUser(user)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Please choose at least one item before confirming your order."
                                )
                        );


        // ==============================
        // 2. CHECK CART
        // ==============================

        if (cart.getCartItems().isEmpty()) {

            throw new RuntimeException(
                    "Please choose at least one item before confirming your order."
            );
        }


        // ==============================
        // 3. CHECK CONTACT INFORMATION
        // ==============================

        if (phone == null || phone.isBlank()) {

            throw new RuntimeException(
                    "Please enter your phone number."
            );
        }


        if ("HOME_DELIVERY".equalsIgnoreCase(fulfillmentMethod)
                && (address == null || address.isBlank())) {

            throw new RuntimeException(
                    "Please enter your delivery address."
            );
        }


        // ==============================
        // 4. CHECK PRODUCT TYPES
        // ==============================

        boolean hasPreorder = false;
        boolean hasNormalProducts = false;


        for (CartItem cartItem : cart.getCartItems()) {

            Product product = cartItem.getProduct();

            String status = product.getStatus();


            if ("PRE_ORDER".equalsIgnoreCase(status)
                    || "PREORDER".equalsIgnoreCase(status)) {

                hasPreorder = true;

            }
            else if ("IN_STOCK".equalsIgnoreCase(status)
                    || "INSTOCK".equalsIgnoreCase(status)
                    || "DISCOUNT".equalsIgnoreCase(status)) {

                hasNormalProducts = true;
            }
        }


        // ==============================
        // 5. BLOCK MIXED ORDER
        // ==============================

        if (hasPreorder && hasNormalProducts) {

            throw new RuntimeException(
                    "Your cart contains both preorder and in-stock items. Please place separate orders for them."
            );
        }


        // ==============================
        // 6. CREATE ORDER
        // ==============================

        Order order = new Order();

        order.setUser(user);

        order.setCustomerName(
                user.getFullName()
        );

        order.setEmail(
                user.getEmail()
        );

        order.setPhone(phone);

        order.setDeliveryAddress(address);

        order.setFulfillmentMethod(
                fulfillmentMethod
        );


        // ==============================
        // 7. CALCULATE ORDER ITEMS
        // ==============================

        BigDecimal subtotal =
                BigDecimal.ZERO;


        // Store all sellers involved
        Set<User> productOwners =
                new HashSet<>();


        for (CartItem cartItem :
                cart.getCartItems()) {


            Product product =
                    cartItem.getProduct();


            // ------------------------------
            // Collect seller
            // ------------------------------

            productOwners.add(
                    product.getUser()
            );


            // ------------------------------
            // Create OrderItem
            // ------------------------------

            OrderItem item =
                    new OrderItem();


            item.setProduct(product);


            item.setProductName(
                    product.getProductName()
            );


            item.setSellerName(
                    product.getUser()
                            .getFullName()
            );


            item.setQuantity(
                    cartItem.getQuantity()
            );


            item.setUnitPrice(
                    cartItem.getPrice()
            );


            BigDecimal itemTotal =
                    cartItem.getTotalPrice();


            item.setTotalPrice(
                    itemTotal
            );


            // Connect OrderItem -> Order
            order.addOrderItem(item);


            // Add item total
            subtotal =
                    subtotal.add(itemTotal);
        }


        // ==============================
        // 8. ORDER MUST WAIT FOR SELLER
        // ==============================

        /*
         * IMPORTANT:
         *
         * Both PREORDER and normal products
         * require seller approval.
         *
         * Therefore we NEVER set CONFIRMED
         * here.
         */

        order.setStatus("PENDING");


        // ==============================
        // 9. FEES
        // ==============================

        BigDecimal deliveryFee =
                BigDecimal.valueOf(3500);


        BigDecimal packagingTax =
                BigDecimal.valueOf(500);


        order.setSubtotal(
                subtotal
        );


        order.setDeliveryFee(
                deliveryFee
        );


        order.setPackagingTax(
                packagingTax
        );


        order.setTotalAmount(
                subtotal
                        .add(deliveryFee)
                        .add(packagingTax)
        );


        // ==============================
        // 10. SAVE ORDER
        // ==============================

        Order savedOrder =
                orderRepository.save(order);


        // ==============================
        // 11. NOTIFY EACH SELLER
        // ==============================

        for (User owner :
                productOwners) {

            notificationService.createNotification(

                    owner,

                    savedOrder,

                    "New order request #"
                            + savedOrder.getOrderId()
                            + " has arrived.",

                    "ORDER_REQUEST"
            );
        }


        // ==============================
        // 12. CLEAR CART
        // ==============================

        cart.getCartItems().clear();

        cartRepository.save(cart);


        return savedOrder;
    }
    @Transactional
    public void confirmOrder(
            Long orderId,
            User productOwner,
            Integer waitingDays
    ) {

        // ==============================
        // 1. FIND ORDER
        // ==============================

        Order order =
                orderRepository
                        .findById(orderId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Order not found"
                                )
                        );


        // ==============================
        // 2. CHECK SELLER
        // ==============================

        boolean ownsProduct = false;

        boolean hasPreorder = false;


        for (OrderItem item :
                order.getOrderItems()) {


            Product product =
                    item.getProduct();


            // Check seller
            if (product.getUser()
                    .getId()
                    .equals(productOwner.getId())) {

                ownsProduct = true;
            }


            // Check preorder
            String status =
                    product.getStatus();


            if ("PRE_ORDER".equalsIgnoreCase(status)
                    || "PREORDER".equalsIgnoreCase(status)) {

                hasPreorder = true;
            }
        }


        // ==============================
        // 3. SELLER AUTHORIZATION
        // ==============================

        if (!ownsProduct) {

            throw new RuntimeException(
                    "You cannot confirm this order."
            );
        }


        // ==============================
        // 4. PREORDER WAITING TIME
        // ==============================

        if (hasPreorder) {

            if (waitingDays == null) {

                throw new RuntimeException(
                        "Please enter the preorder waiting time."
                );
            }


            if (waitingDays <= 0) {

                throw new RuntimeException(
                        "Waiting time must be greater than 0 days."
                );
            }


            /*
             * The seller manually decides
             * how many days the buyer must wait.
             *
             * We will use this value to calculate
             * the expected delivery date.
             */

            // This part will be connected to your
            // Order delivery-date field in the next step.
        }


        // ==============================
        // 5. CONFIRM ORDER
        // ==============================

        order.setStatus(
                "CONFIRMED"
        );


        orderRepository.save(order);


        // ==============================
        // 6. NOTIFY BUYER
        // ==============================

        User buyer =
                order.getUser();


        String message;


        if (hasPreorder) {

            message =
                    "Your preorder #" +
                    order.getOrderId() +
                    " has been approved by the seller.";

        }
        else {

            message =
                    "Your order #" +
                    order.getOrderId() +
                    " has been approved by the seller.";
        }


        notificationService.createNotification(

                buyer,

                order,

                message,

                "ORDER_CONFIRMED"
        );
    }
    
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUser_IdOrderByOrderDateDesc(userId);
    }
    public List<Order> getSaleHistoryByUserId(Long userId) {
        return orderRepository
                .findDistinctByOrderItems_Product_User_IdAndStatusOrderByOrderDateDesc(
                        userId,
                        "CONFIRMED"
                );
    }
    
  //=====================================================
 // ADMIN ORDER MANAGEMENT
 //=====================================================

 // Get all orders for admin
 public List<Order> getAllOrders() {
     return orderRepository.findAllByOrderByOrderDateDesc();
 }

 // Get orders by status for admin
 public List<Order> getOrdersByStatus(String status) {
     return orderRepository.findByStatusOrderByOrderDateDesc(status);
 }

 // Get one order with all items for admin
 @Transactional(readOnly = true)
 public Order getAdminOrderById(Long orderId) {

     return orderRepository
             .findAdminOrderWithItems(orderId)
             .orElseThrow(() ->
                     new RuntimeException("Order not found")
             );
 }
}