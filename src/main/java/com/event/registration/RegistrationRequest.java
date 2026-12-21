package com.event.registration;

import com.event.participant.Participant;

public final class RegistrationRequest {

    private final Participant participant;
    private final String sessionId;

    public RegistrationRequest(Participant participant, String sessionId) {
        if (participant == null) {
            throw new IllegalArgumentException("Participant is required.");
        }
        if (sessionId == null || sessionId.isBlank()) {
            throw new IllegalArgumentException("Session id is required.");
        }
        this.participant = participant;
        this.sessionId = sessionId;
    }

    public Participant getParticipant() {
        return participant;
    }

    public String getSessionId() {
        return sessionId;
    }
}
