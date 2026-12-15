
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class MultiClientTaskSimulator {

    private static final AtomicInteger completed =
            new AtomicInteger();

    private static final Set<Integer> activeClients =
            ConcurrentHashMap.newKeySet();

    static class ClientTask implements Runnable {

        private final int clientId;

        ClientTask(int clientId) {
            this.clientId = clientId;
        }

        @Override
        public void run() {

            activeClients.add(clientId);

            String worker =
                    Thread.currentThread().getName();

            System.out.println(
                    worker + " -> Client " +
                    clientId + " STARTED"
            );

            try {

                Thread.sleep(
                        300 + ThreadLocalRandom.current()
                                .nextInt(700)
                );

                System.out.println(
                        worker + " -> Client " +
                        clientId + " COMPLETED"
                );

                completed.incrementAndGet();

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

                System.out.println(
                        worker + " -> Client " +
                        clientId + " INTERRUPTED"
                );

            } finally {

                activeClients.remove(clientId);
            }
        }
    }

    public static void main(String[] args) {

        ExecutorService pool =
                Executors.newFixedThreadPool(5);

        try {

            for (int id = 1; id <= 20; id++) {

                pool.submit(new ClientTask(id));
            }

        } finally {

            pool.shutdown();

            try {

                if (!pool.awaitTermination(
                        30, TimeUnit.SECONDS)) {

                    pool.shutdownNow();

                    System.out.println(
                            "Some tasks were forced to stop."
                    );
                }

            } catch (InterruptedException e) {

                pool.shutdownNow();

                Thread.currentThread().interrupt();
            }
        }

        System.out.println(
                "\nCompleted Clients: " + completed.get()
        );

        System.out.println(
                "Active Clients: " + activeClients
        );
    }
}
