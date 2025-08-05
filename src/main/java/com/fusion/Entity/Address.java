package com.fusion.Entity;

import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Embeddable
public class Address {

    @NotBlank
    @NotNull
    private String address;
    @NotNull
    @NotBlank
    private String city;
    @NotNull
    @NotBlank
    private String state;
    @NotNull
    @NotBlank
    private String district;
    @NotNull
    @NotBlank
    private String pincode;
    @NotNull
    @NotBlank
    private String country;

    public Address() {
    }

    public @NotBlank @NotNull String getAddress() {
        return address;
    }

    public void setAddress(@NotBlank @NotNull String address) {
        this.address = address;
    }

    public @NotNull @NotBlank String getCity() {
        return city;
    }

    public void setCity(@NotNull @NotBlank String city) {
        this.city = city;
    }

    public @NotNull @NotBlank String getState() {
        return state;
    }

    public void setState(@NotNull @NotBlank String state) {
        this.state = state;
    }

    public @NotNull @NotBlank String getDistrict() {
        return district;
    }

    public void setDistrict(@NotNull @NotBlank String district) {
        this.district = district;
    }

    public @NotNull @NotBlank String getPincode() {
        return pincode;
    }

    public void setPincode(@NotNull @NotBlank String pincode) {
        this.pincode = pincode;
    }

    public @NotNull @NotBlank String getCountry() {
        return country;
    }

    public void setCountry(@NotNull @NotBlank String country) {
        this.country = country;
    }
}
