package com.event;

import com.event.participant.Participant;
import com.event.participant.ParticipantRegistry;
import com.event.record.InMemoryRecordRepository;
import com.event.record.RecordRepository;
import com.event.record.RegistrationRecord;
import com.event.registration.RegistrationProcessor;
import com.event.registration.RegistrationRequest;
import com.event.registration.RegistrationService;
import com.event.session.RegistrationStatus;
import com.event.session.Session;
import com.event.session.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class App {

    public static void main(String[] args) throws Exception {
        SessionManager sessionManager = new SessionManager();
        sessionManager.addSession(new Session("AI101", "AI in Practice", 3));
        sessionManager.addSession(new Session("CLD201", "Cloud Native Java", 2));

        RecordRepository recordRepository = new InMemoryRecordRepository();
        RegistrationService registrationService = new RegistrationService(
                new ParticipantRegistry(), sessionManager, recordRepository);
        RegistrationProcessor processor = new RegistrationProcessor(registrationService, 3, 5);
        processor.start();

        List<RegistrationRequest> requests = buildRequests();
        ExecutorService producers = Executors.newFixedThreadPool(4);
        List<CompletableFuture<RegistrationRecord>> futures = new ArrayList<>();

        System.out.println("Submitting " + requests.size() + " registration requests concurrently...");
        for (RegistrationRequest request : requests) {
            CompletableFuture<RegistrationRecord> future = CompletableFuture
                    .supplyAsync(() -> processor.submit(request), producers)
                    .thenCompose(result -> result)
                    .whenComplete((saved, error) -> {
                        if (saved != null) {
                            System.out.println("Processed " + saved);
                        }
                    });
            futures.add(future);
        }

        CompletableFuture.allOf(futures.toArray(new CompletableFuture<?>[0])).join();
        producers.shutdown();
        processor.shutdown();

        printSummary(sessionManager, recordRepository);
    }

    private static List<RegistrationRequest> buildRequests() {
        List<RegistrationRequest> requests = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            Participant participant = new Participant("P" + i, "Participant " + i, "p" + i + "@giki.edu.pk");
            requests.add(new RegistrationRequest(participant, "AI101"));
            requests.add(new RegistrationRequest(participant, "CLD201"));
        }
        Participant repeated = new Participant("P1", "Participant 1", "p1@giki.edu.pk");
        requests.add(new RegistrationRequest(repeated, "AI101"));
        requests.add(new RegistrationRequest(repeated, "SEC999"));
        return requests;
    }

    private static void printSummary(SessionManager sessionManager, RecordRepository recordRepository) {
        System.out.println();
        System.out.println("===== Session Capacity =====");
        for (Session session : sessionManager.getAllSessions()) {
            System.out.println(session.getId() + " (" + session.getTitle() + "): "
                    + session.getRegisteredCount() + "/" + session.getCapacity());
        }
        System.out.println();
        System.out.println("===== Registration Records =====");
        for (RegistrationStatus status : RegistrationStatus.values()) {
            System.out.println(status + ": " + recordRepository.countByStatus(status));
        }
        System.out.println("Total records: " + recordRepository.findAll().size());
    }
}
