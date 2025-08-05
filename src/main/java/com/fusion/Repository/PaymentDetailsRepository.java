package com.fusion.Repository;

import com.fusion.Entity.ClientInvoices;
import com.fusion.Entity.Docs;
import com.fusion.Entity.PaymentDetails;
import com.fusion.enums.ClientType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentDetailsRepository extends JpaRepository<PaymentDetails, Long> {


//    PaymentDetails findByClientTypeAndClientId(ClientType clientType, Long clientId);
    PaymentDetails findByInvoice(ClientInvoices invoices);

}
