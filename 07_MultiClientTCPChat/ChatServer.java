
import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.*;

public class ChatServer {

    private static final Set<ClientHandler> clients =
            ConcurrentHashMap.newKeySet();

    private static final ExecutorService pool =
            Executors.newFixedThreadPool(20);

    public static void main(String[] args) {

        int port = 5000;

        try (ServerSocket server = new ServerSocket(port)) {

            System.out.println(
                    "Chat Server listening on port " + port
            );

            while (true) {

                Socket socket = server.accept();

                pool.submit(new ClientHandler(socket));
            }

        } catch (IOException e) {

            System.err.println(
                    "Server Error: " + e.getMessage()
            );

        } finally {

            pool.shutdownNow();
        }
    }

    private static void broadcast(String message) {

        for (ClientHandler client : clients) {
            client.send(message);
        }
    }

    private static class ClientHandler implements Runnable {

        private final Socket socket;
        private PrintWriter out;
        private String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void send(String message) {

            if (out != null) {
                out.println(message);
            }
        }

        @Override
        public void run() {

            try (
                BufferedReader in = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
                )
            ) {

                out = new PrintWriter(
                        socket.getOutputStream(), true
                );

                out.println("Enter username:");

                username = in.readLine();

                if (username == null || username.isBlank()) {
                    return;
                }

                username = username.trim();

                boolean duplicate = clients.stream()
                        .anyMatch(c ->
                            username.equalsIgnoreCase(c.username)
                        );

                if (duplicate) {

                    out.println(
                        "ERROR: Username already used."
                    );

                    return;
                }

                clients.add(this);

                broadcast(
                    "SYSTEM: " + username + " joined."
                );

                out.println(
                    "Commands: MSG <text>, USERS, QUIT"
                );

                String line;

                while ((line = in.readLine()) != null) {

                    if (line.equalsIgnoreCase("QUIT")) {
                        break;
                    }

                    if (line.equalsIgnoreCase("USERS")) {

                        out.println(
                            "USERS " +
                            clients.stream()
                                    .map(c -> c.username)
                                    .toList()
                        );

                    } else if (
                        line.regionMatches(true, 0, "MSG ", 0, 4)
                    ) {

                        broadcast(
                            "MSG " + username + ": " +
                            line.substring(4)
                        );

                    } else {

                        out.println("ERROR: Unknown command.");
                    }
                }

            } catch (IOException e) {

                System.err.println(
                    "Client Error: " + e.getMessage()
                );

            } finally {

                clients.remove(this);

                if (username != null) {

                    broadcast(
                        "SYSTEM: " + username + " left."
                    );
                }

                try {
                    socket.close();
                } catch (IOException ignored) {
                }
            }
        }
    }
}
