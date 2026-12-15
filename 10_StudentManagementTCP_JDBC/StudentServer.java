
import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.concurrent.*;

public class StudentServer {

    private static final int PORT = 7000;

    private static final String URL =
        "jdbc:mysql://localhost:3306/student_db";

    private static final String DB_USER = "root";

    // خپل MySQL password دلته ولیکه
    private static final String DB_PASSWORD =
        "YOUR_MYSQL_PASSWORD";

    private static final ExecutorService pool =
        Executors.newFixedThreadPool(10);

    public static void main(String[] args) {

        createTableIfNeeded();

        try (ServerSocket server =
                     new ServerSocket(PORT)) {

            System.out.println(
                "Student Server running on port " + PORT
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

            pool.shutdown();
        }
    }

    private static Connection getConnection()
            throws SQLException {

        return DriverManager.getConnection(
            URL, DB_USER, DB_PASSWORD
        );
    }

    private static void createTableIfNeeded() {

        String sql =
            "CREATE TABLE IF NOT EXISTS students (" +
            "id INT PRIMARY KEY AUTO_INCREMENT, " +
            "name VARCHAR(100) NOT NULL, " +
            "email VARCHAR(150) NOT NULL, " +
            "department VARCHAR(100) NOT NULL, " +
            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)";

        try (
            Connection con = getConnection();
            Statement st = con.createStatement()
        ) {

            st.executeUpdate(sql);

        } catch (SQLException e) {

            System.err.println(
                "Database setup failed: " + e.getMessage()
            );
        }
    }

    private static class ClientHandler
            implements Runnable {

        private final Socket socket;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {

            try (
                Socket client = socket;

                BufferedReader in =
                    new BufferedReader(
                        new InputStreamReader(
                            client.getInputStream()
                        )
                    );

                PrintWriter out =
                    new PrintWriter(
                        client.getOutputStream(), true
                    )
            ) {

                out.println(
                    "Commands: ADD|name|email|department ; " +
                    "FIND|id ; LIST ; " +
                    "UPDATE|id|name|email|department ; " +
                    "DELETE|id ; QUIT"
                );

                String command;

                while ((command = in.readLine()) != null) {

                    if (command.equalsIgnoreCase("QUIT")) {
                        break;
                    }

                    try {

                        out.println(process(command));

                    } catch (Exception e) {

                        out.println(
                            "ERROR: " + e.getMessage()
                        );
                    }
                }

            } catch (IOException e) {

                System.err.println(
                    "Client communication error: " +
                    e.getMessage()
                );
            }
        }
    }

    private static String process(String command)
            throws Exception {

        String[] p = command.split("\\|", -1);

        String action = p[0].trim().toUpperCase();

        switch (action) {

            case "ADD": {

                require(p, 4);

                String sql =
                    "INSERT INTO students " +
                    "(name,email,department) VALUES(?,?,?)";

                try (
                    Connection c = getConnection();

                    PreparedStatement ps =
                        c.prepareStatement(
                            sql,
                            Statement.RETURN_GENERATED_KEYS
                        )
                ) {

                    ps.setString(1, p[1].trim());
                    ps.setString(2, p[2].trim());
                    ps.setString(3, p[3].trim());

                    ps.executeUpdate();

                    try (ResultSet keys =
                                 ps.getGeneratedKeys()) {

                        return keys.next()
                            ? "OK: Student added with ID " +
                                keys.getInt(1)
                            : "OK: Student added.";
                    }
                }
            }

            case "FIND": {

                require(p, 2);

                try (
                    Connection c = getConnection();

                    PreparedStatement ps =
                        c.prepareStatement(
                            "SELECT * FROM students WHERE id=?"
                        )
                ) {

                    ps.setInt(
                        1,
                        Integer.parseInt(p[1])
                    );

                    try (ResultSet rs = ps.executeQuery()) {

                        return rs.next()
                            ? row(rs)
                            : "NOT FOUND";
                    }
                }
            }

            case "LIST": {

                StringBuilder result =
                    new StringBuilder();

                try (
                    Connection c = getConnection();

                    PreparedStatement ps =
                        c.prepareStatement(
                            "SELECT * FROM students ORDER BY id"
                        );

                    ResultSet rs = ps.executeQuery()
                ) {

                    while (rs.next()) {

                        result.append(row(rs)).append("\n");
                    }
                }

                return result.length() == 0
                    ? "No students."
                    : result.toString().trim();
            }

            case "UPDATE": {

                require(p, 5);

                String sql =
                    "UPDATE students SET " +
                    "name=?,email=?,department=? WHERE id=?";

                try (
                    Connection c = getConnection();

                    PreparedStatement ps =
                        c.prepareStatement(sql)
                ) {

                    ps.setString(1, p[2].trim());
                    ps.setString(2, p[3].trim());
                    ps.setString(3, p[4].trim());

                    ps.setInt(
                        4,
                        Integer.parseInt(p[1])
                    );

                    return ps.executeUpdate() > 0
                        ? "OK: Student updated."
                        : "NOT FOUND";
                }
            }

            case "DELETE": {

                require(p, 2);

                try (
                    Connection c = getConnection();

                    PreparedStatement ps =
                        c.prepareStatement(
                            "DELETE FROM students WHERE id=?"
                        )
                ) {

                    ps.setInt(
                        1,
                        Integer.parseInt(p[1])
                    );

                    return ps.executeUpdate() > 0
                        ? "OK: Student deleted."
                        : "NOT FOUND";
                }
            }

            default:

                return "ERROR: Unknown command.";
        }
    }

    private static void require(
            String[] parts, int count) {

        if (parts.length != count) {

            throw new IllegalArgumentException(
                "Invalid command format."
            );
        }
    }

    private static String row(ResultSet rs)
            throws SQLException {

        return String.format(
            "ID=%d | Name=%s | Email=%s | Department=%s | Created=%s",

            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("email"),
            rs.getString("department"),
            rs.getTimestamp("created_at")
        );
    }
}
