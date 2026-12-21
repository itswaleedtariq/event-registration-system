package com.event.participant;

import java.util.Objects;

public final class Participant {

    private final String id;
    private final String name;
    private final String email;

    public Participant(String id, String name, String email) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Participant id is required.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Participant name is required.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("A valid email is required.");
        }
        this.id = id;
        this.name = name;
        this.email = email;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Participant)) {
            return false;
        }
        return id.equals(((Participant) other).id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
