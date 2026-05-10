package com.reach.repository;

import com.reach.entity.Business;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BusinessRepository extends JpaRepository<Business, Long> {
    Optional<Business> findByTinNumber(String tinNumber);
    boolean existsByTinNumber(String tinNumber);
}