package com.fusion.Repository;

import com.fusion.Entity.CompanyAuthorities;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuthorityRepo extends JpaRepository<CompanyAuthorities, Long> {
    List<CompanyAuthorities> findByBusinessClientId(Long id);

}
