package com.event.record;

import com.event.session.RegistrationStatus;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryRecordRepository implements RecordRepository {

    private final List<RegistrationRecord> records = new CopyOnWriteArrayList<>();

    @Override
    public void save(RegistrationRecord registrationRecord) {
        records.add(registrationRecord);
    }

    @Override
    public List<RegistrationRecord> findAll() {
        return List.copyOf(records);
    }

    @Override
    public long countByStatus(RegistrationStatus status) {
        return records.stream()
                .filter(registrationRecord -> registrationRecord.getStatus() == status)
                .count();
    }
}
