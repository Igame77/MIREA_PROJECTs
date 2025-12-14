import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class DiningPhilosophersAtomic {
    private static final int PHILOSOPHERS_COUNT = 5;
    private static final int EATING_TIME_MS = 100;
    private static final int THINKING_TIME_MS = 150;
    private static final int MAX_MEALS = 3;

    private Lock tableLock = new ReentrantLock();
    private Condition bothForksAvailable = tableLock.newCondition();
    private Lock[] forks;
    private boolean[] forkAvailable;
    private Thread[] philosophers;
    private int[] mealsEaten;

    public static void main(String[] args) {
        DiningPhilosophersAtomic table = new DiningPhilosophersAtomic();
        table.startDinner();
    }

    public DiningPhilosophersAtomic() {
        forks = new ReentrantLock[PHILOSOPHERS_COUNT];
        forkAvailable = new boolean[PHILOSOPHERS_COUNT];
        philosophers = new Thread[PHILOSOPHERS_COUNT];
        mealsEaten = new int[PHILOSOPHERS_COUNT];

        for (int i = 0; i < PHILOSOPHERS_COUNT; i++) {
            forks[i] = new ReentrantLock();
            forkAvailable[i] = true;
        }
    }

    public void startDinner() {
        System.out.println("=== Начинается ужин философов (атомарная версия) ===");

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
            pickUpForks(id, leftFork, rightFork);
            eat(id);
            putDownForks(id, leftFork, rightFork);
        }

        System.out.println("Философ " + id + " наелся");
    }

    private void pickUpForks(int philosopherId, int leftFork, int rightFork) {
        tableLock.lock();
        try {
            boolean success = false;

            while (!success) {
                boolean gotLeft = false;
                boolean gotRight = false;

                if (forks[leftFork].tryLock()) {
                    gotLeft = true;
                    if (forks[rightFork].tryLock()) {
                        gotRight = true;
                        success = true;
                        forkAvailable[leftFork] = false;
                        forkAvailable[rightFork] = false;
                        System.out.println("Философ " + philosopherId + " взял обе вилки");
                    } else {
                        if (gotLeft) {
                            forks[leftFork].unlock();
                            gotLeft = false;
                        }
                    }
                }

                if (!success) {
                    System.out.println("Философ " + philosopherId + " ждет вилки...");
                    bothForksAvailable.await();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            tableLock.unlock();
        }
    }

    private void putDownForks(int philosopherId, int leftFork, int rightFork) {
        tableLock.lock();
        try {
            forks[leftFork].unlock();
            forks[rightFork].unlock();
            forkAvailable[leftFork] = true;
            forkAvailable[rightFork] = true;

            System.out.println("Философ " + philosopherId + " положил обе вилки");
            bothForksAvailable.signalAll();
        } finally {
            tableLock.unlock();
        }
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