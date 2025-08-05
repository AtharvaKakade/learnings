package com.fusion.Repository;

import com.fusion.Entity.Docs;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocRepository extends JpaRepository<Docs, Long> {

//    Optional<Docs> findByClient_MobileAndFileType(String mobile, String fileType);
    @Query("SELECT d FROM Docs d WHERE d.businessClient.id = :id")
    List<Docs> findByBusinessClientId(@Param("id") Long id);

    @Query("SELECT d FROM Docs d WHERE d.individualClient.id = :id")
    List<Docs> findByIndividualClientId(@Param("id") Long id);

    @Query("SELECT d FROM Docs d WHERE d.individualClient.id = :id AND d.fileType = :fileType")
    Optional<Docs> findByIndividualClientIdAndFileType(@Param("id") Long id, @Param("fileType") String fileType);

    @Query("SELECT d FROM Docs d WHERE d.businessClient.id = :id AND d.fileType = :fileType")
    Optional<Docs> findByBusinessClientIdAndFileType(@Param("id") Long id, @Param("fileType") String fileType);


//    List<Docs> findByClientI
}
