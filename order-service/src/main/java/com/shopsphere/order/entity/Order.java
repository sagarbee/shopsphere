package com.shopsphere.order.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders", indexes = @Index(name = "idx_orders_user_email", columnList = "userEmail"))
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String userEmail;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @Column(nullable = false,precision = 12,scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    private String failureReason;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    @Version
    private Long version;

    @OneToMany(mappedBy = "order",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    protected Order(){

    }

    public Order(String userEmail){
        this.userEmail = userEmail;
    }

    @PrePersist
    protected  void onCreate(){
        createdAt = LocalDateTime.now();
    }

    public void addItem(OrderItem item){
        item.setOrder(this);
        items.add(item);
        totalAmount = totalAmount.add(item.getLineTotal());
    }

    public void confirm(){
        this.status = OrderStatus.CONFIRMED;
    }

    public void reject(String reason){
        this.status = OrderStatus.REJECTED;
        this.failureReason = reason;
    }

    public void cancel(){
        this.status = OrderStatus.CANCELLED;
    }


    public Long getId() {
        return id;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

}
