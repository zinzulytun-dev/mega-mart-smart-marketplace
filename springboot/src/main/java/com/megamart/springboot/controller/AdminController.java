package com.megamart.springboot.controller;

import com.megamart.springboot.entity.Order;
import com.megamart.springboot.entity.Product;
import com.megamart.springboot.entity.User;
import com.megamart.springboot.repository.OrderRepository;
import com.megamart.springboot.repository.ProductRepository;
import com.megamart.springboot.repository.UserRepository;
import com.megamart.springboot.service.OrderService;
import com.megamart.springboot.service.ProductService;
import com.megamart.springboot.entity.ProductCategory;
import com.megamart.springboot.repository.ProductCategoryRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final OrderService orderService;
    private final ProductCategoryRepository productCategoryRepository;
    

    public AdminController(
            UserRepository userRepository,
            ProductRepository productRepository,
            OrderRepository orderRepository,
            ProductService productService,
            OrderService orderService,
            ProductCategoryRepository productCategoryRepository) {

        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.orderService = orderService;
        this.productCategoryRepository = productCategoryRepository;
    }


    /* =====================================================
       ADMIN DASHBOARD
       ===================================================== */

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        /* =================================================
           TOTAL USERS
           ================================================= */

        long totalUsers = userRepository.count();


        /* =================================================
           TOTAL PRODUCTS
           ================================================= */

        long totalProducts = productRepository.count();


        /* =================================================
           MOST SELLING PRODUCT
           ================================================= */

        String mostSellingProduct = "No sales yet";

        List<Long> topSellingProductIds =
                productRepository.findTopSellingProductIds();

        if (!topSellingProductIds.isEmpty()) {

            Long productId =
                    topSellingProductIds.get(0);

            Product product =
                    productRepository
                            .findById(productId)
                            .orElse(null);

            if (product != null) {

                mostSellingProduct =
                        product.getProductName();
            }
        }


        /* =================================================
           WEEKLY SALES
           ================================================= */

        List<String> weeklyLabels =
                new ArrayList<>();

        List<BigDecimal> weeklySales =
                new ArrayList<>();

        LocalDate today =
                LocalDate.now();

        LocalDate startOfWeek =
                today.with(
                        DayOfWeek.MONDAY
                );


        for (int i = 0; i < 7; i++) {

            LocalDate date =
                    startOfWeek.plusDays(i);

            weeklyLabels.add(
                    date.getDayOfWeek()
                            .getDisplayName(
                                    TextStyle.SHORT,
                                    Locale.ENGLISH
                            )
            );

            weeklySales.add(
                    BigDecimal.ZERO
            );
        }


        List<Order>
                confirmedOrders =
                orderRepository
                        .findConfirmedOrdersForDashboard();


        for (Order order : confirmedOrders) {

            if (order.getOrderDate() == null) {
                continue;
            }

            LocalDate orderDate =
                    order.getOrderDate().toLocalDate();


            if (!orderDate.isBefore(startOfWeek)
                    && !orderDate.isAfter(today)) {

                int index =
                        orderDate
                                .getDayOfWeek()
                                .getValue() - 1;


                BigDecimal current =
                        weeklySales.get(index);


                BigDecimal amount =
                        order.getTotalAmount();


                if (amount != null) {

                    weeklySales.set(
                            index,
                            current.add(amount)
                    );
                }
            }
        }


        /* =================================================
           CATEGORY SALES
           ================================================= */

        List<Object[]> categoryResults =
                orderRepository
                        .getSalesByCategoryForDashboard();


        List<String> categoryLabels =
                new ArrayList<>();

        List<BigDecimal> categorySales =
                new ArrayList<>();


        for (Object[] row : categoryResults) {

            categoryLabels.add(
                    (String) row[0]
            );

            categorySales.add(
                    (BigDecimal) row[1]
            );
        }


        /* =================================================
           SEND DATA TO THYMELEAF
           ================================================= */

        model.addAttribute(
                "totalUsers",
                totalUsers
        );

        model.addAttribute(
                "totalProducts",
                totalProducts
        );

        model.addAttribute(
                "mostSellingProduct",
                mostSellingProduct
        );


        model.addAttribute(
                "weeklyLabels",
                weeklyLabels
        );

        model.addAttribute(
                "weeklySales",
                weeklySales
        );


        model.addAttribute(
                "categoryLabels",
                categoryLabels
        );

        model.addAttribute(
                "categorySales",
                categorySales
        );


        return "admin/dashboard";
    }


    /* =====================================================
    USER MANAGEMENT
    ===================================================== */
    @GetMapping("/users")
    public String users(
            @RequestParam(value = "filter", defaultValue = "active") String filter,
            Model model) {

        List<User> allUsers = userRepository.findAll();

        List<User> users;

        switch (filter.toLowerCase()) {

            case "locked":

                users = allUsers.stream()
                        .filter(User::isAccountLocked)
                        .toList();

                break;

            case "all":

                users = allUsers;

                break;

            case "active":
            default:

                users = allUsers.stream()
                        .filter(user -> !user.isAccountLocked())
                        .toList();

                break;
        }

        model.addAttribute("users", users);
        model.addAttribute("filter", filter);

        model.addAttribute("totalUsers", allUsers.size());

        long activeUsers = allUsers.stream()
                .filter(user -> !user.isAccountLocked())
                .count();

        long lockedUsers = allUsers.stream()
                .filter(User::isAccountLocked)
                .count();

        model.addAttribute("activeUsers", activeUsers);
        model.addAttribute("lockedUsers", lockedUsers);

        return "admin/users";
    }


 /* =====================================================
    DELETE USER
    ===================================================== */

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setAccountLocked(true);
        userRepository.save(user);

        return "redirect:/admin/users?filter=active";
    }

 // =====================================================
 // PRODUCT MANAGEMENT
 // =====================================================

 @GetMapping("/products")
 public String products(
         @RequestParam(value = "filter", defaultValue = "active") String filter,
         Model model) {

     List<Product> products;

     switch (filter.toLowerCase()) {

         case "deleted":

             products =
                     productService.getDeletedProducts();

             break;


         case "all":

             products =
                     productService
                             .getAllProductsAdmin();

             break;


         case "active":
         default:

             products =
                     productService.getActiveProducts();

             break;
     }


     model.addAttribute("products", products);

     model.addAttribute("filter", filter);

     return "admin/products";
 }

 // =====================================================
 // DELETE PRODUCT
 // =====================================================

 @GetMapping("/products/delete/{id}")
 public String deleteProduct(
         @PathVariable Long id
 ) {

     productService.deleteProduct(id);

     return "redirect:/admin/products";
 }
 
//=====================================================
//ORDER MANAGEMENT
//=====================================================

@GetMapping("/orders")
public String orders(
      @RequestParam(
              value = "status",
              defaultValue = "ALL"
      ) String status,
      Model model) {

  List<Order> orders;

  if ("ALL".equalsIgnoreCase(status)) {

      orders =
              orderService.getAllOrders();

  } else {

      orders =
              orderService.getOrdersByStatus(
                      status.toUpperCase()
              );
  }

  model.addAttribute(
          "orders",
          orders
  );

  model.addAttribute(
          "status",
          status
  );

  return "admin/orders";
}


//=====================================================
//ORDER DETAIL
//=====================================================

@GetMapping("/orders/{orderId}")
public String orderDetail(
      @PathVariable Long orderId,
      Model model) {

  Order order =
          orderService.getAdminOrderById(
                  orderId
          );

  model.addAttribute(
          "order",
          order
  );

  return "admin/order-detail";
}

//=====================================================
//CATEGORY MANAGEMENT
//=====================================================

@GetMapping("/categories")
public String categories(Model model) {

 List<ProductCategory> categories =
         productCategoryRepository.findAll();

 model.addAttribute("categories", categories);

 return "admin/categories";
}


//=====================================================
//ADD CATEGORY
//=====================================================

@PostMapping("/categories/add")
public String addCategory(
     @RequestParam("categoryName") String categoryName,
     @RequestParam(value = "description", required = false)
     String description) {

 ProductCategory category =
         new ProductCategory();

 category.setCategoryName(categoryName);
 category.setDescription(description);

 // Active
 category.setActive(1);

 productCategoryRepository.save(category);

 return "redirect:/admin/categories";
}


//=====================================================
//EDIT CATEGORY
//=====================================================

@PostMapping("/categories/edit/{id}")
public String editCategory(
     @PathVariable Long id,
     @RequestParam("categoryName") String categoryName,
     @RequestParam(value = "description", required = false)
     String description) {

 ProductCategory category =
         productCategoryRepository.findById(id)
                 .orElseThrow(() ->
                         new RuntimeException(
                                 "Category not found"
                         ));

 category.setCategoryName(categoryName);
 category.setDescription(description);

 productCategoryRepository.save(category);

 return "redirect:/admin/categories";
}


//=====================================================
//ACTIVATE / DEACTIVATE CATEGORY
//=====================================================

@PostMapping("/categories/toggle/{id}")
public String toggleCategory(
     @PathVariable Long id) {

 ProductCategory category =
         productCategoryRepository.findById(id)
                 .orElseThrow(() ->
                         new RuntimeException(
                                 "Category not found"
                         ));

 if (category.getActive() != null
         && category.getActive() == 1) {

     category.setActive(0);

 } else {

     category.setActive(1);
 }

 productCategoryRepository.save(category);

 return "redirect:/admin/categories";
}
}