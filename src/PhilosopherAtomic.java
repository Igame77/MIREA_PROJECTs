import java.util.Random;

public class PhilosopherAtomic implements Runnable {
    private final int id;
    private final DiningTable table;
    private final Random random;
    private int eatCount;
    private volatile boolean running;

    public PhilosopherAtomic(int id, DiningTable table) {
        this.id = id;
        this.table = table;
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

    public void stop() {
        running = false;
    }

    @Override
    public void run() {
        try {
            while (running && eatCount < 5) {
                think();
                table.pickUpForks(id);
                eat();
                table.putDownForks(id);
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