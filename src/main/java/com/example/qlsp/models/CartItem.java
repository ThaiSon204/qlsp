package com.example.qlsp.models;

public class CartItem {
    private Integer productId;
    private String name;
    private Long price; // Đã đổi từ Double sang Long
    private int quantity;

    // Constructors
    public CartItem() {}

    public CartItem(Integer productId, String name, Long price, int quantity) {
        this.productId = productId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    // Getters and Setters
    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}