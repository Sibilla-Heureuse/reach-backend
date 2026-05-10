package com.reach.repository;

import com.reach.entity.TaxRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaxRecordRepository extends JpaRepository<TaxRecord, Long> {
    List<TaxRecord> findByBusiness_TinNumber(String tinNumber);
    List<TaxRecord> findByBusiness_Id(Long businessId);
}