package com.event.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SessionTest {

    private Session session;

    @BeforeEach
    void setUp() {
        session = new Session("AI101", "AI in Practice", 2);
    }

    @Test
    void shouldConfirmValidRegistration() {
        assertEquals(RegistrationStatus.CONFIRMED, session.register("P1"));
        assertEquals(1, session.getRegisteredCount());
    }

    @Test
    void shouldRejectDuplicateRegistration() {
        session.register("P1");

        assertEquals(RegistrationStatus.DUPLICATE, session.register("P1"));
        assertEquals(1, session.getRegisteredCount());
    }

    @Test
    void shouldAcceptRegistrationUpToCapacity() {
        assertEquals(RegistrationStatus.CONFIRMED, session.register("P1"));
        assertEquals(RegistrationStatus.CONFIRMED, session.register("P2"));
    }

    @Test
    void shouldRejectRegistrationWhenSessionIsFull() {
        session.register("P1");
        session.register("P2");

        assertEquals(RegistrationStatus.SESSION_FULL, session.register("P3"));
        assertEquals(2, session.getRegisteredCount());
    }

    @Test
    void shouldRejectInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new Session("S1", "Test", 0));
        assertThrows(IllegalArgumentException.class, () -> new Session("S1", "Test", -1));
    }

    @Test
    void shouldNeverExceedCapacityUnderConcurrentRegistrations() throws InterruptedException {
        Session popularSession = new Session("CLD201", "Cloud Native Java", 10);
        ExecutorService executor = Executors.newFixedThreadPool(8);
        CountDownLatch startSignal = new CountDownLatch(1);
        AtomicInteger confirmed = new AtomicInteger();

        for (int i = 1; i <= 100; i++) {
            String participantId = "P" + i;
            executor.execute(() -> {
                try {
                    startSignal.await();
                    if (popularSession.register(participantId) == RegistrationStatus.CONFIRMED) {
                        confirmed.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        startSignal.countDown();
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS));

        assertEquals(10, confirmed.get());
        assertEquals(10, popularSession.getRegisteredCount());
    }
}
