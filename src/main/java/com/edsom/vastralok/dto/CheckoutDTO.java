package com.edsom.vastralok.dto;

import com.edsom.vastralok.entity.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public class CheckoutDTO {

    @NotNull
    private List<Long> cartItemIds; // List of CartItem IDs selected for checkout
    @NotNull
    @NotBlank
    private String receiverName; // Name of the person receiving the order
    @NotNull
    @NotBlank
    @Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be exactly 10 digits")
    private String receiverContact; // Contact number of the receiver
    @Valid
    private Address deliveryAddress; // Delivery address for the order, now using the Address embeddable class

    public List<Long> getCartItemIds() {
        return cartItemIds;
    }

    public void setCartItemIds(List<Long> cartItemIds) {
        this.cartItemIds = cartItemIds;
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

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(Address deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }
}
