package com.megamart.springboot.controller;

import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.OrderItem;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.service.NotificationService;
import com.megamart.springboot.service.OrderService;

import jakarta.transaction.Transactional;

import com.megamart.springboot.repository.UserRepository;
import com.megamart.springboot.repository.OrderRepository;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import org.openpdf.text.Document;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Font;
import org.openpdf.text.Element;
import org.openpdf.text.Phrase;

import org.openpdf.text.pdf.PdfWriter;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfPCell;
@Controller
@RequestMapping("/orders")
public class OrderController {


    private final OrderService orderService;

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;
    



    public OrderController(
            OrderService orderService,
            OrderRepository orderRepository,
            UserRepository userRepository,
            NotificationService notificationService
    ){

        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;

    }

//Order Creation
    @PostMapping("/create")
    public String createOrder(

            Authentication authentication,

            @RequestParam("address") String address,

            @RequestParam("phone") String phone,

            @RequestParam("fulfillmentMethod") String fulfillmentMethod,

            RedirectAttributes redirectAttributes

    ) {

        System.out.println("========== CREATE ORDER ==========");

        try {

            // ==============================
            // CHECK AUTHENTICATION
            // ==============================

            System.out.println("Authentication = " + authentication);

            if (authentication == null) {

                System.out.println("ERROR: Authentication is NULL");

                redirectAttributes.addFlashAttribute(
                        "orderError",
                        "You must be logged in to place an order."
                );

                return "redirect:/cart";
            }

            System.out.println(
                    "Authenticated = "
                            + authentication.isAuthenticated()
            );

            System.out.println(
                    "Username = "
                            + authentication.getName()
            );


            // ==============================
            // GET USER
            // ==============================

            String email = authentication.getName();

            System.out.println(
                    "EMAIL = "
                            + email
            );

            User user =
                    userRepository.findByEmail(email)
                            .orElseThrow(() ->
                                    new RuntimeException(
                                            "User not found"
                                    )
                            );

            System.out.println(
                    "USER FOUND = "
                            + user.getId()
            );


            // ==============================
            // CREATE ORDER
            // ==============================

            orderService.createOrder(
                    user,
                    address,
                    phone,
                    fulfillmentMethod
            );

            System.out.println(
                    "ORDER CREATED SUCCESSFULLY"
            );


            // ==============================
            // RETURN TO CART
            // ==============================

            return "redirect:/cart";


        } catch (RuntimeException e) {

            System.out.println(
                    "========== CREATE ORDER ERROR =========="
            );

            e.printStackTrace();

            redirectAttributes.addFlashAttribute(
                    "orderError",
                    e.getMessage()
            );

            return "redirect:/cart";
        }
    }
    
    @PostMapping("/confirm/{orderId}")
    @Transactional
    public String confirmOrder(
            @PathVariable Long orderId,
            @RequestParam(value = "deliveryDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate deliveryDate,

            @RequestParam(value = "preorderWaitingDays", required = false)
            Integer preorderWaitingDays,

            Authentication authentication
    ) {

        // ==============================
        // GET LOGGED-IN SELLER
        // ==============================

        User seller = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );


        // ==============================
        // FIND ORDER
        // ==============================

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );


        // ==============================
        // CHECK SELLER OWNS PRODUCT
        // ==============================

        boolean ownsProduct = false;

        for (OrderItem item : order.getOrderItems()) {

            if (item.getProduct()
                    .getUser()
                    .getId()
                    .equals(seller.getId())) {

                ownsProduct = true;
                break;
            }
        }


        if (!ownsProduct) {

            throw new RuntimeException(
                    "You cannot confirm this order"
            );
        }


        // ==============================
        // CHECK CURRENT STATUS
        // ==============================

        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {

            throw new RuntimeException(
                    "Cancelled order cannot be confirmed"
            );
        }


        if ("CONFIRMED".equalsIgnoreCase(order.getStatus())) {

            return "redirect:/orders/seller/" + orderId;
        }


        // ==============================
        // CHECK WHETHER ORDER HAS PREORDER
        // ==============================

        boolean hasPreorder = false;

        for (OrderItem item : order.getOrderItems()) {

            if ("PREORDER".equalsIgnoreCase(
                    item.getProduct().getStatus())) {

                hasPreorder = true;
                break;
            }
        }


        // ==============================
        // PREORDER VALIDATION
        // ==============================

        if (hasPreorder) {

            if (preorderWaitingDays == null) {

                throw new RuntimeException(
                        "Preorder waiting days are required"
                );
            }

            if (preorderWaitingDays <= 0) {

                throw new RuntimeException(
                        "Preorder waiting days must be greater than 0"
                );
            }

            order.setPreorderWaitingDays(
                    preorderWaitingDays
            );

        } else {

            // Normal order does not need preorder waiting time

            order.setPreorderWaitingDays(null);
        }


        // ==============================
        // DELIVERY DATE
        // ==============================

        if (deliveryDate == null) {

            throw new RuntimeException(
                    "Delivery date is required"
            );
        }

        order.setDeliveryDate(deliveryDate);


        // ==============================
        // CONFIRM ORDER
        // ==============================

        order.setStatus("CONFIRMED");

        orderRepository.save(order);


        // ==============================
        // REMOVE SELLER REQUEST NOTIFICATION
        // ==============================

        notificationService.removeOrderRequestNotification(
                seller,
                order
        );


        // ==============================
        // SEND NOTIFICATION TO BUYER
        // ==============================

        notificationService.createNotification(
                order.getUser(),
                order,
                "Your order #" + order.getOrderId()
                        + " has been confirmed by the seller. "
                        + "Expected delivery date: "
                        + deliveryDate + ".",
                "ORDER_CONFIRMED"
        );


        return "redirect:/orders/seller/" + orderId;
    }
    @PostMapping("/cancel/{orderId}")
    @Transactional
    public String cancelOrder(
            @PathVariable Long orderId,
            Authentication authentication
    ) {

        // ==============================
        // GET LOGGED-IN SELLER
        // ==============================

        User seller = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );


        // ==============================
        // FIND ORDER
        // ==============================

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );


        // ==============================
        // CHECK SELLER OWNS PRODUCT
        // ==============================

        boolean ownsProduct = false;


        for (OrderItem item : order.getOrderItems()) {

            if (item.getProduct()
                    .getUser()
                    .getId()
                    .equals(seller.getId())) {

                ownsProduct = true;
                break;
            }
        }


        if (!ownsProduct) {

            throw new RuntimeException(
                    "You cannot cancel this order"
            );
        }


        // ==============================
        // CHECK CURRENT STATUS
        // ==============================

        if ("CONFIRMED".equalsIgnoreCase(order.getStatus())) {

            throw new RuntimeException(
                    "Confirmed order cannot be cancelled"
            );
        }


        if ("CANCELLED".equalsIgnoreCase(order.getStatus())) {

            return "redirect:/orders/seller/" + orderId;
        }


        // ==============================
        // CANCEL ORDER
        // ==============================

        order.setStatus("CANCELLED");

        orderRepository.save(order);


        // ==============================
        // REMOVE SELLER REQUEST NOTIFICATION
        // ==============================

        notificationService.removeOrderRequestNotification(
                seller,
                order
        );


        // ==============================
        // NOTIFY BUYER
        // ==============================

        notificationService.createNotification(

                order.getUser(),

                order,

                "We're sorry, but your order #"
                        + order.getOrderId()
                        + " has been cancelled by the seller. "
                        + "We apologize for the inconvenience.",

                "ORDER_CANCELLED"
        );


        return "redirect:/orders/seller/" + orderId;
    }
    
    
    @GetMapping("/request/{orderId}")
    public String viewOrderRequest(
            @PathVariable Long orderId,
            Authentication authentication
    ) {

        User seller = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );

        // Check that the logged-in seller owns
        // at least one product in this order
        boolean ownsProduct = false;

        for (OrderItem item : order.getOrderItems()) {

            if (item.getProduct()
                    .getUser()
                    .getId()
                    .equals(seller.getId())) {

                ownsProduct = true;
                break;
            }
        }

        if (!ownsProduct) {
            throw new RuntimeException(
                    "You are not allowed to view this order"
            );
        }

        // Use the existing seller order detail page
        return "redirect:/orders/seller/" + orderId;
    }
    
    @GetMapping("/seller/{orderId}")
    public String sellerOrderDetail(
            @PathVariable Long orderId,
            Authentication authentication,
            Model model
    ) {

        User seller = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );


        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );


        // Check whether this user owns at least one product
        // inside this order.

        boolean ownsProduct = false;


        for (OrderItem item : order.getOrderItems()) {

            if (item.getProduct()
                    .getUser()
                    .getId()
                    .equals(seller.getId())) {

                ownsProduct = true;
                break;
            }
        }


        if (!ownsProduct) {

            throw new RuntimeException(
                    "You are not allowed to view this order"
            );
        }


        model.addAttribute("order", order);

        return "seller-order-detail";
    }
    @GetMapping("/seller")
    public String sellerOrderRequests(
            Authentication authentication,
            Model model
    ) {

        User seller = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );

        java.util.List<Order> allOrders =
                orderRepository.findAll();

        java.util.List<Order> sellerOrders =
                new java.util.ArrayList<>();


        for (Order order : allOrders) {

            boolean ownsProduct = false;

            for (OrderItem item : order.getOrderItems()) {

                if (item.getProduct()
                        .getUser()
                        .getId()
                        .equals(seller.getId())) {

                    ownsProduct = true;
                    break;
                }
            }


            if (ownsProduct) {

                sellerOrders.add(order);

            }
        }


        model.addAttribute(
                "orders",
                sellerOrders
        );


        return "seller-order-requests";
    }
    
    @GetMapping("/voucher/{orderId}")
    public ResponseEntity<byte[]> downloadVoucher(
            @PathVariable Long orderId,
            Authentication authentication
    ) throws Exception {

        User buyer = userRepository
                .findByEmail(authentication.getName())
                .orElseThrow(() ->
                        new RuntimeException("User not found")
                );


        Order order = orderRepository
                .findById(orderId)
                .orElseThrow(() ->
                        new RuntimeException("Order not found")
                );


        // ==============================
        // SECURITY CHECK
        // ==============================

        if (!order.getUser()
                .getId()
                .equals(buyer.getId())) {

            throw new RuntimeException(
                    "You are not allowed to download this voucher"
            );
        }


        // ==============================
        // CONFIRMED ORDER ONLY
        // ==============================

        if (!"CONFIRMED".equalsIgnoreCase(
                order.getStatus())) {

            throw new RuntimeException(
                    "Voucher is available only after confirmation"
            );
        }


        // ==============================
        // CREATE PDF
        // ==============================

        ByteArrayOutputStream outputStream =
                new ByteArrayOutputStream();

        Document document =
                new Document(PageSize.A4, 40, 40, 40, 40);


        PdfWriter.getInstance(
                document,
                outputStream
        );


        document.open();


        // ==============================
        // FONTS
        // ==============================

        Font titleFont =
                new Font(
                        Font.HELVETICA,
                        24,
                        Font.BOLD
                );

        Font headingFont =
                new Font(
                        Font.HELVETICA,
                        14,
                        Font.BOLD
                );

        Font normalFont =
                new Font(
                        Font.HELVETICA,
                        11,
                        Font.NORMAL
                );

        Font boldFont =
                new Font(
                        Font.HELVETICA,
                        11,
                        Font.BOLD
                );


        // ==============================
        // HEADER
        // ==============================

        Paragraph title =
                new Paragraph(
                        "MegaMart",
                        titleFont
                );

        title.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(title);


        Paragraph voucherTitle =
                new Paragraph(
                        "ORDER VOUCHER",
                        headingFont
                );

        voucherTitle.setAlignment(
                Element.ALIGN_CENTER
        );

        document.add(voucherTitle);


        document.add(
                new Paragraph(" ")
        );


        // ==============================
        // ORDER INFORMATION
        // ==============================

        document.add(
                new Paragraph(
                        "Order ID: #"
                                + order.getOrderId(),
                        boldFont
                )
        );


        document.add(
                new Paragraph(
                        "Customer: "
                                + order.getCustomerName(),
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "Email: "
                                + order.getEmail(),
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "Phone: "
                                + order.getPhone(),
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "Delivery Address: "
                                + order.getDeliveryAddress(),
                        normalFont
                )
        );
        document.add(
                new Paragraph(
                        "Expected Delivery Date: "
                                + order.getDeliveryDate(),
                        normalFont
                )
        );

        document.add(
                new Paragraph(
                        "Payment Method: Cash on Delivery",
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "Status: CONFIRMED",
                        boldFont
                )
        );
        


        document.add(
                new Paragraph(" ")
        );


        // ==============================
        // ITEMS TABLE
        // ==============================

        PdfPTable table =
                new PdfPTable(4);

        table.setWidthPercentage(100);

        table.setWidths(
                new float[]{
                        4,
                        1.5f,
                        2,
                        2
                }
        );


        table.addCell(
                new PdfPCell(
                        new Phrase(
                                "Product",
                                boldFont
                        )
                )
        );

        table.addCell(
                new PdfPCell(
                        new Phrase(
                                "Qty",
                                boldFont
                        )
                )
        );

        table.addCell(
                new PdfPCell(
                        new Phrase(
                                "Unit Price",
                                boldFont
                        )
                )
        );

        table.addCell(
                new PdfPCell(
                        new Phrase(
                                "Total",
                                boldFont
                        )
                )
        );


        for (OrderItem item :
                order.getOrderItems()) {


            table.addCell(
                    new PdfPCell(
                            new Phrase(
                                    item.getProductName(),
                                    normalFont
                            )
                    )
            );


            table.addCell(
                    new PdfPCell(
                            new Phrase(
                                    String.valueOf(
                                            item.getQuantity()
                                    ),
                                    normalFont
                            )
                    )
            );


            table.addCell(
                    new PdfPCell(
                            new Phrase(
                                    item.getUnitPrice()
                                            + " MMK",
                                    normalFont
                            )
                    )
            );


            table.addCell(
                    new PdfPCell(
                            new Phrase(
                                    item.getTotalPrice()
                                            + " MMK",
                                    normalFont
                            )
                    )
            );
        }


        document.add(table);


        document.add(
                new Paragraph(" ")
        );


        // ==============================
        // SUMMARY
        // ==============================

        document.add(
                new Paragraph(
                        "Subtotal: "
                                + order.getSubtotal()
                                + " MMK",
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "Delivery Fee: "
                                + order.getDeliveryFee()
                                + " MMK",
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "Packaging Tax: "
                                + order.getPackagingTax()
                                + " MMK",
                        normalFont
                )
        );


        document.add(
                new Paragraph(
                        "TOTAL: "
                                + order.getTotalAmount()
                                + " MMK",
                        headingFont
                )
        );


        document.add(
                new Paragraph(" ")
        );


        document.add(
                new Paragraph(
                        "Thank you for shopping with MegaMart.",
                        normalFont
                )
        );


        document.close();


        // ==============================
        // RETURN PDF
        // ==============================

        return ResponseEntity.ok()
                .header(
                        "Content-Disposition",
                        "attachment; filename=\"MegaMart-Voucher-"
                                + order.getOrderId()
                                + ".pdf\""
                )
                .header(
                        "Content-Type",
                        "application/pdf"
                )
                .body(outputStream.toByteArray());
    }
    
    @GetMapping("/history")
    public String orderHistory(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long userId = user.getId();

        List<Order> orders = orderService.getOrdersByUserId(userId);

        model.addAttribute("orders", orders);

        return "order-history";
    }
    @GetMapping("/sales/history")
    public String saleHistory(
            Authentication authentication,
            Model model) {

        User user = userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Long userId = user.getId();

        List<Order> sales =
                orderService.getSaleHistoryByUserId(userId);

        model.addAttribute("sales", sales);

        return "sale-history";
    }
}