package com.reach.repository;

import com.reach.entity.AccessRequest;
import com.reach.enums.AccessRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AccessRequestRepository extends JpaRepository<AccessRequest, Long> {
    List<AccessRequest> findByStatus(AccessRequestStatus status);
    List<AccessRequest> findByRequester_Id(Long requesterId);
}