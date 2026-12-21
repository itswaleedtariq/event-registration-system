package com.event.record;

import com.event.session.RegistrationStatus;

import java.time.LocalDateTime;

public final class RegistrationRecord {

    private final String participantId;
    private final String sessionId;
    private final RegistrationStatus status;
    private final String processedBy;
    private final LocalDateTime timestamp;

    public RegistrationRecord(String participantId, String sessionId,
                              RegistrationStatus status, String processedBy) {
        this.participantId = participantId;
        this.sessionId = sessionId;
        this.status = status;
        this.processedBy = processedBy;
        this.timestamp = LocalDateTime.now();
    }

    public String getParticipantId() {
        return participantId;
    }

    public String getSessionId() {
        return sessionId;
    }

    public RegistrationStatus getStatus() {
        return status;
    }

    public String getProcessedBy() {
        return processedBy;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("%-5s -> %-6s : %-17s [%s]",
                participantId, sessionId, status, processedBy);
    }
}
