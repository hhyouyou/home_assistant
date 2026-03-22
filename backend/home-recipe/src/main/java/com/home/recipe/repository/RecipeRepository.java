package com.home.recipe.repository;

import com.home.recipe.entity.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {

    Page<Recipe> findByIsAvailableTrue(Pageable pageable);

    Page<Recipe> findByCategory(String category, Pageable pageable);

    Page<Recipe> findByIsAvailableTrueAndCategory(String category, Pageable pageable);

    @Query("SELECT r FROM Recipe r WHERE r.isAvailable = true AND " +
           "(:category IS NULL OR r.category = :category) AND " +
           "(:keyword IS NULL OR r.name LIKE %:keyword%)")
    Page<Recipe> findAvailableRecipes(@Param("category") String category,
                                       @Param("keyword") String keyword,
                                       Pageable pageable);

    List<Recipe> findByIsAvailableTrue();

    @Query("SELECT COUNT(r) FROM Recipe r WHERE r.isAvailable = true")
    long countAvailable();
}
