package com.fusion.Repository;

import com.fusion.Entity.Users;
import com.fusion.enums.Role;
import org.apache.catalina.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<Users,Long> {

    Optional<Users> findByMobile(String mobile);

    List<Users> findByRole_role(@Param("role") Role role);



}
