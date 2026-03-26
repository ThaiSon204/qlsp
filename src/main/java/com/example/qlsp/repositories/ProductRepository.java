package com.example.qlsp.repositories;

import com.example.qlsp.models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Query kết hợp tìm theo keyword và lọc theo ID của category
    @Query("SELECT p FROM Product p WHERE p.name LIKE %?1% AND (?2 IS NULL OR p.category.id = ?2)")
    Page<Product> searchAndFilter(String keyword, Integer categoryId, Pageable pageable);
}