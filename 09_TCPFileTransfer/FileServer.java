
import java.io.*;
import java.net.*;

public class FileServer {

    private static final int PORT = 6000;

    private static final long MAX_FILE_SIZE =
            20L * 1024 * 1024;

    public static void main(String[] args) {

        try (ServerSocket server =
                     new ServerSocket(PORT)) {

            System.out.println(
                "File Server listening on port " + PORT
            );

            while (true) {

                try (
                    Socket client = server.accept();

                    DataInputStream in =
                        new DataInputStream(
                            new BufferedInputStream(
                                client.getInputStream()
                            )
                        )
                ) {

                    String fileName = in.readUTF();

                    long fileSize = in.readLong();

                    if (fileSize < 0 ||
                        fileSize > MAX_FILE_SIZE) {

                        System.out.println(
                            "Rejected invalid or oversized file."
                        );

                        continue;
                    }

                    String safeName =
                            new File(fileName).getName();

                    File destination =
                            new File("received_" + safeName);

                    long remaining = fileSize;
                    long received = 0;

                    byte[] buffer = new byte[8192];

                    try (
                        BufferedOutputStream fileOut =
                            new BufferedOutputStream(
                                new FileOutputStream(destination)
                            )
                    ) {

                        while (remaining > 0) {

                            int count = in.read(
                                buffer,
                                0,
                                (int) Math.min(
                                    buffer.length,
                                    remaining
                                )
                            );

                            if (count == -1) {

                                throw new EOFException(
                                    "File transfer was incomplete."
                                );
                            }

                            fileOut.write(buffer, 0, count);

                            remaining -= count;
                            received += count;

                            System.out.printf(
                                "\rReceived %,d / %,d bytes",
                                received,
                                fileSize
                            );
                        }
                    }

                    System.out.println(
                        "\nFile saved: " +
                        destination.getAbsolutePath()
                    );

                } catch (IOException e) {

                    System.err.println(
                        "Transfer failed: " + e.getMessage()
                    );
                }
            }

        } catch (IOException e) {

            System.err.println(
                "Server Error: " + e.getMessage()
            );
        }
    }
}
