package com.hcl.assignment9;

import com.hcl.assignment9.after.ConsoleEmailSender;
import com.hcl.assignment9.after.EmailSender;
import com.hcl.assignment9.after.InMemoryUserRepository;
import com.hcl.assignment9.after.User;
import com.hcl.assignment9.after.UserRegistrationService;
import com.hcl.assignment9.after.UserRepository;
import com.hcl.assignment9.after.UserValidator;
import com.hcl.assignment9.before.UserRegistrationManager;
import com.hcl.assignment9.patterns.DiscountStrategyFactory;
import com.hcl.assignment9.patterns.EnrollmentReport;
import com.hcl.assignment9.patterns.LegacySmtpAdapter;
import com.hcl.assignment9.patterns.LegacySmtpClient;
import com.hcl.assignment9.strategy.DiscountStrategy;
import com.hcl.assignment9.strategy.EarlyBirdDiscountStrategy;
import com.hcl.assignment9.strategy.RegularDiscountStrategy;
import com.hcl.assignment9.strategy.ScholarshipDiscountStrategy;
import com.hcl.assignment9.strategy.TuitionFeeService;

import java.util.List;

/**
 * Console runner demonstrating all Assignment 9 requirements:
 *  1. SRP violation (before) vs refactored collaborators (after)
 *  2. Strategy pattern with interchangeable discount algorithms
 *  3. Constructor injection depending on abstractions
 *  4. Factory, Adapter, Repository, and Builder pattern examples
 */
public class SolidPatternsDemoApp {

    public static void main(String[] args) {
        System.out.println("====================================================================");
        System.out.println(" ASSIGNMENT 9: SOLID PRINCIPLES AND DESIGN PATTERNS");
        System.out.println("====================================================================");

        // 1. BEFORE: Monolithic class violating SRP
        System.out.println("\n=== 1. BEFORE Refactoring (SRP Violation) ===");
        UserRegistrationManager legacyManager = new UserRegistrationManager();
        legacyManager.registerUser("Aarav Sharma", "aarav@hcl.edu", "Secret@123");
        System.out.println("Legacy DB user count: " + legacyManager.countUsers());

        // 2. AFTER: Refactored with SRP + Constructor Injection (DIP)
        System.out.println("\n=== 2. AFTER Refactoring (SRP + Constructor Injection) ===");
        UserValidator validator = new UserValidator();
        UserRepository repository = new InMemoryUserRepository();
        EmailSender emailSender = new ConsoleEmailSender();

        UserRegistrationService registrationService =
                new UserRegistrationService(validator, repository, emailSender);
        User saved = registrationService.register("Karthikeyan R", "karthikeyan.r@hcl.edu", "StrongPass#9");
        System.out.println("Registered: " + saved.name() + " | Email: " + saved.email()
                + " | Hash: " + saved.passwordHash() + " | Repo count: " + repository.count());

        // Verify validation failure without touching DB or email
        try {
            registrationService.register("A", "bad-email", "123");
        } catch (IllegalArgumentException ex) {
            System.out.println("Validation blocked invalid input: " + ex.getMessage());
        }

        // 3. Strategy Pattern + Constructor Injection
        System.out.println("\n=== 3. Strategy Pattern (Interchangeable Discount Algorithms) ===");
        double baseFee = 100_000.0;
        List<DiscountStrategy> strategies = List.of(
                new RegularDiscountStrategy(),
                new EarlyBirdDiscountStrategy(),
                new ScholarshipDiscountStrategy()
        );
        for (DiscountStrategy strategy : strategies) {
            TuitionFeeService feeService = new TuitionFeeService(strategy);
            System.out.printf("Base: INR %,.2f | Strategy: %-24s | Final: INR %,.2f%n",
                    baseFee, feeService.activePolicy(), feeService.calculateFinalFee(baseFee));
        }

        // 4. Factory, Adapter, Repository & Builder Use Cases
        System.out.println("\n=== 4. Factory, Adapter, Repository & Builder Demos ===");
        DiscountStrategy factoryStrategy = DiscountStrategyFactory.create("SCHOLARSHIP");
        double scholarshipFee = new TuitionFeeService(factoryStrategy).calculateFinalFee(baseFee);
        System.out.printf("[FACTORY] tier=SCHOLARSHIP -> %s | Fee=INR %,.2f%n",
                factoryStrategy.name(), scholarshipFee);

        EmailSender adaptedMailer = new LegacySmtpAdapter(new LegacySmtpClient());
        UserRegistrationService adaptedService =
                new UserRegistrationService(validator, repository, adaptedMailer);
        adaptedService.register("Divya Nair", "divya.nair@hcl.edu", "SecurePass@21");

        EnrollmentReport report = EnrollmentReport.builder("Karthikeyan R", "CSE")
                .semester(6)
                .tuitionFee(scholarshipFee)
                .courses(List.of("SOLID Design", "Web Technologies", "Database Systems"))
                .scholarshipNote("Merit Scholarship Applied (25%)")
                .build();
        System.out.println("[BUILDER] " + report.summary());
        System.out.println("[REPOSITORY] Total persisted users in InMemoryUserRepository: " + repository.count());

        System.out.println("\n====================================================================");
        System.out.println(" ASSIGNMENT 9 DEMO COMPLETED SUCCESSFULLY");
        System.out.println("====================================================================");
    }
}
