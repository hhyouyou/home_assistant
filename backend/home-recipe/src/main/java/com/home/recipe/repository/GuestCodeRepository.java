package com.home.recipe.repository;

import com.home.recipe.entity.GuestCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface GuestCodeRepository extends JpaRepository<GuestCode, Long> {

    Optional<GuestCode> findByCode(String code);

    boolean existsByCode(String code);
}
