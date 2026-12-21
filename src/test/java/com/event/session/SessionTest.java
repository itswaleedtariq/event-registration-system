package com.event.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
}
