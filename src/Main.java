import com.belkin.javacore.DataProcessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class Main {
    public static void main(String[] args) {
        DataProcessor dataProcessor = new DataProcessor(10);
        Random random = new Random();
        for (int i = 0; i < 100; i++) {
            List<Integer> numbers = new ArrayList<>();
            for (int j = 0; j < 5; j++) {
                numbers.add(random.nextInt(100));
            }
            dataProcessor.submitTask(numbers);
        }
        while (dataProcessor.getActiveTasksCount() > 0) {
            System.out.println("Активных задач: " + dataProcessor.getActiveTasksCount());
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("Все задачи завершены!");

        for (int i = 0; i < 100; i++) {
            String taskName = "task " + i;
            Optional<Integer> result = dataProcessor.getTaskResult(taskName);
            if (result.isPresent()) {
                System.out.println(taskName + ": " + result.get());
            } else {
                System.out.println(taskName + ": результат отсутствует");
            }
        }
        dataProcessor.shutdown();
        testWithSingleThread();
    }

    public static void testWithSingleThread() {
        System.out.println("\n=== Тестирование с 1 потоком ===");
        DataProcessor singleThreadProcessor = new DataProcessor(1);
        for (int i = 0; i < 5; i++) {
            List<Integer> numbers = List.of(1, 2, 3, 4, 5);
            singleThreadProcessor.submitTask(numbers);
        }
        while (singleThreadProcessor.getActiveTasksCount() > 0) {
            System.out.println("Активных задач (1 поток): " + singleThreadProcessor.getActiveTasksCount());
            try {
                Thread.sleep(200);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        singleThreadProcessor.shutdown();
        System.out.println("Тестирование с 1 потоком завершено");
    }
}