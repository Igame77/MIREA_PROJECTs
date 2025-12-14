import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class DiningPhilosophersNoDeadlock {
    private static final int PHILOSOPHERS_COUNT = 5;
    private static final int EATING_TIME_MS = 100;
    private static final int THINKING_TIME_MS = 150;
    private static final int MAX_MEALS = 3;

    private Lock[] forks;
    private Thread[] philosophers;
    private int[] mealsEaten;

    public static void main(String[] args) {
        DiningPhilosophersNoDeadlock table = new DiningPhilosophersNoDeadlock();
        table.startDinner();
    }

    public DiningPhilosophersNoDeadlock() {
        forks = new ReentrantLock[PHILOSOPHERS_COUNT];
        philosophers = new Thread[PHILOSOPHERS_COUNT];
        mealsEaten = new int[PHILOSOPHERS_COUNT];

        for (int i = 0; i < PHILOSOPHERS_COUNT; i++) {
            forks[i] = new ReentrantLock();
        }
    }

    public void startDinner() {
        System.out.println("=== Начинается ужин философов ===");

        for (int i = 0; i < PHILOSOPHERS_COUNT; i++) {
            final int id = i;
            philosophers[i] = new Thread(() -> philosopherLife(id));
            philosophers[i].start();
        }

        try {
            for (Thread philosopher : philosophers) {
                philosopher.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n=== Ужин окончен ===");
        for (int i = 0; i < PHILOSOPHERS_COUNT; i++) {
            System.out.println("Философ " + i + " съел " + mealsEaten[i] + " порций");
        }
    }

    private void philosopherLife(int id) {
        int leftFork = id;
        int rightFork = (id + 1) % PHILOSOPHERS_COUNT;

        while (mealsEaten[id] < MAX_MEALS) {
            think(id);

            if (id == PHILOSOPHERS_COUNT - 1) {
                forks[rightFork].lock();
                System.out.println("Философ " + id + " взял правую вилку");
                forks[leftFork].lock();
                System.out.println("Философ " + id + " взял левую вилку");
            } else {
                forks[leftFork].lock();
                System.out.println("Философ " + id + " взял левую вилку");
                forks[rightFork].lock();
                System.out.println("Философ " + id + " взял правую вилку");
            }

            eat(id);

            forks[leftFork].unlock();
            forks[rightFork].unlock();
            System.out.println("Философ " + id + " положил обе вилки");
        }

        System.out.println("Философ " + id + " наелся");
    }

    private void think(int id) {
        System.out.println("Философ " + id + " размышляет");
        try {
            Thread.sleep(THINKING_TIME_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void eat(int id) {
        System.out.println("Философ " + id + " ест");
        mealsEaten[id]++;
        try {
            Thread.sleep(EATING_TIME_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}