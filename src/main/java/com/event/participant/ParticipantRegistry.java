package com.event.participant;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class ParticipantRegistry {

    private final Map<String, Participant> participants = new ConcurrentHashMap<>();

    public void register(Participant participant) {
        if (participant == null) {
            throw new IllegalArgumentException("Participant cannot be null.");
        }
        participants.putIfAbsent(participant.getId(), participant);
    }

    public Optional<Participant> findById(String id) {
        return Optional.ofNullable(participants.get(id));
    }

    public int count() {
        return participants.size();
    }
}
