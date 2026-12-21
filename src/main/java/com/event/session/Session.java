package com.event.session;

public class Session {

    private final String id;
    private final String title;
    private final int capacity;

    public Session(String id, String title, int capacity) {
        this.id = id;
        this.title = title;
        this.capacity = capacity;
    }

    public RegistrationStatus register(String participantId) {
        return RegistrationStatus.CONFIRMED;
    }

    public int getRegisteredCount() {
        return 0;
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
