package csc435.app;

import java.util.ArrayList;
import java.util.Arrays;

public class FileRetrievalBenchmark {
    public static void main(String[] args) {
        if (args.length < 4) {
            System.out.println("Usage: java FileRetrievalBenchmark <serverIP> <serverPort> <numberOfClients> <datasetPath1> [<datasetPath2> ...]");
            System.exit(1);
        }

        String serverIP = args[0];
        String serverPort = args[1];
        int numberOfClients = Integer.parseInt(args[2]);
        ArrayList<String> datasetPaths = new ArrayList<>(Arrays.asList(Arrays.copyOfRange(args, 3, args.length)));

        long startTime = System.nanoTime();
        ArrayList<Thread> threads = new ArrayList<>();
        ArrayList<BenchmarkWorker> workers = new ArrayList<>();

        for (int i = 0; i < numberOfClients; i++) {
            String datasetPath = datasetPaths.get(i % datasetPaths.size());
            BenchmarkWorker worker = new BenchmarkWorker(serverIP, serverPort, datasetPath);
            workers.add(worker);
            Thread thread = new Thread(worker);
            threads.add(thread);
            thread.start();
        }

        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                System.err.println("❌ ERROR: Thread interrupted - " + e.getMessage());
            }
        }

        double indexingTime = (System.nanoTime() - startTime) / 1.0e9;
        System.out.printf("Completed indexing in %.3f seconds%n", indexingTime);

        if (!workers.isEmpty()) {
            BenchmarkWorker searchClient = workers.get(0);
            System.out.println("Searching the");
            searchClient.search(new ArrayList<>(Arrays.asList("the")));
            System.out.println("Searching child-like");
            searchClient.search(new ArrayList<>(Arrays.asList("child-like")));
            System.out.println("Searching distortion AND adaptation");
            searchClient.search(new ArrayList<>(Arrays.asList("distortion", "adaptation")));
        }

        for (BenchmarkWorker worker : workers) {
            worker.disconnect();
        }
    }

    static class BenchmarkWorker implements Runnable {
        private ClientProcessingEngine engine;
        private final String serverIP;
        private final String serverPort;
        private final String datasetPath;

        public BenchmarkWorker(String serverIP, String serverPort, String datasetPath) {
            this.serverIP = serverIP;
            this.serverPort = serverPort;
            this.datasetPath = datasetPath;
            this.engine = new ClientProcessingEngine();
        }

        @Override
        public void run() {
            engine.connect(serverIP, serverPort);
            engine.indexFiles(datasetPath);
        }

        public void search(ArrayList<String> terms) {
            ClientProcessingEngine.SearchResult result = engine.searchFiles(terms);
            System.out.printf("Search completed in %.1f seconds%n", result.executionTime);
            System.out.printf("Search results (top 10 out of %d):%n", result.documentFrequencies.size());
            for (int i = 0; i < Math.min(10, result.documentFrequencies.size()); i++) {
                ClientProcessingEngine.DocPathFreqPair pair = result.documentFrequencies.get(i);
                System.out.printf("* %s:%d%n", pair.documentPath, pair.wordFrequency);
            }
        }

        public void disconnect() {
            // gRPC channel shutdown handled implicitly
        }
    }
}
