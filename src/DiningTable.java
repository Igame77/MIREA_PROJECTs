import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class DiningTable {
    private final Fork[] forks;
    private final Lock tableLock;
    private final Condition forksAvailable;

    public DiningTable(int philosopherCount) {
        forks = new Fork[philosopherCount];
        for (int i = 0; i < philosopherCount; i++) {
            forks[i] = new Fork(i);
        }
        tableLock = new ReentrantLock();
        forksAvailable = tableLock.newCondition();
    }

    public boolean pickUpForks(int philosopherId) throws InterruptedException {
        int leftForkId = philosopherId;
        int rightForkId = (philosopherId + 1) % forks.length;

        tableLock.lock();
        try {
            while (true) {
                if (!forks[leftForkId].pickUp()) {
                    forksAvailable.await();
                    continue;
                }

                if (!forks[rightForkId].pickUp()) {
                    forks[leftForkId].putDown();
                    forksAvailable.await();
                    continue;
                }

                return true;
            }
        } finally {
            tableLock.unlock();
        }
    }

    public void putDownForks(int philosopherId) {
        int leftForkId = philosopherId;
        int rightForkId = (philosopherId + 1) % forks.length;

        tableLock.lock();
        try {
            forks[leftForkId].putDown();
            forks[rightForkId].putDown();
            forksAvailable.signalAll();
        } finally {
            tableLock.unlock();
        }
    }

    public Fork getLeftFork(int philosopherId) {
        return forks[philosopherId];
    }

    public Fork getRightFork(int philosopherId) {
        return forks[(philosopherId + 1) % forks.length];
    }
}