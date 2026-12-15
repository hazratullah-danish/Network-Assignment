
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class HostnameResolver {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.print("Enter Hostname: ");

            String hostname = scanner.nextLine().trim();

            if (hostname.isEmpty()) {
                System.out.println("Hostname cannot be empty.");
                return;
            }

            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("IP Addresses of " + hostname + ":");

            for (InetAddress address : addresses) {
                System.out.println(address.getHostAddress());
            }

        } catch (UnknownHostException e) {

            System.out.println(
                "Unknown Host: Hostname could not be resolved."
            );

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());
        }
    }
}
