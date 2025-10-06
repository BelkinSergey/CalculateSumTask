package com.belkin.javacore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class DataProcessor {
    private final ExecutorService executorService;
    private final Map<String, Integer> taskResults;
    private final AtomicInteger taskCounter;
    private final AtomicInteger activeTasks;

    public DataProcessor(int numberOfThreads) {
        this.executorService = Executors.newFixedThreadPool(numberOfThreads);
        this.taskResults = new HashMap<>();
        this.taskCounter = new AtomicInteger(1);
        this.activeTasks = new AtomicInteger(0);
    }

    public void submitTask(List<Integer> numbers) {
        String taskName = "task " + taskCounter.getAndIncrement();
        activeTasks.incrementAndGet();
        CalculateSumTask task = new CalculateSumTask(numbers, taskName);
        CompletableFuture<Integer> taskFuture = CompletableFuture.supplyAsync(task::call, executorService);
        taskFuture.thenAccept(result -> {
            synchronized (taskResults) {
                taskResults.put(taskName, result);
            }
            activeTasks.decrementAndGet();
        });
    }

    public Optional<Integer> getTaskResult(String taskName) {
        synchronized (taskResults) {
            return Optional.ofNullable(taskResults.get(taskName));
        }
    }

    public int getActiveTasksCount() {
        return activeTasks.get();
    }

    public void shutdown() {
        executorService.shutdown();
        try {
            boolean isTerminated = executorService.awaitTermination(10, TimeUnit.MILLISECONDS);
            if (!isTerminated) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdown();
            Thread.currentThread().interrupt();
        }
    }
}
