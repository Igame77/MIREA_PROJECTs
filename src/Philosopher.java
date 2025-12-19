import java.util.Random;

public class Philosopher implements Runnable {
    private final int id;
    private final Fork leftFork;
    private final Fork rightFork;
    private final Random random;
    private int eatCount;
    private volatile boolean running;

    public Philosopher(int id, Fork leftFork, Fork rightFork) {
        this.id = id;
        this.leftFork = leftFork;
        this.rightFork = rightFork;
        this.random = new Random();
        this.eatCount = 0;
        this.running = true;
    }

    private void think() throws InterruptedException {
        System.out.println("Философ " + id + " размышляет");
        Thread.sleep(random.nextInt(1000) + 500);
    }

    private void eat() throws InterruptedException {
        System.out.println("Философ " + id + " ест спагетти");
        Thread.sleep(random.nextInt(1000) + 500);
        eatCount++;
        System.out.println("Философ " + id + " поел. Всего: " + eatCount + " раз");
    }

    private void pickUpForks() throws InterruptedException {
        while (running) {
            if (id == 0) {
                if (rightFork.pickUp()) {
                    if (leftFork.pickUp()) {
                        return;
                    } else {
                        rightFork.putDown();
                    }
                }
            } else {
                if (leftFork.pickUp()) {
                    if (rightFork.pickUp()) {
                        return;
                    } else {
                        leftFork.putDown();
                    }
                }
            }

            Thread.sleep(random.nextInt(100));
        }
    }

    private void putDownForks() {
        if (id == 0) {
            leftFork.putDown();
            rightFork.putDown();
        } else {
            rightFork.putDown();
            leftFork.putDown();
        }
    }

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running && eatCount < 5) {
                think();
                pickUpForks();
                eat();
                putDownForks();
            }
            System.out.println("Философ " + id + " закончил трапезу");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public int getEatCount() {
        return eatCount;
    }
}