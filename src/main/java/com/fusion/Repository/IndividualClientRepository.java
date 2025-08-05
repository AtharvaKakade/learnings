package com.fusion.Repository;

import com.fusion.Entity.BusinessClient;
import com.fusion.Entity.IndividualClient;
import com.fusion.enums.ClientStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IndividualClientRepository extends JpaRepository<IndividualClient, Long> , JpaSpecificationExecutor<IndividualClient> {
//    Optional<IndividualClient> findByPhone(String mobile);

    Page<IndividualClient> findByClientStatus(ClientStatus clientStatus, Pageable pageable);

    Page<IndividualClient> findAll(Specification<IndividualClient> allClients,Pageable pageable);

    @Query("SELECT i FROM IndividualClient i WHERE i.client.id = :loginCredentialId")
    Optional<IndividualClient> findByLoginCredentialId(@Param("loginCredentialId") Long loginCredentialId);

//    Integer countBy
}
