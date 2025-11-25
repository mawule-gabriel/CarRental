package com.crs.authservice.repository;

import com.crs.authservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User,Long> {


      User findUserByEmail(String email);

    Long id(Long id);
}
