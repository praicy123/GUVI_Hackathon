package com.insurance.insurance_system.service;

import com.insurance.insurance_system.entity.Policy;
import com.insurance.insurance_system.entity.PolicyStatus;
import com.insurance.insurance_system.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class PolicyService {

    @Autowired
    private PolicyRepository policyRepository;

    public List<Policy> getAllPolicies() {
        return policyRepository.findAll();
    }

    public Optional<Policy> getPolicyById(Long id) {
        return policyRepository.findById(id);
    }

    public Policy createPolicy(Policy policy) {
        // Validate mandatory fields
        if (policy.getPolicyHolderName() == null || policy.getPolicyHolderName().trim().isEmpty()) {
            throw new IllegalArgumentException("Policy Holder Name is required");
        }
        if (policy.getPolicyType() == null) {
            throw new IllegalArgumentException("Policy Type is required");
        }
        if (policy.getPremiumAmount() == null || policy.getPremiumAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Premium Amount must be greater than zero");
        }
        if (policy.getStartDate() == null) {
            throw new IllegalArgumentException("Start Date is required");
        }
        if (policy.getEndDate() == null) {
            throw new IllegalArgumentException("End Date is required");
        }
        if (policy.getStartDate().isAfter(policy.getEndDate())) {
            throw new IllegalArgumentException("Start Date cannot be after End Date");
        }

        // Set status based on dates
        LocalDate today = LocalDate.now();
        if (policy.getEndDate().isBefore(today)) {
            policy.setStatus(PolicyStatus.EXPIRED);
        } else {
            policy.setStatus(PolicyStatus.ACTIVE);
        }

        return policyRepository.save(policy);
    }

    public Policy updatePolicy(Long id, Policy policyDetails) {
        Optional<Policy> optionalPolicy = policyRepository.findById(id);
        if (optionalPolicy.isPresent()) {
            Policy policy = optionalPolicy.get();

            // Update fields
            policy.setPolicyHolderName(policyDetails.getPolicyHolderName());
            policy.setPolicyType(policyDetails.getPolicyType());
            policy.setPremiumAmount(policyDetails.getPremiumAmount());
            policy.setStartDate(policyDetails.getStartDate());
            policy.setEndDate(policyDetails.getEndDate());

            // Validate
            if (policy.getPolicyHolderName() == null || policy.getPolicyHolderName().trim().isEmpty()) {
                throw new IllegalArgumentException("Policy Holder Name is required");
            }
            if (policy.getPolicyType() == null) {
                throw new IllegalArgumentException("Policy Type is required");
            }
            if (policy.getPremiumAmount() == null || policy.getPremiumAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("Premium Amount must be greater than zero");
            }
            if (policy.getStartDate() == null) {
                throw new IllegalArgumentException("Start Date is required");
            }
            if (policy.getEndDate() == null) {
                throw new IllegalArgumentException("End Date is required");
            }
            if (policy.getStartDate().isAfter(policy.getEndDate())) {
                throw new IllegalArgumentException("Start Date cannot be after End Date");
            }

            // Update status
            LocalDate today = LocalDate.now();
            if (policy.getEndDate().isBefore(today)) {
                policy.setStatus(PolicyStatus.EXPIRED);
            } else if (policy.getStatus() != PolicyStatus.CANCELLED) {
                policy.setStatus(PolicyStatus.ACTIVE);
            }

            return policyRepository.save(policy);
        } else {
            throw new RuntimeException("Policy not found with id " + id);
        }
    }

    public void deletePolicy(Long id) {
        if (policyRepository.existsById(id)) {
            policyRepository.deleteById(id);
        } else {
            throw new RuntimeException("Policy not found with id " + id);
        }
    }

    public List<Policy> searchPoliciesByName(String name) {
        return policyRepository.findByPolicyHolderNameContainingIgnoreCase(name);
    }

    public List<Policy> filterPoliciesByStatus(PolicyStatus status) {
        return policyRepository.findByStatus(status);
    }
}