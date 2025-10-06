package com.belkin.javacore;

import java.util.List;
import java.util.concurrent.Callable;

public class CalculateSumTask implements Callable<Integer> {
    private final List<Integer> numbers;
    private final String taskName;

    public CalculateSumTask(List<Integer> numbers, String taskName) {
        this.numbers = numbers;
        this.taskName = taskName;
    }

    @Override
    public Integer call() {
        System.out.println("Задача: " + taskName + " | Поток: " + Thread.currentThread().getName());
        int sum = 0;
        try {
            Thread.sleep(200);

            for (int num : numbers) {
                sum += num;
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Поток был прерван.");
        }
        return sum;
    }
}