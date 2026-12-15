
import java.io.IOException;
import java.net.*;
import java.util.Scanner;

public class NetworkConnectionTester {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Hostname: ");
            String host = scanner.nextLine().trim();

            System.out.print("Port (1-65535): ");

            int port;

            try {
                port = Integer.parseInt(
                        scanner.nextLine().trim()
                );

            } catch (NumberFormatException e) {

                System.out.println(
                        "Port must be a number."
                );
                return;
            }

            if (host.isEmpty() || port < 1 || port > 65535) {

                System.out.println(
                        "Enter a hostname and valid port."
                );
                return;
            }

            try {

                InetAddress address =
                        InetAddress.getByName(host);

                System.out.println(
                        "Resolved Address: " +
                        address.getHostAddress()
                );

                int timeoutMs = 3000;

                System.out.println(
                        "Testing TCP Connection..."
                );

                try (Socket socket = new Socket()) {

                    socket.connect(
                            new InetSocketAddress(address, port),
                            timeoutMs
                    );

                    System.out.println(
                            "SUCCESS: Connection established."
                    );

                } catch (SocketTimeoutException e) {

                    System.out.println(
                            "Connection timed out."
                    );

                    System.err.println(
                            "[DIAGNOSTIC] " + e
                    );

                } catch (ConnectException e) {

                    System.out.println(
                            "Connection refused."
                    );

                    System.err.println(
                            "[DIAGNOSTIC] " + e
                    );

                } catch (NoRouteToHostException e) {

                    System.out.println(
                            "Network route is unavailable."
                    );

                    System.err.println(
                            "[DIAGNOSTIC] " + e
                    );

                } catch (IOException e) {

                    System.out.println(
                            "Network I/O Error."
                    );

                    System.err.println(
                            "[DIAGNOSTIC] " + e
                    );
                }

            } catch (UnknownHostException e) {

                System.out.println(
                        "Hostname could not be found."
                );

                System.err.println(
                        "[DIAGNOSTIC] " + e
                );
            }
        }
    }
}
