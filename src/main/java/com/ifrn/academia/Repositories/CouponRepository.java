package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.CouponModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CouponRepository extends JpaRepository<CouponModel, Long> {
    boolean existsByCode(String code);
    Optional<CouponModel> findByCode(String code);
}