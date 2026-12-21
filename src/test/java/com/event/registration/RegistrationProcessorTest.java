package com.event.registration;

import com.event.participant.Participant;
import com.event.participant.ParticipantRegistry;
import com.event.record.InMemoryRecordRepository;
import com.event.record.RegistrationRecord;
import com.event.session.RegistrationStatus;
import com.event.session.Session;
import com.event.session.SessionManager;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RegistrationProcessorTest {

    @Test
    void shouldProcessConcurrentRequestsWithoutExceedingCapacity() throws Exception {
        SessionManager sessionManager = new SessionManager();
        Session session = new Session("AI101", "AI in Practice", 20);
        sessionManager.addSession(session);
        InMemoryRecordRepository repository = new InMemoryRecordRepository();
        RegistrationService service = new RegistrationService(
                new ParticipantRegistry(), sessionManager, repository);
        RegistrationProcessor processor = new RegistrationProcessor(service, 4, 10);
        processor.start();

        List<CompletableFuture<RegistrationRecord>> futures = new ArrayList<>();
        for (int i = 1; i <= 50; i++) {
            Participant participant = new Participant("P" + i, "Name " + i, "p" + i + "@giki.edu.pk");
            RegistrationRequest request = new RegistrationRequest(participant, "AI101");
            futures.add(CompletableFuture.supplyAsync(() -> processor.submit(request))
                    .thenCompose(result -> result));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture<?>[0]))
                .get(10, TimeUnit.SECONDS);
        processor.shutdown();

        assertEquals(20, session.getRegisteredCount());
        assertEquals(20, repository.countByStatus(RegistrationStatus.CONFIRMED));
        assertEquals(30, repository.countByStatus(RegistrationStatus.SESSION_FULL));
        assertEquals(50, repository.findAll().size());
    }
}
