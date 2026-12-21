package com.event.session;

import java.util.HashSet;
import java.util.Set;

public class Session {

    private final String id;
    private final String title;
    private final int capacity;
    private final Set<String> registered = new HashSet<>();

    public Session(String id, String title, int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than zero.");
        }
        this.id = id;
        this.title = title;
        this.capacity = capacity;
    }

    public RegistrationStatus register(String participantId) {
        if (registered.contains(participantId)) {
            return RegistrationStatus.DUPLICATE;
        }
        if (registered.size() >= capacity) {
            return RegistrationStatus.SESSION_FULL;
        }
        registered.add(participantId);
        return RegistrationStatus.CONFIRMED;
    }

    public int getRegisteredCount() {
        return registered.size();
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
