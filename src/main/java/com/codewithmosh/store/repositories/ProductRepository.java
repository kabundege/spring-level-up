package com.codewithmosh.store.repositories;

import com.codewithmosh.store.entities.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @EntityGraph(attributePaths = "category")
    public List<Product> findByCategoryId(Byte category_id);

    @EntityGraph(attributePaths = "category")
    @Query("Select p from Product p")
    public List<Product> findAllWithCategory();
}