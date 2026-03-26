package com.example.qlsp.models;

import jakarta.persistence.*;

@Entity
@Table(name = "orders") // Bắt buộc phải đặt tên bảng khác "order" vì "order" là từ khóa của SQL
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private Long totalAmount; // Tính tổng tiền

    // Constructors
    public Order() {}

    // Getters and Setters
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Long getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Long totalAmount) { this.totalAmount = totalAmount; }
}