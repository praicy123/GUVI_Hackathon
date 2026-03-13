package com.insurance.insurance_system.repository;

import com.insurance.insurance_system.entity.Policy;
import com.insurance.insurance_system.entity.PolicyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, Long> {

    List<Policy> findByPolicyHolderNameContainingIgnoreCase(String name);

    List<Policy> findByStatus(PolicyStatus status);
}