package com.fusion.Entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.Embedded;

@Embeddable
public class BankDetailsEmd {

    @Column(nullable = false,unique = true)
    private String accountNumber;
    @Column(nullable = false,unique = true)
    private String ifsc;

    @Column(nullable = false,unique = true)
    private String swiftCode;
}
