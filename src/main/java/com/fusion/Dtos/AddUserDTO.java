package com.fusion.Dtos;

import com.fusion.Entity.UserRole;
import com.fusion.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class AddUserDTO {

    @NotBlank
    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid mobile number format")
    private String mobile;

    @NotBlank(message = "email is necessary")
    @Email
    private String email;

//    @NotBlank(message = "password is necessary")
//    private String password;

    @NotBlank(message = "First name is necessary")
    private String firstName;

    @NotBlank(message = "lastname is necessary")
    private String lastName;

    @NotBlank(message = "role is necessary")
    @Enumerated(EnumType.STRING)
    private Role role;

    private boolean isActive;

    public AddUserDTO() {
    }

    public @NotBlank @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid mobile number format") String getMobile() {
        return mobile;
    }

    public void setMobile(@NotBlank @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid mobile number format") String mobile) {
        this.mobile = mobile;
    }

    public @NotBlank(message = "email is necessary") @Email String getEmail() {
        return email;
    }

    public void setEmail(@NotBlank(message = "email is necessary") @Email String email) {
        this.email = email;
    }

//    public @NotBlank(message = "password is necessary") String getPassword() {
//        return password;
//    }
//
//    public void setPassword(@NotBlank(message = "password is necessary") String password) {
//        this.password = password;
//    }

    public @NotBlank(message = "First name is necessary") String getFirstName() {
        return firstName;
    }

    public void setFirstName(@NotBlank(message = "First name is necessary") String firstName) {
        this.firstName = firstName;
    }

    public @NotBlank(message = "lastname is necessary") String getLastName() {
        return lastName;
    }

    public void setLastName(@NotBlank(message = "lastname is necessary") String lastName) {
        this.lastName = lastName;
    }

    public @NotBlank(message = "role is necessary") Role getRole() {
        return role;
    }

    public void setRole(@NotBlank(message = "role is necessary") Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }
}

