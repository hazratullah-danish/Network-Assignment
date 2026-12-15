
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {

        try (
            Scanner keyboard = new Scanner(System.in);

            Socket socket = new Socket("localhost", 5000);

            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            PrintWriter out = new PrintWriter(
                socket.getOutputStream(), true
            )
        ) {

            Thread receiver = new Thread(() -> {

                try {

                    String line;

                    while ((line = in.readLine()) != null) {

                        System.out.println("\n" + line);
                    }

                } catch (IOException e) {

                    System.out.println(
                        "Server connection closed."
                    );
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            while (keyboard.hasNextLine()) {

                String line = keyboard.nextLine();

                if (line.startsWith("MSG ") ||
                    line.equalsIgnoreCase("USERS") ||
                    line.equalsIgnoreCase("QUIT") ||
                    !line.isBlank()) {

                    out.println(line);
                }

                if (line.equalsIgnoreCase("QUIT")) {
                    break;
                }
            }

        } catch (IOException e) {

            System.out.println(
                "Could not connect: " + e.getMessage()
            );
        }
    }
}
