import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

public class PhilosopherServer {
    private static final int PORT = 12345;
    private static final int PHILOSOPHER_COUNT = 5;
    private static volatile boolean serverRunning = true;
    private static List<Philosopher> philosophers = new ArrayList<>();
    private static List<Thread> philosopherThreads = new ArrayList<>();
    private static Fork[] forks = new Fork[PHILOSOPHER_COUNT];

    public static void main(String[] args) {
        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            forks[i] = new Fork(i);
        }

        for (int i = 0; i < PHILOSOPHER_COUNT; i++) {
            Fork leftFork = forks[i];
            Fork rightFork = forks[(i + 1) % PHILOSOPHER_COUNT];
            philosophers.add(new Philosopher(i, leftFork, rightFork));
        }

        for (Philosopher philosopher : philosophers) {
            Thread thread = new Thread(philosopher);
            philosopherThreads.add(thread);
            thread.start();
        }

        startServer();
    }

    private static void startServer() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Сервер философов запущен на порту " + PORT);

            while (serverRunning) {
                Socket clientSocket = serverSocket.accept();
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            stopAllPhilosophers();
        }
    }

    private static void stopAllPhilosophers() {
        for (Philosopher philosopher : philosophers) {
            philosopher.stop();
        }

        for (Thread thread : philosopherThreads) {
            try {
                thread.join(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private static class ClientHandler extends Thread {
        private Socket socket;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

                String request;
                while ((request = in.readLine()) != null) {
                    String response = processRequest(request);
                    out.println(response);

                    if ("EXIT".equalsIgnoreCase(request)) {
                        serverRunning = false;
                        break;
                    }
                }
            } catch (IOException e) {
                System.err.println("Ошибка при обработке клиента: " + e.getMessage());
            } finally {
                try {
                    socket.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private String processRequest(String request) {
            String[] parts = request.split(" ");
            String command = parts[0].toUpperCase();

            switch (command) {
                case "STATUS":
                    return getStatus();
                case "STOP":
                    int philosopherId = Integer.parseInt(parts[1]);
                    philosophers.get(philosopherId).stop();
                    return "Философ " + philosopherId + " остановлен";
                case "START":
                    philosopherId = Integer.parseInt(parts[1]);
                    philosophers.get(philosopherId).stop();
                    Fork leftFork = forks[philosopherId];
                    Fork rightFork = forks[(philosopherId + 1) % PHILOSOPHER_COUNT];
                    Philosopher newPhilosopher = new Philosopher(philosopherId, leftFork, rightFork);
                    philosophers.set(philosopherId, newPhilosopher);
                    Thread thread = new Thread(newPhilosopher);
                    philosopherThreads.set(philosopherId, thread);
                    thread.start();
                    return "Философ " + philosopherId + " запущен";
                case "COUNT":
                    philosopherId = Integer.parseInt(parts[1]);
                    return "Философ " + philosopherId + " ел " +
                            philosophers.get(philosopherId).getEatCount() + " раз";
                case "EXIT":
                    return "Сервер завершает работу";
                default:
                    return "Неизвестная команда";
            }
        }

        private String getStatus() {
            StringBuilder status = new StringBuilder();
            status.append("Состояние философов:\n");
            for (int i = 0; i < philosophers.size(); i++) {
                status.append("Философ ").append(i).append(": ел ")
                        .append(philosophers.get(i).getEatCount()).append(" раз\n");
            }
            return status.toString();
        }
    }
}