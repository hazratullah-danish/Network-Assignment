
public class Server {

    private final String name;
    private final String host;
    private final int port;
    private final String protocol;

    public Server(String name, String host, int port, String protocol) {

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name is required");

        if (host == null || host.isBlank())
            throw new IllegalArgumentException("Host is required");

        if (port < 1 || port > 65535)
            throw new IllegalArgumentException("Invalid port");

        if (protocol == null || protocol.isBlank())
            throw new IllegalArgumentException("Protocol is required");

        this.name = name.trim();
        this.host = host.trim();
        this.port = port;
        this.protocol = protocol.trim().toUpperCase();
    }

    public String getName() {
        return name;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public String getProtocol() {
        return protocol;
    }

    @Override
    public String toString() {

        return String.format(
            "%-12s | %-22s | %-5d | %s",
            name, host, port, protocol
        );
    }
}
