package org.batista.networking;

import org.batista.networking.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class Networking {
    private Client client = null;
    private Server server = null;
    private static final int TIMEOUT_MS = 500;
    // math aint mathing
    private static final int THREAD_POOL_SIZE = Runtime.getRuntime().availableProcessors() * 2;
    private static final String target = "127.0.0.1";//"192.168.1.1"; // hope im not wrong
    private static List<Future<Integer>> futures = new ArrayList<>();
    private ArrayList<Integer> ports = new ArrayList<Integer>();

    public Networking(String[] behave) throws IOException, InterruptedException {
        //checkPortsOnTheStart(); i fucking hate multithreaded java
        //final int port = ports.getFirst();
        if (clientOrServer(behave)) client = new Client(target, 6767);
        else if (!clientOrServer(behave)) server = new Server(6767);
    }

    public boolean clientOrServer(String[] behave) {
        for (String val : behave) {
            if (val.equals("client")) return true;
            if (val.equals("server")) return false;
        }
        return true;
    }

    public void checkPortsOnTheStart() throws InterruptedException {
        int startPort = 1;
        int endPort = 1000; // dont need more

        //thread pool for the executor
        ExecutorService executor = new ThreadPoolExecutor(
                THREAD_POOL_SIZE,
                THREAD_POOL_SIZE,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(1000)
        );
        // scans
        for (int port = startPort; port <= endPort; ++port) {
            int finalPort = port; // fucking lambda uses only finals
            Future<Integer> future = (Future<Integer>) executor.submit(() -> scanPort(target, finalPort)); // all hail lambda
            futures.add(future);
        }

        // closes
        for (Future<Integer> future : futures) {
            try {
                ports.add(future.get());
            } catch (ExecutionException e) {
                e.fillInStackTrace();
            }
        }

        executor.shutdown();
    }

    private void scanPort(String target, int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(target, port), TIMEOUT_MS);
            System.out.printf("Port %d is open%n", port);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
