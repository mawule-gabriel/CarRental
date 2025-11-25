package com.crs.authservice.repository;

import com.crs.authservice.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository  extends JpaRepository<Role,Long> {
    Role  findByName(String name);
}
