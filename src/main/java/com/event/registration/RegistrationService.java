package com.event.registration;

import com.event.participant.ParticipantRegistry;
import com.event.record.RecordRepository;
import com.event.record.RegistrationRecord;
import com.event.session.Session;
import com.event.session.RegistrationStatus;
import com.event.session.SessionManager;

import java.util.Optional;

public class RegistrationService {

    private final ParticipantRegistry participantRegistry;
    private final SessionManager sessionManager;
    private final RecordRepository recordRepository;

    public RegistrationService(ParticipantRegistry participantRegistry,
                               SessionManager sessionManager,
                               RecordRepository recordRepository) {
        this.participantRegistry = participantRegistry;
        this.sessionManager = sessionManager;
        this.recordRepository = recordRepository;
    }

    public RegistrationRecord register(RegistrationRequest request) {
        participantRegistry.register(request.getParticipant());
        String participantId = request.getParticipant().getId();

        Optional<Session> session = sessionManager.findById(request.getSessionId());
        RegistrationStatus status = session
                .map(found -> found.register(participantId))
                .orElse(RegistrationStatus.SESSION_NOT_FOUND);

        RegistrationRecord registrationRecord = new RegistrationRecord(
                participantId, request.getSessionId(), status,
                Thread.currentThread().getName());
        recordRepository.save(registrationRecord);
        return registrationRecord;
    }
}
