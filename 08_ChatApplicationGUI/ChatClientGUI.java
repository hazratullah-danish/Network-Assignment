
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.Socket;

public class ChatClientGUI extends JFrame {

    private final JTextField usernameField =
            new JTextField("Guest", 10);

    private final JTextField messageField =
            new JTextField();

    private final JTextArea chatArea =
            new JTextArea(18, 50);

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    public ChatClientGUI() {

        super("TCP Chat Client");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        chatArea.setEditable(false);

        JButton connectButton = new JButton("Connect");
        JButton sendButton = new JButton("Send");
        JButton usersButton = new JButton("Users");
        JButton quitButton = new JButton("Quit");

        JPanel top = new JPanel(
                new FlowLayout(FlowLayout.LEFT)
        );

        top.add(new JLabel("Username:"));
        top.add(usernameField);
        top.add(connectButton);

        JPanel bottom = new JPanel(
                new BorderLayout(5, 5)
        );

        bottom.add(messageField, BorderLayout.CENTER);

        JPanel buttons = new JPanel();

        buttons.add(sendButton);
        buttons.add(usersButton);
        buttons.add(quitButton);

        bottom.add(buttons, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        add(
            new JScrollPane(chatArea),
            BorderLayout.CENTER
        );

        add(bottom, BorderLayout.SOUTH);

        connectButton.addActionListener(e -> connect());

        sendButton.addActionListener(e -> sendMessage());

        usersButton.addActionListener(
                e -> send("USERS")
        );

        quitButton.addActionListener(e -> disconnect());

        messageField.addActionListener(
                e -> sendMessage()
        );

        pack();

        setLocationRelativeTo(null);
    }

    private void connect() {

        if (socket != null && !socket.isClosed()) {

            log("Already connected.");
            return;
        }

        String username =
                usernameField.getText().trim();

        if (username.isEmpty()) {

            log("Enter a username.");
            return;
        }

        try {

            socket = new Socket("localhost", 5001);

            in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            );

            out = new PrintWriter(
                socket.getOutputStream(), true
            );

            Thread receiver = new Thread(() -> {

                try {

                    String line;

                    while ((line = in.readLine()) != null) {

                        final String message = line;

                        SwingUtilities.invokeLater(
                            () -> log(message)
                        );
                    }

                } catch (IOException e) {

                    SwingUtilities.invokeLater(
                        () -> log("Disconnected from server.")
                    );
                }
            });

            receiver.setDaemon(true);
            receiver.start();

            out.println(username);

            log("Connecting to localhost:5001...");

        } catch (IOException e) {

            log("Connection failed: " + e.getMessage());
        }
    }

    private void sendMessage() {

        String message = messageField.getText().trim();

        if (message.isEmpty()) {
            return;
        }

        send("MSG " + message);

        messageField.setText("");
    }

    private void send(String command) {

        if (out == null ||
            socket == null ||
            socket.isClosed()) {

            log("Connect first.");
            return;
        }

        out.println(command);
    }

    private void disconnect() {

        send("QUIT");

        try {

            if (socket != null) {
                socket.close();
            }

        } catch (IOException ignored) {
        }

        log("Disconnected.");
    }

    private void log(String text) {

        chatArea.append(
            text + System.lineSeparator()
        );
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
            () -> new ChatClientGUI().setVisible(true)
        );
    }
}
