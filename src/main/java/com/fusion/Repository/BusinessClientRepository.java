package com.fusion.Repository;

import com.fusion.Entity.BusinessClient;
import com.fusion.Entity.BusinessClientSpecification;
import com.fusion.Entity.Client;
import com.fusion.Entity.IndividualClient;
import com.fusion.enums.ClientStatus;
import jakarta.persistence.Id;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

public interface BusinessClientRepository extends JpaRepository<BusinessClient, Long>, JpaSpecificationExecutor<BusinessClient> {

    List<BusinessClient> findByClientStatus(ClientStatus clientStatus);

    Page<BusinessClient> findAll(Specification<BusinessClient> allClients, Pageable pageable);

    @Query("SELECT b FROM BusinessClient b WHERE b.client.id = :loginCredentialId")
    Optional<BusinessClient> findByLoginCredentialId(@Param("loginCredentialId") Long loginCredentialId);


}
