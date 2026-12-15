
import java.io.*;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

public class FileClient {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter File Path: ");

            Path path = Path.of(
                scanner.nextLine().trim()
            );

            if (!Files.isRegularFile(path) ||
                !Files.isReadable(path)) {

                System.out.println(
                    "File does not exist or cannot be read."
                );

                return;
            }

            long size = Files.size(path);

            if (size > 20L * 1024 * 1024) {

                System.out.println(
                    "File is larger than 20 MB."
                );

                return;
            }

            try (
                Socket socket =
                    new Socket("localhost", 6000);

                DataOutputStream out =
                    new DataOutputStream(
                        new BufferedOutputStream(
                            socket.getOutputStream()
                        )
                    );

                BufferedInputStream fileIn =
                    new BufferedInputStream(
                        Files.newInputStream(path)
                    )
            ) {

                out.writeUTF(
                    path.getFileName().toString()
                );

                out.writeLong(size);

                byte[] buffer = new byte[8192];

                long sent = 0;

                int count;

                while ((count = fileIn.read(buffer)) != -1) {

                    out.write(buffer, 0, count);

                    sent += count;

                    System.out.printf(
                        "\rSent %,d / %,d bytes",
                        sent,
                        size
                    );
                }

                out.flush();

                System.out.println(
                    "\nFile transfer completed."
                );
            }

        } catch (IOException e) {

            System.out.println(
                "Transfer Error: " + e.getMessage()
            );
        }
    }
}
