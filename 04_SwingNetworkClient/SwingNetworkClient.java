
import javax.swing.*;
import java.awt.*;

public class SwingNetworkClient extends JFrame {

    private final JTextField hostField =
            new JTextField("localhost", 15);

    private final JTextField portField =
            new JTextField("5000", 6);

    private final JComboBox<String> protocolBox =
            new JComboBox<>(new String[]{"TCP", "UDP"});

    private final JTextArea logArea =
            new JTextArea(14, 45);

    private final JTextField messageField =
            new JTextField(25);

    private boolean connected = false;

    public SwingNetworkClient() {

        super("Network Client Simulator");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLayout(new BorderLayout(8, 8));

        JPanel settings = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        settings.add(new JLabel("Host:"));
        settings.add(hostField);

        settings.add(new JLabel("Port:"));
        settings.add(portField);

        settings.add(new JLabel("Protocol:"));
        settings.add(protocolBox);

        JButton connect = new JButton("Connect");
        JButton disconnect = new JButton("Disconnect");
        JButton send = new JButton("Send");
        JButton clear = new JButton("Clear");

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        actions.add(connect);
        actions.add(disconnect);
        actions.add(send);
        actions.add(clear);

        logArea.setEditable(false);

        JPanel south = new JPanel(new BorderLayout());

        south.add(messageField, BorderLayout.CENTER);
        south.add(actions, BorderLayout.SOUTH);

        add(settings, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        connect.addActionListener(e -> connect());
        disconnect.addActionListener(e -> disconnect());
        send.addActionListener(e -> sendMessage());
        clear.addActionListener(e -> logArea.setText());

        pack();

        setLocationRelativeTo(null);
    }

    private void connect() {

        String host = hostField.getText().trim();

        try {

            int port = Integer.parseInt(
                    portField.getText().trim()
            );

            if (host.isEmpty() || port < 1 || port > 65535) {

                throw new IllegalArgumentException(
                        "Enter a valid host and port."
                );
            }

            if (connected) {
                log("Already connected.");
                return;
            }

            connected = true;

            log("CONNECTED (simulated) to " +
                    host + ":" + port +
                    " using " + protocolBox.getSelectedItem());

        } catch (NumberFormatException ex) {

            log("Invalid port. Enter a number.");

        } catch (IllegalArgumentException ex) {

            log("Validation Error: " + ex.getMessage());
        }
    }

    private void disconnect() {

        if (!connected) {
            log("Already disconnected.");
            return;
        }

        connected = false;

        log("DISCONNECTED.");
    }

    private void sendMessage() {

        String message = messageField.getText().trim();

        if (!connected) {
            log("Cannot send. Connect first.");
            return;
        }

        if (message.isEmpty()) {
            log("Enter a message first.");
            return;
        }

        log("You: " + message);

        messageField.setText("");
    }

    private void log(String text) {

        logArea.append(text + System.lineSeparator());
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new SwingNetworkClient().setVisible(true)
        );
    }
}
