package com.megamart.springboot.controller;

import com.megamart.springboot.entity.Product;
import com.megamart.springboot.repository.ProductRepository;
import com.megamart.springboot.service.ProductCategoryService;
import com.megamart.springboot.service.WeatherService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Controller
public class HomeController {

    private final ProductRepository productRepository;
    private final ProductCategoryService categoryService;
    private final WeatherService weatherService;

   
    public HomeController(
            ProductRepository productRepository,
            ProductCategoryService categoryService,
            WeatherService weatherService
    ) {
        this.productRepository = productRepository;
        this.categoryService = categoryService;
        this.weatherService = weatherService;
    }


    @GetMapping("/")
    public String index(Model model) {

        loadHomeProducts(model);
        
        Map<String, Object> weather = weatherService.getTaunggyiWeather();

        Map<String, Object> current =
                (Map<String, Object>) weather.get("current");

        model.addAttribute("temperature",
                Math.round(((Number) current.get("temperature_2m")).doubleValue()));

        model.addAttribute("weatherCode",
                ((Number) current.get("weather_code")).intValue());

        model.addAttribute("isDay",
                ((Number) current.get("is_day")).intValue());

        model.addAttribute("humidity",
                ((Number) current.get("relative_humidity_2m")).intValue());

        model.addAttribute("windSpeed",
                ((Number) current.get("wind_speed_10m")).doubleValue());

        return "home";
    }


    @GetMapping("/home")
    public String home(Model model) {

        loadHomeProducts(model);

        return "home";
    }


    private void loadHomeProducts(Model model) {

        // ==========================================
        // TOP SELLING PRODUCTS
        // ==========================================

        List<Long> productIds =
                productRepository.findTopSellingProductIds();

        List<Product> topSellingProducts =
                new ArrayList<>();

        for (Long productId : productIds) {

            productRepository.findById(productId)
                    .ifPresent(topSellingProducts::add);

            if (topSellingProducts.size() >= 6) {
                break;
            }
        }


        // ==========================================
        // LATEST PRODUCTS
        // ==========================================

     // Latest products
        List<Product> latestProducts =
                productRepository.findTop6ActiveProducts();

        model.addAttribute(
                "latestProducts",
                latestProducts
        );

        // ==========================================
        // SEND TO HOME PAGE
        // ==========================================

        model.addAttribute(
                "topSellingProducts",
                topSellingProducts
        );

        model.addAttribute(
                "latestProducts",
                latestProducts
        );
        
        List<Product> discountProducts =
                productRepository
                        .findTop6ActiveByStatus("DISCOUNT");
        

        model.addAttribute(
                "discountProducts",
                discountProducts
        );
        
     // Categories
        model.addAttribute(
                "categories",
                categoryService.getAllCategories()
        );
    }
    
    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/seller-policy")
    public String sellerPolicy() {
        return "seller-policy";
    }

    @GetMapping("/help")
    public String help() {
        return "help";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}