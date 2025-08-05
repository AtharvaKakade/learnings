package com.fusion.Repository;

import com.fusion.Entity.OtpData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpDataRepository extends JpaRepository<OtpData,Long> {

    Optional<OtpData> findByOtpAndMobile(String otp, String mobile);

    @Modifying
    @Query("DELETE FROM OtpData o WHERE o.generatedAt < :cutoffTime")
    void deleteOtpsOlderThan(@Param("cutoffTime") LocalDateTime cutoffTime);

    Optional<OtpData> findByMobile(String mobile);
}
