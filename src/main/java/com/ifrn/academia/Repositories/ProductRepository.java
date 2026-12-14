package com.ifrn.academia.Repositories;

import com.ifrn.academia.Models.ProductModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductRepository extends JpaRepository<ProductModel, Long> {
    List<ProductModel> findByActiveTrueOrderById();
}