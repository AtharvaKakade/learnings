package com.fusion.Dtos;

import com.fusion.enums.ClientType;
import jakarta.persistence.Column;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public class AddPaymentDTO {
    @NotNull(message = "Account Number is necessary")
    @NotBlank(message = "Account Number is necessary")
    @Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits")
    private String accountNumber;

    @NotNull(message = "bank name is necessary")
    @NotBlank(message = "bank name is necessary")
    private String bankName;

    @NotBlank(message = "UTR Number is mandatory")
    @NotNull(message = "UTR Number is mandatory")
    private String utrNumber;

    @NotBlank(message = "Bank IFSC is necessary")
    @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format")
    private String ifscCode;


    public AddPaymentDTO() {
    }

    public @Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits") String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(@Pattern(regexp = "^[0-9]{9,18}$", message = "Bank account number must be between 9 to 18 digits") String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public @NotBlank(message = "bank name is necessary") String getBankName() {
        return bankName;
    }

    public void setBankName(@NotBlank(message = "bank name is necessary") String bankName) {
        this.bankName = bankName;
    }

    public @Pattern(regexp = "^[A-Z]{4}[A-Z0-9]{7,18}$", message = "Invalid UTR number format") String getUtrNumber() {
        return utrNumber;
    }

    public void setUtrNumber(@Pattern(regexp = "^[A-Z]{4}[A-Z0-9]{7,18}$", message = "Invalid UTR number format") String utrNumber) {
        this.utrNumber = utrNumber;
    }

    public @NotBlank @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format") String getIfscCode() {
        return ifscCode;
    }

    public void setIfscCode(@NotBlank @Pattern(regexp = "^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format") String ifscCode) {
        this.ifscCode = ifscCode;
    }

}
