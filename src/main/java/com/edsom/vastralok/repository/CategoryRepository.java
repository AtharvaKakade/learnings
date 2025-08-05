package com.edsom.vastralok.repository;

import com.edsom.vastralok.entity.Category;
import com.edsom.vastralok.enums.Section;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    List<Category> findBySection(Section section);

}
