package com.event.session;


import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    private final Set<String> registeredParticipantIds = new HashSet<>();
    private final ReentrantLock lock = new ReentrantLock();

    public Session(String id, String title, int capacity) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Session id is required.");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.id = id;
        this.title = title;
        this.capacity = capacity;
    }

    public RegistrationStatus register(String participantId) {
        lock.lock();
        try {
            if (registeredParticipantIds.contains(participantId)) {
                return RegistrationStatus.DUPLICATE;
            }
            if (registeredParticipantIds.size() >= capacity) {
                return RegistrationStatus.SESSION_FULL;
            }
            registeredParticipantIds.add(participantId);
            return RegistrationStatus.CONFIRMED;
        } finally {
            lock.unlock();
        }
    }

    public int getRegisteredCount() {
        lock.lock();
        try {
            return registeredParticipantIds.size();
        } finally {
            lock.unlock();
        }
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }
}
