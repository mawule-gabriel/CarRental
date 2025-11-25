package com.crs.usermanagementservice.repository;

import com.crs.usermanagementservice.entity.UserOutlet;
import com.crs.usermanagementservice.entity.UserOutletId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;

public interface UserOutletRepository extends JpaRepository<UserOutlet, UserOutletId> {

    boolean existsByIdUseridAndIdOutletid(Long userid, Long outletid);

    List<UserOutlet> findAllByIdUserid(Long userid);

    List<UserOutlet> findByIdOutletidIn(List<Long> outletIds);

    @Modifying
    void deleteByIdOutletidIn(List<Long> outletIds);

    @Modifying
    void deleteByIdUseridAndIdOutletid(Long userId, Long outletId);

    List<UserOutlet> findAllByIdUseridAndIdOutletidIn(Long userId, List<Long> outletIds);

    @Modifying
    void deleteByIdUseridAndIdOutletidIn(Long userId, List<Long> outletIds);
}