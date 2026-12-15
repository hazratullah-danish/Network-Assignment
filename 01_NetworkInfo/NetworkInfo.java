
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Scanner;

public class NetworkInfo {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            InetAddress local = InetAddress.getLocalHost();

            System.out.println("Local Host Name: " + local.getHostName());
            System.out.println("Local IP Address: " + local.getHostAddress());

            System.out.print("\nEnter Hostname: ");
            String hostname = scanner.nextLine().trim();

            if (hostname.isEmpty()) {
                System.out.println("Error: Hostname cannot be empty.");
                return;
            }

            InetAddress[] addresses =
                    InetAddress.getAllByName(hostname);

            System.out.println("IP Addresses:");

            for (InetAddress address : addresses) {
                System.out.println(address.getHostAddress());
            }

        } catch (UnknownHostException e) {

            System.out.println("Error: Host could not be found.");

        } catch (Exception e) {

            System.out.println("Unexpected Error: " + e.getMessage());
        }
    }
}
