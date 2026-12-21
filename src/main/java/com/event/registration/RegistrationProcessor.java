package com.event.registration;

import com.event.record.RegistrationRecord;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class RegistrationProcessor {

    private static final PendingRegistration STOP_SIGNAL = new PendingRegistration(null, null);

    private final BlockingQueue<PendingRegistration> queue;
    private final ExecutorService workers;
    private final RegistrationService registrationService;
    private final int workerCount;

    public RegistrationProcessor(RegistrationService registrationService,
                                 int workerCount, int queueCapacity) {
        this.registrationService = registrationService;
        this.workerCount = workerCount;
        this.queue = new LinkedBlockingQueue<>(queueCapacity);
        this.workers = Executors.newFixedThreadPool(workerCount, namedThreads());
    }

    public void start() {
        for (int i = 0; i < workerCount; i++) {
            workers.execute(this::consume);
        }
    }

    public CompletableFuture<RegistrationRecord> submit(RegistrationRequest request) {
        CompletableFuture<RegistrationRecord> result = new CompletableFuture<>();
        try {
            queue.put(new PendingRegistration(request, result));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            result.completeExceptionally(e);
        }
        return result;
    }

    public void shutdown() throws InterruptedException {
        for (int i = 0; i < workerCount; i++) {
            queue.put(STOP_SIGNAL);
        }
        workers.shutdown();
        if (!workers.awaitTermination(10, TimeUnit.SECONDS)) {
            workers.shutdownNow();
        }
    }

    private void consume() {
        try {
            while (true) {
                PendingRegistration pending = queue.take();
                if (pending == STOP_SIGNAL) {
                    return;
                }
                process(pending);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void process(PendingRegistration pending) {
        try {
            pending.result.complete(registrationService.register(pending.request));
        } catch (RuntimeException e) {
            pending.result.completeExceptionally(e);
        }
    }

    private static ThreadFactory namedThreads() {
        AtomicInteger counter = new AtomicInteger(1);
        return task -> new Thread(task, "worker-" + counter.getAndIncrement());
    }

    private static final class PendingRegistration {
        private final RegistrationRequest request;
        private final CompletableFuture<RegistrationRecord> result;

        private PendingRegistration(RegistrationRequest request,
                                    CompletableFuture<RegistrationRecord> result) {
            this.request = request;
            this.result = result;
        }
    }
}
