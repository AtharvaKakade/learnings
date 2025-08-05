package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Category;
import com.edsom.vastralok.entity.SubCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SubCatRepo extends JpaRepository<SubCategory,Long> {

    Optional<SubCategory> findById(Long subCategoryId);
}
