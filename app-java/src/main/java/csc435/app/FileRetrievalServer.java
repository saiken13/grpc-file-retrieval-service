package csc435.app;

public class FileRetrievalServer {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java FileRetrievalServer <port>");
            System.exit(1);
        }

        int serverPort = Integer.parseInt(args[0]);
        
        IndexStore store = new IndexStore();  // Fresh store per run
        ServerProcessingEngine engine = new ServerProcessingEngine(store);
        ServerAppInterface appInterface = new ServerAppInterface(engine);
        
        engine.initialize(serverPort);
        appInterface.readCommands();
    }
}
