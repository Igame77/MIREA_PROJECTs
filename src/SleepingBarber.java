import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class SleepingBarber {
    private static final int WAITING_ROOM_CAPACITY = 3;
    private static final int TOTAL_CUSTOMERS = 10;
    private static final int HAIRCUT_TIME_MS = 200;
    private static final int CUSTOMER_ARRIVAL_INTERVAL_MS = 150;

    private BlockingQueue<Customer> waitingRoom;
    private Lock barberLock = new ReentrantLock();
    private Condition customerAvailable = barberLock.newCondition();
    private Condition barberAvailable = barberLock.newCondition();
    private volatile boolean barberSleeping = true;
    private volatile boolean shopOpen = true;
    private int customersServed = 0;

    public static void main(String[] args) {
        SleepingBarber barberShop = new SleepingBarber();
        barberShop.openShop();
    }

    public void openShop() {
        waitingRoom = new ArrayBlockingQueue<>(WAITING_ROOM_CAPACITY);

        Thread barberThread = new Thread(new Barber());
        barberThread.start();

        ExecutorService customerPool = Executors.newFixedThreadPool(TOTAL_CUSTOMERS);

        System.out.println("Парикмахерская открывается!");

        for (int i = 1; i <= TOTAL_CUSTOMERS; i++) {
            final int customerId = i;
            customerPool.execute(() -> {
                Customer customer = new Customer(customerId);
                customer.visitBarberShop();
            });

            try {
                Thread.sleep(CUSTOMER_ARRIVAL_INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        customerPool.shutdown();
        try {
            customerPool.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        closeShop();

        try {
            barberThread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nПарикмахерская закрыта!");
        System.out.println("Обслужено клиентов: " + customersServed);
    }

    private void closeShop() {
        shopOpen = false;

        barberLock.lock();
        try {
            customerAvailable.signal();
        } finally {
            barberLock.unlock();
        }
    }

    class Barber implements Runnable {
        @Override
        public void run() {
            System.out.println("Парикмахер пришел на работу");

            while (shopOpen || !waitingRoom.isEmpty()) {
                try {
                    Customer customer = null;

                    barberLock.lock();
                    try {
                        while (waitingRoom.isEmpty() && shopOpen) {
                            System.out.println("Парикмахер спит...");
                            barberSleeping = true;
                            customerAvailable.await();
                        }

                        barberSleeping = false;

                        if (!waitingRoom.isEmpty()) {
                            customer = waitingRoom.poll();
                            barberAvailable.signalAll();
                        }
                    } finally {
                        barberLock.unlock();
                    }

                    if (customer != null) {
                        serveCustomer(customer);
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

            System.out.println("Парикмахер ушел домой");
        }

        private void serveCustomer(Customer customer) {
            System.out.println("Парикмахер стрижет клиента " + customer.id);
            try {
                Thread.sleep(HAIRCUT_TIME_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println("Парикмахер закончил стричь клиента " + customer.id);
            customersServed++;

            customer.haircutCompleted();
        }
    }

    class Customer {
        final int id;
        private boolean gotHaircut = false;

        Customer(int id) {
            this.id = id;
        }

        void visitBarberShop() {
            if (!shopOpen) {
                System.out.println("Клиент " + id + " пришел, но парикмахерская закрыта");
                return;
            }

            System.out.println("Клиент " + id + " пришел в парикмахерскую");

            if (waitingRoom.offer(this)) {
                System.out.println("Клиент " + id + " сел в приемной. В приемной: " +
                        waitingRoom.size() + " человек(а)");

                barberLock.lock();
                try {
                    if (barberSleeping) {
                        System.out.println("Клиент " + id + " будит парикмахера");
                        customerAvailable.signal();
                    }
                } finally {
                    barberLock.unlock();
                }

                waitForHaircut();
            } else {
                System.out.println("Клиент " + id + " ушел, так как приемная полная");
            }
        }

        private void waitForHaircut() {
            synchronized (this) {
                while (!gotHaircut) {
                    try {
                        wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }

        void haircutCompleted() {
            synchronized (this) {
                gotHaircut = true;
                notify();
            }
        }
    }
}