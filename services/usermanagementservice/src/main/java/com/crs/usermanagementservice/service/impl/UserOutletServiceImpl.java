package com.crs.usermanagementservice.service.impl;

import com.crs.usermanagementservice.entity.UserOutlet;
import com.crs.usermanagementservice.repository.UserOutletRepository;
import com.crs.usermanagementservice.service.UserOutletService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserOutletServiceImpl implements UserOutletService {

    private final UserOutletRepository userOutletRepository;

    @Override
    public List<UserOutlet> findByOutletIds(List<Long> outletIds) {
        return userOutletRepository.findByIdOutletidIn(outletIds);
    }

    @Override
    public List<UserOutlet> findByUseridAndOutletIds(Long userId, List<Long> outletIds) {
        return userOutletRepository.findAllByIdUseridAndIdOutletidIn(userId, outletIds);
    }

    @Override
    @Transactional
    public void deleteByUseridAndOutletIds(Long userId, List<Long> outletIds) {
        userOutletRepository.deleteByIdUseridAndIdOutletidIn(userId, outletIds);
    }

    @Override
    public boolean existsByUserIdAndOutletId(Long userId, Long outletId) {
        return userOutletRepository.existsByIdUseridAndIdOutletid(userId, outletId);
    }

    @Override
    public List<UserOutlet> findByUserId(Long userId) {
        return userOutletRepository.findAllByIdUserid(userId);
    }

    @Override
    @Transactional
    public void deleteByUserIdAndOutletId(Long userId, Long outletId) {
        userOutletRepository.deleteByIdUseridAndIdOutletid(userId, outletId);
    }

    @Override
    @Transactional
    public void deleteByOutletIds(List<Long> outletIds) {
        userOutletRepository.deleteByIdOutletidIn(outletIds);
    }
}