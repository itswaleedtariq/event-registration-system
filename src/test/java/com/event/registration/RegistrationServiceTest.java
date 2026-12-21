package com.event.registration;

import com.event.participant.Participant;
import com.event.participant.ParticipantRegistry;
import com.event.record.InMemoryRecordRepository;
import com.event.record.RegistrationRecord;
import com.event.session.RegistrationStatus;
import com.event.session.Session;
import com.event.session.SessionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistrationServiceTest {

    private RegistrationService service;
    private InMemoryRecordRepository repository;

    @BeforeEach
    void setUp() {
        SessionManager sessionManager = new SessionManager();
        sessionManager.addSession(new Session("AI101", "AI in Practice", 1));
        repository = new InMemoryRecordRepository();
        service = new RegistrationService(new ParticipantRegistry(), sessionManager, repository);
    }

    @Test
    void shouldCreateConfirmedRecordForValidRegistration() {
        RegistrationRecord saved = service.register(request("P1", "AI101"));

        assertEquals(RegistrationStatus.CONFIRMED, saved.getStatus());
        assertEquals(1, repository.findAll().size());
    }

    @Test
    void shouldRecordDuplicateRegistration() {
        service.register(request("P1", "AI101"));

        RegistrationRecord saved = service.register(request("P1", "AI101"));

        assertEquals(RegistrationStatus.DUPLICATE, saved.getStatus());
    }

    @Test
    void shouldRecordSessionFullWhenCapacityReached() {
        service.register(request("P1", "AI101"));

        RegistrationRecord saved = service.register(request("P2", "AI101"));

        assertEquals(RegistrationStatus.SESSION_FULL, saved.getStatus());
    }

    @Test
    void shouldRecordUnknownSession() {
        RegistrationRecord saved = service.register(request("P1", "NOPE"));

        assertEquals(RegistrationStatus.SESSION_NOT_FOUND, saved.getStatus());
    }

    private RegistrationRequest request(String participantId, String sessionId) {
        Participant participant = new Participant(participantId, "Name " + participantId,
                participantId + "@giki.edu.pk");
        return new RegistrationRequest(participant, sessionId);
    }
}
