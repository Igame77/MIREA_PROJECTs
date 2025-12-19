import java.io.*;
import java.net.*;
import java.util.Scanner;

public class PhilosopherClient {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 12345;

    public static void main(String[] args) {
        try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Подключено к серверу философов");
            System.out.println("Доступные команды:");
            System.out.println("  STATUS - получить состояние всех философов");
            System.out.println("  COUNT <id> - сколько раз поел философ");
            System.out.println("  STOP <id> - остановить философ");
            System.out.println("  START <id> - запустить философ");
            System.out.println("  EXIT - завершить работу");

            while (true) {
                System.out.print("> ");
                String command = scanner.nextLine();

                out.println(command);
                String response = in.readLine();
                System.out.println(response);

                if ("EXIT".equalsIgnoreCase(command)) {
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Ошибка подключения: " + e.getMessage());
        }
    }
}