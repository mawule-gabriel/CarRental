package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> findUserById(Long userId);

    User findByEmail(String email);

    User save(User user);

    void deleteById(Long userId);

    List<User> findAll();

    List<User> findUsersByIds(List<Long> userIds);
}