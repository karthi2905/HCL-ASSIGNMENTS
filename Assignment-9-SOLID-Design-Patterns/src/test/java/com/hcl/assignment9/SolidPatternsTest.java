package com.hcl.assignment9;

import com.hcl.assignment9.after.EmailSender;
import com.hcl.assignment9.after.InMemoryUserRepository;
import com.hcl.assignment9.after.User;
import com.hcl.assignment9.after.UserRegistrationService;
import com.hcl.assignment9.after.UserValidator;
import com.hcl.assignment9.patterns.DiscountStrategyFactory;
import com.hcl.assignment9.patterns.EnrollmentReport;
import com.hcl.assignment9.patterns.LegacySmtpAdapter;
import com.hcl.assignment9.patterns.LegacySmtpClient;
import com.hcl.assignment9.strategy.EarlyBirdDiscountStrategy;
import com.hcl.assignment9.strategy.RegularDiscountStrategy;
import com.hcl.assignment9.strategy.ScholarshipDiscountStrategy;
import com.hcl.assignment9.strategy.TuitionFeeService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SolidPatternsTest {

    @Test
    void registrationServicePersistsAndSendsEmailViaInjectedAbstractions() {
        List<String> sentEmails = new ArrayList<>();
        EmailSender fakeEmailSender = (to, subject, body) -> sentEmails.add(to + ":" + subject);
        InMemoryUserRepository repository = new InMemoryUserRepository();
        UserRegistrationService service =
                new UserRegistrationService(new UserValidator(), repository, fakeEmailSender);

        User user = service.register("Karthikeyan R", "KARTHIKEYAN.R@HCL.EDU", "StrongPass#9");

        assertEquals("karthikeyan.r@hcl.edu", user.email());
        assertEquals(1, repository.count());
        assertTrue(repository.findByEmail("karthikeyan.r@hcl.edu").isPresent());
        assertEquals(List.of("karthikeyan.r@hcl.edu:Welcome to HCL Student Portal"), sentEmails);
    }

    @Test
    void invalidRegistrationDoesNotPersistOrSendEmail() {
        List<String> sentEmails = new ArrayList<>();
        EmailSender fakeEmailSender = (to, subject, body) -> sentEmails.add(to);
        InMemoryUserRepository repository = new InMemoryUserRepository();
        UserRegistrationService service =
                new UserRegistrationService(new UserValidator(), repository, fakeEmailSender);

        assertThrows(IllegalArgumentException.class,
                () -> service.register("A", "invalid-email", "short"));
        assertEquals(0, repository.count());
        assertTrue(sentEmails.isEmpty());
    }

    @Test
    void duplicateEmailIsRejected() {
        InMemoryUserRepository repository = new InMemoryUserRepository();
        EmailSender noOpEmail = (to, subject, body) -> {};
        UserRegistrationService service =
                new UserRegistrationService(new UserValidator(), repository, noOpEmail);

        service.register("Karthikeyan R", "k@hcl.edu", "Password123");
        assertThrows(IllegalStateException.class,
                () -> service.register("Another", "k@hcl.edu", "Password123"));
    }

    @Test
    void strategyImplementationsCalculateExpectedFees() {
        assertEquals(100_000.0, new TuitionFeeService(new RegularDiscountStrategy()).calculateFinalFee(100_000.0), 0.01);
        assertEquals(90_000.0, new TuitionFeeService(new EarlyBirdDiscountStrategy()).calculateFinalFee(100_000.0), 0.01);
        assertEquals(75_000.0, new TuitionFeeService(new ScholarshipDiscountStrategy()).calculateFinalFee(100_000.0), 0.01);
    }

    @Test
    void factoryRejectsUnknownTierAndResolvesKnownTiers() {
        assertInstanceOf(ScholarshipDiscountStrategy.class, DiscountStrategyFactory.create("scholarship"));
        assertInstanceOf(EarlyBirdDiscountStrategy.class, DiscountStrategyFactory.create("EARLY_BIRD"));
        assertInstanceOf(RegularDiscountStrategy.class, DiscountStrategyFactory.create(null));
        assertThrows(IllegalArgumentException.class, () -> DiscountStrategyFactory.create("VIP"));
    }

    @Test
    void adapterForwardsEmailToLegacyClientAndBuilderBuildsImmutableReport() {
        List<String> captured = new ArrayList<>();
        LegacySmtpClient legacyClient = new LegacySmtpClient() {
            @Override
            public void transmit(String recipientAddress, String header, String payload) {
                captured.add(recipientAddress + "|" + header);
            }
        };
        new LegacySmtpAdapter(legacyClient).send("a@hcl.edu", "Hi", "Welcome");
        assertEquals(List.of("a@hcl.edu|Hi"), captured);

        EnrollmentReport report = EnrollmentReport.builder("Karthikeyan R", "CSE")
                .semester(6)
                .tuitionFee(75_000.0)
                .courses(List.of("SOLID", "Web"))
                .build();
        assertTrue(report.summary().contains("75000.00"));
        assertThrows(IllegalArgumentException.class,
                () -> EnrollmentReport.builder("X", "CSE").semester(9).build());
    }
}
