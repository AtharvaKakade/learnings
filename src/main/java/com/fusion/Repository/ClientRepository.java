package com.fusion.Repository;

import com.fusion.Entity.Client;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByMobile(String mobile);

    boolean existsByMobile(String mobile);

//    @Modifying
//    @Transactional
//    @Query(value = "DELETE FROM clients_login_credentials WHERE is_validated = false AND created_at <= :cutoffTime", nativeQuery = true)
//    int deleteUnverifiedClientsNative(@Param("cutoffTime") LocalDateTime cutoffTime);

    @Modifying
    @Transactional
    @Query(value = """
    DELETE FROM clients_login_credentials c
    WHERE c.is_validated = false
      AND c.created_at <= NOW() - INTERVAL 5 MINUTE
      AND NOT EXISTS (
          SELECT 1 FROM otp_data o
          WHERE TRIM(o.mobile) = TRIM(c.mobile)
      )
""", nativeQuery = true)
    int deleteUnvalidatedClientsWithoutOTP();
}
