public class Main {
    public static void main(String[] args) {
        System.out.println("=== Тестирование решения задачи 1 ===");
        testTask1();

        System.out.println("\n=== Тестирование решения задачи 2 ===");
        testTask2();
    }

    private static void testTask1() {
        final int PHILOSOPHER_COUNT = 5;
        Fork[] forks = new Fork[PHILOSOPHER_COUNT];
        Philosopher[] philosophers = new Philosopher[PHILOSOPHER_COUNT];
        Thread[] threads = new Thread[PHILOSOPHER_COUNT];

        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            forks[i] = new Fork(i);
        }

        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            Fork leftFork = forks[i];
            Fork rightFork = forks[(i + 1) % PHILOSOPHER_COUNT];
            philosophers[i] = new Philosopher(i, leftFork, rightFork);
        }

        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            threads[i] = new Thread(philosophers[i]);
            threads[i].start();
        }

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        for (Philosopher philosopher : philosophers) {
            philosopher.stop();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Все философы закончили трапезу");
        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            System.out.println("Философ " + i + " ел " + philosophers[i].getEatCount() + " раз");
        }
    }

    private static void testTask2() {
        final int PHILOSOPHER_COUNT = 5;
        DiningTable table = new DiningTable(PHILOSOPHER_COUNT);
        PhilosopherAtomic[] philosophers = new PhilosopherAtomic[PHILOSOPHER_COUNT];
        Thread[] threads = new Thread[PHILOSOPHER_COUNT];

        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            philosophers[i] = new PhilosopherAtomic(i, table);
        }

        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            threads[i] = new Thread(philosophers[i]);
            threads[i].start();
        }

        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        for (PhilosopherAtomic philosopher : philosophers) {
            philosopher.stop();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("Все философы закончили трапезу (атомарный захват)");
        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            System.out.println("Философ " + i + " ел " + philosophers[i].getEatCount() + " раз");
        }
    }
}