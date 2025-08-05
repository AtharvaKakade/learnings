package com.edsom.vastralok.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "`order_draft`")
public class OrderDraft {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderD_Id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "UserId")
    private User user;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<Long> cartItemIds; // List of CartItem IDs selected for checkout

    private BigDecimal totalPriceAtCheckout; // Total price of selected CartItems at checkout time

    @Embedded
    private Address address;

    @CreationTimestamp
    private LocalDateTime createdAt;

    private boolean isOrdered;

    @Column(unique = true, nullable = false)
    private String paymentOrderId;  // <-- Add this field (String)

    private String receiverName;

    private String receiverContact;

    public OrderDraft() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Long> getCartItemIds() {
        return cartItemIds;
    }

    public void setCartItemIds(List<Long> cartItemIds) {
        this.cartItemIds = cartItemIds;
    }

    public BigDecimal getTotalPriceAtCheckout() {
        return totalPriceAtCheckout;
    }

    public void setTotalPriceAtCheckout(BigDecimal totalPriceAtCheckout) {
        this.totalPriceAtCheckout = totalPriceAtCheckout;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isOrdered() {
        return isOrdered;
    }

    public void setOrdered(boolean ordered) {
        isOrdered = ordered;
    }

    public String getPaymentOrderId() {
        return paymentOrderId;
    }

    public void setPaymentOrderId(String paymentOrderId) {
        this.paymentOrderId = paymentOrderId;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverContact() {
        return receiverContact;
    }

    public void setReceiverContact(String receiverContact) {
        this.receiverContact = receiverContact;
    }
}
