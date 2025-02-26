package csc435.app;

public class ServerProcessingEngine {
    private IndexStore store;
    private RPCServerWorker worker;
    private Thread serverThread;

    public ServerProcessingEngine(IndexStore store) {
        this.store = store;
    }

    public void initialize(int serverPort) {
        worker = new RPCServerWorker(store, serverPort);
        serverThread = new Thread(worker);
        serverThread.start();
    }

    public void shutdown() {
        worker.shutdown();
        try {
            serverThread.join();
        } catch (InterruptedException e) {
            System.err.println("❌ ERROR: Thread join failed - " + e.getMessage());
        }
        System.out.println("✅ Server shut down.");
    }
}
