import java.util.Random;

public class NumberProcessor {
    private static final Object lock = new Object();
    private static Integer generatedNumber = null;
    private static boolean numberProcessed = true;

    public static void main(String[] args) {
        Thread generator = new Thread(new NumberGenerator());
        Thread squareCalculator = new Thread(new SquareCalculator());
        Thread cubeCalculator = new Thread(new CubeCalculator());

        generator.start();
        squareCalculator.start();
        cubeCalculator.start();
    }

    static class NumberGenerator implements Runnable {
        private Random random = new Random();

        @Override
        public void run() {
            try {
                while (true) {
                    synchronized (lock) {
                        while (!numberProcessed) {
                            lock.wait();
                        }

                        generatedNumber = random.nextInt(100);
                        System.out.println("Сгенерировано число: " + generatedNumber);
                        numberProcessed = false;
                        lock.notifyAll();
                    }
                    Thread.sleep(1000);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class SquareCalculator implements Runnable {
        @Override
        public void run() {
            try {
                while (true) {
                    synchronized (lock) {
                        while (numberProcessed || generatedNumber == null || generatedNumber % 2 != 0) {
                            lock.wait();
                        }

                        int num = generatedNumber;
                        int square = num * num;
                        System.out.println("Четное число " + num + ", квадрат: " + square);
                        generatedNumber = null;
                        numberProcessed = true;
                        lock.notifyAll();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    static class CubeCalculator implements Runnable {
        @Override
        public void run() {
            try {
                while (true) {
                    synchronized (lock) {
                        while (numberProcessed || generatedNumber == null || generatedNumber % 2 == 0) {
                            lock.wait();
                        }

                        int num = generatedNumber;
                        int cube = num * num * num;
                        System.out.println("Нечетное число " + num + ", куб: " + cube);
                        generatedNumber = null;
                        numberProcessed = true;
                        lock.notifyAll();
                    }
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
}