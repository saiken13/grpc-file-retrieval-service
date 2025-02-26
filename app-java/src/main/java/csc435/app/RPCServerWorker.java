package csc435.app;

import io.grpc.Server;
import io.grpc.ServerBuilder;

public class RPCServerWorker implements Runnable {
    private IndexStore store;
    private Server server;
    private final int port;

    public RPCServerWorker(IndexStore store, int port) {
        this.store = store;
        this.port = port;
    }

    @Override
    public void run() {
        try {
            server = ServerBuilder.forPort(port)
                .addService(new FileRetrievalEngineService(store))
                .build()
                .start();
            System.out.println("✅ Server started on port " + port);
            server.awaitTermination();
        } catch (Exception e) {
            System.err.println("❌ ERROR: Server failed - " + e.getMessage());
        }
    }

    public void shutdown() {
        if (server != null) {
            server.shutdown();
            try {
                server.awaitTermination();
            } catch (InterruptedException e) {
                System.err.println("❌ ERROR: Server shutdown interrupted - " + e.getMessage());
            }
        }
    }
}
