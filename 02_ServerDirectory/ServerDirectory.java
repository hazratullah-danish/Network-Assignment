
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ServerDirectory {

    public static void main(String[] args) {

        List<Server> servers = new ArrayList<>();

        servers.add(new Server("Web-HTTP", "example.com", 80, "HTTP"));
        servers.add(new Server("Web-HTTPS", "example.com", 443, "HTTPS"));
        servers.add(new Server("DNS-Google", "8.8.8.8", 53, "DNS"));
        servers.add(new Server("Mail-SMTP", "mail.example.com", 25, "SMTP"));
        servers.add(new Server("Mail-IMAP", "mail.example.com", 143, "IMAP"));

        Map<String, Server> byName = new HashMap<>();

        for (Server server : servers) {
            byName.put(server.getName().toLowerCase(), server);
        }

        System.out.println("=== SERVER DIRECTORY ===");

        for (Server server : servers) {
            System.out.println(server);
        }

        try (Scanner input = new Scanner(System.in)) {

            System.out.print("\nEnter Protocol: ");
            String protocol = input.nextLine().trim();

            System.out.println("Search Results:");

            boolean found = false;

            for (Server server : servers) {

                if (server.getProtocol().equalsIgnoreCase(protocol)) {

                    System.out.println(server);
                    found = true;
                }
            }

            if (!found) {
                System.out.println("No server found.");
            }

            System.out.print("\nEnter Server Name: ");

            String name = input.nextLine().trim().toLowerCase();

            Server result = byName.get(name);

            if (result == null) {
                System.out.println("Server not found.");
            } else {
                System.out.println("Found: " + result);
            }
        }
    }
}
