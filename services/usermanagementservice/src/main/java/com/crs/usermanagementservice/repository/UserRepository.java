package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.lang.NonNull;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByUserid(Long userid);

    User findByEmail(String email);

    Optional<User> findUserByUserid(Long userid);

    @NonNull
    List<User> findAllById(@NonNull Iterable<Long> userIds);
}