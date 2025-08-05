package com.edsom.vastralok.dto;

import com.edsom.vastralok.entity.Address;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class RegisterDTO {

    @Valid
    @NotNull(message = "Address should not be null")
    Address address;
    @NotBlank(message = "Name should not be null")
    private String firstName;
    private String lastName;
    @Email(message = "Email address should be valid")
    private String email;
    @Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be exactly 10 digits")
    private String phone;

    public RegisterDTO() {
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public @Email String getEmail() {
        return email;
    }

    public void setEmail(@Email String email) {
        this.email = email;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }

    public @Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be exactly 10 digits") String getPhone() {
        return phone;
    }

    public void setPhone(@Pattern(regexp = "^[0-9]{10}$", message = "Contact number must be exactly 10 digits") String phone) {
        this.phone = phone;
    }
}
