
import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class StudentClient {

    public static void main(String[] args) {

        try (
            Socket socket = new Socket("localhost", 7000);

            BufferedReader in =
                new BufferedReader(
                    new InputStreamReader(
                        socket.getInputStream()
                    )
                );

            PrintWriter out =
                new PrintWriter(
                    socket.getOutputStream(), true
                );

            Scanner keyboard = new Scanner(System.in)
        ) {

            System.out.println(in.readLine());

            System.out.println("\nExamples:");

            System.out.println(
                "ADD|Ali|ali@example.com|Computer Science"
            );

            System.out.println("FIND|1");

            System.out.println("LIST");

            System.out.println(
                "UPDATE|1|Ali Khan|ali@example.com|IT"
            );

            System.out.println("DELETE|1");

            System.out.println("QUIT");

            while (true) {

                System.out.print("\n> ");

                String command = keyboard.nextLine();

                out.println(command);

                if (command.equalsIgnoreCase("QUIT")) {
                    break;
                }

                String response = in.readLine();

                System.out.println(
                    response == null
                        ? "Server closed connection."
                        : response
                );
            }

        } catch (IOException e) {

            System.out.println(
                "Could not connect to server: " +
                e.getMessage()
            );
        }
    }
}
