import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class CatFeeder {
    private static final int MIN_FOOD = 100;
    private static final int MAX_FOOD = 1000;
    private static final int CATS_COUNT = 5;
    private static final int CAT_EATS_PER_DAY = 100;
    private static final int DAY_DURATION_MS = 10000;

    private int foodInBowl = 500;
    private final Lock lock = new ReentrantLock();
    private final Condition foodAvailable = lock.newCondition();
    private final Condition bowlNotFull = lock.newCondition();
    private boolean simulationActive = true;

    public static void main(String[] args) {
        CatFeeder feeder = new CatFeeder();
        feeder.startSimulation();
    }

    public void startSimulation() {
        Thread owner = new Thread(new Owner());
        Thread[] cats = new Thread[CATS_COUNT];

        System.out.println("=== Начало симуляции ===");
        System.out.println("Начальное количество корма: " + foodInBowl + "г");

        owner.start();

        for (int i = 0; i < CATS_COUNT; i++) {
            cats[i] = new Thread(new Cat(i + 1));
            cats[i].start();
        }

        try {
            Thread.sleep(DAY_DURATION_MS * 3);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        stopSimulation();

        try {
            owner.join();
            for (Thread cat : cats) {
                cat.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("=== Конец симуляции ===");
        System.out.println("Остаток корма: " + foodInBowl + "г");
    }

    private void stopSimulation() {
        lock.lock();
        try {
            simulationActive = false;
            foodAvailable.signalAll();
            bowlNotFull.signalAll();
        } finally {
            lock.unlock();
        }
    }

    class Owner implements Runnable {
        @Override
        public void run() {
            try {
                while (simulationActive) {
                    lock.lock();
                    try {
                        while (foodInBowl > MAX_FOOD - 200 && simulationActive) {
                            bowlNotFull.await();
                        }

                        if (!simulationActive) break;

                        int foodToAdd = 300;
                        foodInBowl += foodToAdd;
                        System.out.println("Хозяин добавил " + foodToAdd + "г корма. Всего: " + foodInBowl + "г");

                        if (foodInBowl < MIN_FOOD) {
                            foodInBowl = MIN_FOOD;
                            System.out.println("Корма стало меньше минимума, установлено: " + MIN_FOOD + "г");
                        }

                        foodAvailable.signalAll();
                    } finally {
                        lock.unlock();
                    }

                    Thread.sleep(2000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("Хозяин закончил работу");
        }
    }

    class Cat implements Runnable {
        private final int id;
        private int totalEaten = 0;

        Cat(int id) {
            this.id = id;
        }

        @Override
        public void run() {
            try {
                while (simulationActive) {
                    lock.lock();
                    try {
                        while (foodInBowl < CAT_EATS_PER_DAY && simulationActive) {
                            System.out.println("Кот " + id + " ждет корма...");
                            foodAvailable.await();
                        }

                        if (!simulationActive) break;

                        foodInBowl -= CAT_EATS_PER_DAY;
                        totalEaten += CAT_EATS_PER_DAY;
                        System.out.println("Кот " + id + " съел " + CAT_EATS_PER_DAY + "г. Осталось: " + foodInBowl +
                                "г. Всего съедено: " + totalEaten + "г");

                        bowlNotFull.signal();
                    } finally {
                        lock.unlock();
                    }

                    Thread.sleep(DAY_DURATION_MS / 2);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("Кот " + id + " закончил есть. Всего съел: " + totalEaten + "г");
        }
    }
}