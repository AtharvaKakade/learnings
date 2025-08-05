package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Brand;
import com.edsom.vastralok.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BrandRepository extends JpaRepository<Brand, Long> {
    List<BrandIdNameProjection> findAllByIsActiveTrue();
//    Optional<Brand> findByName(String name);
    List<Brand> findByUser(User user);
}
