package com.crs.usermanagementservice.service;

import com.crs.usermanagementservice.entity.UserOutlet;

import java.util.List;

public interface UserOutletService {
    List<UserOutlet> findByOutletIds(List<Long> outletIds);

    List<UserOutlet> findByUseridAndOutletIds(Long userId, List<Long> outletIds);

    void deleteByUseridAndOutletIds(Long userId, List<Long> outletIds);

    boolean existsByUserIdAndOutletId(Long userId, Long outletId);

    List<UserOutlet> findByUserId(Long userId);

    void deleteByUserIdAndOutletId(Long userId, Long outletId);

    void deleteByOutletIds(List<Long> outletIds);
}