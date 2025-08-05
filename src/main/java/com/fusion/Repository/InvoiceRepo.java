package com.fusion.Repository;

import com.fusion.Entity.BusinessClient;
import com.fusion.Entity.ClientInvoices;
import com.fusion.Entity.IndividualClient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvoiceRepo extends JpaRepository<ClientInvoices, String> {
    List<ClientInvoices> findByIndividualClient(IndividualClient client);
    List<ClientInvoices> findByBusinessClient(BusinessClient client);
}
