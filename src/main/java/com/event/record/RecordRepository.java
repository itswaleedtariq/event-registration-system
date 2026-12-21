package com.event.record;

import com.event.session.RegistrationStatus;

import java.util.List;

public interface RecordRepository {

    void save(RegistrationRecord registrationRecord);

    List<RegistrationRecord> findAll();

    long countByStatus(RegistrationStatus status);
}
