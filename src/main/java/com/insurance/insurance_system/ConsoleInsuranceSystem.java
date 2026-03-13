package com.insurance.insurance_system;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class ConsoleInsuranceSystem {

    private static List<Policy> policies = new ArrayList<>();
    private static Map<Long, Policy> policyMap = new HashMap<>();
    private static long nextId = 1;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=== Insurance Policy Management System (Console Version) ===");

        while (running) {
            System.out.println("\nChoose an option:");
            System.out.println("1. Add new policy");
            System.out.println("2. View all policies");
            System.out.println("3. Update policy");
            System.out.println("4. Delete policy");
            System.out.println("5. Search policies by name");
            System.out.println("6. Filter policies by status");
            System.out.println("7. Exit");

            System.out.print("Enter your choice: ");
            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    addPolicy(scanner);
                    break;
                case 2:
                    viewAllPolicies();
                    break;
                case 3:
                    updatePolicy(scanner);
                    break;
                case 4:
                    deletePolicy(scanner);
                    break;
                case 5:
                    searchPolicies(scanner);
                    break;
                case 6:
                    filterPolicies(scanner);
                    break;
                case 7:
                    running = false;
                    System.out.println("Exiting...");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void addPolicy(Scanner scanner) {
        System.out.println("\n--- Add New Policy ---");

        System.out.print("Policy Holder Name: ");
        String name = scanner.nextLine();

        System.out.print("Policy Type (LIFE/HEALTH/VEHICLE/PROPERTY): ");
        String typeStr = scanner.nextLine().toUpperCase();
        PolicyType type;
        try {
            type = PolicyType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid policy type.");
            return;
        }

        System.out.print("Premium Amount: ");
        BigDecimal premium = scanner.nextBigDecimal();
        scanner.nextLine(); // consume newline

        System.out.print("Start Date (yyyy-MM-dd): ");
        String startDateStr = scanner.nextLine();
        LocalDate startDate;
        try {
            startDate = LocalDate.parse(startDateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        System.out.print("End Date (yyyy-MM-dd): ");
        String endDateStr = scanner.nextLine();
        LocalDate endDate;
        try {
            endDate = LocalDate.parse(endDateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        if (name.trim().isEmpty() || premium.compareTo(BigDecimal.ZERO) <= 0 || startDate.isAfter(endDate)) {
            System.out.println("Invalid input. Please check the fields.");
            return;
        }

        Policy policy = new Policy(nextId++, name, type, premium, startDate, endDate);
        policies.add(policy);
        policyMap.put(policy.getId(), policy);

        System.out.println("Policy added successfully with ID: " + policy.getId());
    }

    private static void viewAllPolicies() {
        System.out.println("\n--- All Policies ---");
        if (policies.isEmpty()) {
            System.out.println("No policies found.");
            return;
        }

        for (Policy policy : policies) {
            System.out.println(policy);
        }
    }

    private static void updatePolicy(Scanner scanner) {
        System.out.print("Enter Policy ID to update: ");
        long id = scanner.nextLong();
        scanner.nextLine();

        Policy policy = policyMap.get(id);
        if (policy == null) {
            System.out.println("Policy not found.");
            return;
        }

        System.out.println("Current policy: " + policy);

        System.out.print("New Policy Holder Name: ");
        String name = scanner.nextLine();

        System.out.print("New Policy Type (LIFE/HEALTH/VEHICLE/PROPERTY): ");
        String typeStr = scanner.nextLine().toUpperCase();
        PolicyType type;
        try {
            type = PolicyType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid policy type.");
            return;
        }

        System.out.print("New Premium Amount: ");
        BigDecimal premium = scanner.nextBigDecimal();
        scanner.nextLine();

        System.out.print("New Start Date (yyyy-MM-dd): ");
        String startDateStr = scanner.nextLine();
        LocalDate startDate;
        try {
            startDate = LocalDate.parse(startDateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        System.out.print("New End Date (yyyy-MM-dd): ");
        String endDateStr = scanner.nextLine();
        LocalDate endDate;
        try {
            endDate = LocalDate.parse(endDateStr);
        } catch (Exception e) {
            System.out.println("Invalid date format.");
            return;
        }

        if (name.trim().isEmpty() || premium.compareTo(BigDecimal.ZERO) <= 0 || startDate.isAfter(endDate)) {
            System.out.println("Invalid input.");
            return;
        }

        policy.setPolicyHolderName(name);
        policy.setPolicyType(type);
        policy.setPremiumAmount(premium);
        policy.setStartDate(startDate);
        policy.setEndDate(endDate);

        System.out.println("Policy updated successfully.");
    }

    private static void deletePolicy(Scanner scanner) {
        System.out.print("Enter Policy ID to delete: ");
        long id = scanner.nextLong();
        scanner.nextLine();

        Policy policy = policyMap.remove(id);
        if (policy != null) {
            policies.remove(policy);
            System.out.println("Policy deleted successfully.");
        } else {
            System.out.println("Policy not found.");
        }
    }

    private static void searchPolicies(Scanner scanner) {
        System.out.print("Enter name to search: ");
        String name = scanner.nextLine().toLowerCase();

        List<Policy> results = new ArrayList<>();
        for (Policy policy : policies) {
            if (policy.getPolicyHolderName().toLowerCase().contains(name)) {
                results.add(policy);
            }
        }

        System.out.println("\n--- Search Results ---");
        if (results.isEmpty()) {
            System.out.println("No policies found.");
        } else {
            for (Policy policy : results) {
                System.out.println(policy);
            }
        }
    }

    private static void filterPolicies(Scanner scanner) {
        System.out.print("Enter status to filter (ACTIVE/EXPIRED/CANCELLED): ");
        String statusStr = scanner.nextLine().toUpperCase();
        PolicyStatus status;
        try {
            status = PolicyStatus.valueOf(statusStr);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid status.");
            return;
        }

        List<Policy> results = new ArrayList<>();
        for (Policy policy : policies) {
            if (policy.getStatus() == status) {
                results.add(policy);
            }
        }

        System.out.println("\n--- Filtered Results ---");
        if (results.isEmpty()) {
            System.out.println("No policies found.");
        } else {
            for (Policy policy : results) {
                System.out.println(policy);
            }
        }
    }

    // Inner classes for console version
    enum PolicyType {
        LIFE, HEALTH, VEHICLE, PROPERTY
    }

    enum PolicyStatus {
        ACTIVE, EXPIRED, CANCELLED
    }

    static class Policy {
        private long id;
        private String policyHolderName;
        private PolicyType policyType;
        private BigDecimal premiumAmount;
        private LocalDate startDate;
        private LocalDate endDate;
        private PolicyStatus status;
        private LocalDate createdDate;

        public Policy(long id, String policyHolderName, PolicyType policyType, BigDecimal premiumAmount,
                     LocalDate startDate, LocalDate endDate) {
            this.id = id;
            this.policyHolderName = policyHolderName;
            this.policyType = policyType;
            this.premiumAmount = premiumAmount;
            this.startDate = startDate;
            this.endDate = endDate;
            this.createdDate = LocalDate.now();
            updateStatus();
        }

        private void updateStatus() {
            LocalDate today = LocalDate.now();
            if (endDate.isBefore(today)) {
                status = PolicyStatus.EXPIRED;
            } else {
                status = PolicyStatus.ACTIVE;
            }
        }

        // Getters and setters
        public long getId() { return id; }
        public String getPolicyHolderName() { return policyHolderName; }
        public void setPolicyHolderName(String policyHolderName) { this.policyHolderName = policyHolderName; }
        public PolicyType getPolicyType() { return policyType; }
        public void setPolicyType(PolicyType policyType) { this.policyType = policyType; updateStatus(); }
        public BigDecimal getPremiumAmount() { return premiumAmount; }
        public void setPremiumAmount(BigDecimal premiumAmount) { this.premiumAmount = premiumAmount; }
        public LocalDate getStartDate() { return startDate; }
        public void setStartDate(LocalDate startDate) { this.startDate = startDate; updateStatus(); }
        public LocalDate getEndDate() { return endDate; }
        public void setEndDate(LocalDate endDate) { this.endDate = endDate; updateStatus(); }
        public PolicyStatus getStatus() { return status; }
        public LocalDate getCreatedDate() { return createdDate; }

        @Override
        public String toString() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            return String.format("ID: %d, Name: %s, Type: %s, Premium: $%.2f, Start: %s, End: %s, Status: %s, Created: %s",
                    id, policyHolderName, policyType, premiumAmount, startDate.format(formatter),
                    endDate.format(formatter), status, createdDate.format(formatter));
        }
    }
}