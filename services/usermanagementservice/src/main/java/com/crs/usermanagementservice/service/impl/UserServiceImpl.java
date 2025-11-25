package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.entity.User;
import com.crs.usermanagementservice.repository.UserRepository;
import com.crs.usermanagementservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public Optional<User> findUserById(Long userId) {
        return userRepository.findUserByUserid(userId);
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    @Override
    public User save(User user) {
        return userRepository.save(user);
    }

    @Override
    public void deleteById(Long userId) {
        userRepository.deleteById(userId);
    }

    @Override
    public List<User> findAll() {
        return userRepository.findAll();
    }

    @Override
    public List<User> findUsersByIds(List<Long> userIds) {
        return userRepository.findAllById(userIds);
    }
}