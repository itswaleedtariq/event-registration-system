package com.event.participant;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParticipantTest {

    @Test
    void shouldCreateValidParticipant() {
        Participant participant = new Participant("P1", "Ali", "ali@giki.edu.pk");

        assertEquals("P1", participant.getId());
        assertEquals("Ali", participant.getName());
    }

    @Test
    void shouldRejectBlankName() {
        assertThrows(IllegalArgumentException.class,
                () -> new Participant("P1", " ", "ali@giki.edu.pk"));
    }

    @Test
    void shouldRejectInvalidEmail() {
        assertThrows(IllegalArgumentException.class,
                () -> new Participant("P1", "Ali", "ali.giki.edu.pk"));
    }

    @Test
    void shouldStoreParticipantOnlyOnceInRegistry() {
        ParticipantRegistry registry = new ParticipantRegistry();

        registry.register(new Participant("P1", "Ali", "ali@giki.edu.pk"));
        registry.register(new Participant("P1", "Ali", "ali@giki.edu.pk"));

        assertEquals(1, registry.count());
    }
}
