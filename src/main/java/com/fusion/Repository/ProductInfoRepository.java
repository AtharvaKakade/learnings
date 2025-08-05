package com.fusion.Repository;

import com.fusion.Entity.ProductsInfo;
import com.fusion.Entity.Users;
import com.fusion.enums.EDProducts;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductInfoRepository extends JpaRepository<ProductsInfo,Long> {
    Optional<ProductsInfo> findByIndividualClient_IdAndProductType(Long clientId, EDProducts productType);


    Optional<ProductsInfo> findByBusinessClient_IdAndProductType(Long clientId, EDProducts productType);


    @Query("SELECT p FROM ProductsInfo p WHERE p.businessClient.id = :businessClientId")
    List<ProductsInfo> findByBusinessClientId(@Param("businessClientId") Long businessClientId);

    @Query("SELECT p FROM ProductsInfo p WHERE p.individualClient.id = :individualClientId")
    List<ProductsInfo> findByIndividualClientId(@Param("individualClientId") Long individualClientId);

    Page<ProductsInfo> findByAssignedTo(Users user, Pageable pageable);
//    Page<ProductsInfo> findByAssignedToAndBusinessClientId(Users user,Long businessClientId, Pageable pageable);

    @NotNull
    Page<ProductsInfo> findAll(@NotNull Pageable pageable);

}
