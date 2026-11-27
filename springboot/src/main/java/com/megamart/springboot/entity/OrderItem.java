package com.megamart.springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;


@Entity
@Table(name = "ORDER_ITEMS")
public class OrderItem {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ORDER_ITEM_ID")
    private Long orderItemId;


    // Which order contains this item
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "ORDER_ID",
        nullable = false
    )
    private Order order;



    // Original product reference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
        name = "PRODUCT_ID",
        nullable = false
    )
    private Product product;



    // Snapshot information for voucher
    @Column(
        name = "PRODUCT_NAME",
        nullable = false,
        length = 200
    )
    private String productName;



    @Column(
        name = "SELLER_NAME",
        length = 100
    )
    private String sellerName;



    @Column(
        name = "QUANTITY",
        nullable = false
    )
    private Integer quantity;



    @Column(
        name = "UNIT_PRICE",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal unitPrice;



    @Column(
        name = "TOTAL_PRICE",
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal totalPrice;



    // Constructor

    public OrderItem() {

    }



    public OrderItem(Product product, Integer quantity) {

        this.product = product;

        this.productName =
                product.getProductName();


        this.sellerName =
                product.getUser().getFullName();


        this.quantity = quantity;


        this.unitPrice =
                product.getPrice();


        this.totalPrice =
                product.getPrice()
                .multiply(
                    BigDecimal.valueOf(quantity)
                );
    }



    // Getter Setter


    public Long getOrderItemId() {
        return orderItemId;
    }


    public void setOrderItemId(Long orderItemId) {
        this.orderItemId = orderItemId;
    }


    public Order getOrder() {
        return order;
    }


    public void setOrder(Order order) {
        this.order = order;
    }


    public Product getProduct() {
        return product;
    }


    public void setProduct(Product product) {
        this.product = product;
    }


    public String getProductName() {
        return productName;
    }


    public void setProductName(String productName) {
        this.productName = productName;
    }


    public String getSellerName() {
        return sellerName;
    }


    public void setSellerName(String sellerName) {
        this.sellerName = sellerName;
    }


    public Integer getQuantity() {
        return quantity;
    }


    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }


    public BigDecimal getUnitPrice() {
        return unitPrice;
    }


    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }


    public BigDecimal getTotalPrice() {
        return totalPrice;
    }


    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}