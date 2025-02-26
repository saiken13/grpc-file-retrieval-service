package csc435.app;

import csc435.app.FileRetrievalEngineGrpc.FileRetrievalEngineBlockingStub;
import io.grpc.ManagedChannel;
import io.grpc.Grpc;
import io.grpc.InsecureChannelCredentials;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ClientProcessingEngine {
    private ManagedChannel channel;
    private FileRetrievalEngineBlockingStub stub;
    private int clientId;  // Changed to int per proto (int32)

    public ClientProcessingEngine() { }

    public IndexResult indexFiles(String folderPath) {
        long startTime = System.nanoTime();
        long totalBytesRead = 0;

        try {
            java.nio.file.Path folder = Paths.get(folderPath);
            if (!Files.exists(folder) || !Files.isDirectory(folder)) {
                System.err.println("❌ ERROR: Directory does not exist or is not a directory - " + folderPath);
                return new IndexResult(0, 0, 0);
            }

            for (java.nio.file.Path filePath : Files.walk(folder).filter(Files::isRegularFile).toList()) {
                String content = new String(Files.readAllBytes(filePath));
                totalBytesRead += content.length();

                Map<String, Long> wordFrequencies = new HashMap<>();
                String[] words = content.split("[^a-zA-Z0-9_-]+");
                for (String word : words) {
                    if (word.length() >= 4) {
                        wordFrequencies.merge(word.toLowerCase(), 1L, Long::sum);
                    }
                }

                IndexReq request = IndexReq.newBuilder()
                    .setClientId(clientId)  // Added per proto
                    .setDocumentPath(filePath.toString())
                    .putAllWordFrequencies(wordFrequencies)
                    .build();
                stub.computeIndex(request);
            }

            double executionTime = (System.nanoTime() - startTime) / 1.0e9;
            double throughputMBps = (totalBytesRead / 1_048_576.0) / executionTime;  // MB/s
            return new IndexResult(executionTime, totalBytesRead, throughputMBps);
        } catch (Exception e) {
            System.err.println("❌ ERROR: Indexing failed - " + e.getMessage());
            return new IndexResult(0, totalBytesRead, 0);
        }
    }

    public SearchResult searchFiles(ArrayList<String> terms) {
        long startTime = System.nanoTime();
        SearchReq request = SearchReq.newBuilder()
            .addAllTerms(terms)
            .build();
        SearchRep response = stub.computeSearch(request);

        ArrayList<DocPathFreqPair> results = new ArrayList<>();
        for (Map.Entry<String, Long> entry : response.getSearchResultsMap().entrySet()) {
            results.add(new DocPathFreqPair("Client " + clientId + ":" + entry.getKey(), entry.getValue()));
        }

        double executionTime = (System.nanoTime() - startTime) / 1.0e9;
        return new SearchResult(executionTime, results, results.size());
    }

    public long getInfo() {
        return clientId;
    }

    public void connect(String serverIP, String serverPort) {
        try {
            channel = Grpc.newChannelBuilder(serverIP + ":" + serverPort, InsecureChannelCredentials.create())
                .build();
            stub = FileRetrievalEngineGrpc.newBlockingStub(channel);
            RegisterRep response = stub.register(com.google.protobuf.Empty.getDefaultInstance());
            clientId = response.getClientId();
            System.out.println("Connection successful!");
        } catch (Exception e) {
            System.err.println("❌ ERROR: Connection failed - " + e.getMessage());
        }
    }

    // Inner classes
    public static class IndexResult {
        public double executionTime;
        public long totalBytesRead;
        public double throughputMBps;

        public IndexResult(double executionTime, long totalBytesRead, double throughputMBps) {
            this.executionTime = executionTime;
            this.totalBytesRead = totalBytesRead;
            this.throughputMBps = throughputMBps;
        }
    }

    public static class DocPathFreqPair {
        public String documentPath;
        public long wordFrequency;

        public DocPathFreqPair(String documentPath, long wordFrequency) {
            this.documentPath = documentPath;
            this.wordFrequency = wordFrequency;
        }
    }

    public static class SearchResult {
        public double executionTime;  // Fixed typo from excutionTime
        public ArrayList<DocPathFreqPair> documentFrequencies;
        public int totalResults;

        public SearchResult(double executionTime, ArrayList<DocPathFreqPair> documentFrequencies, int totalResults) {
            this.executionTime = executionTime;
            this.documentFrequencies = documentFrequencies;  // Fixed to use ArrayList directly
            this.totalResults = totalResults;
        }
    }
}  // Closes ClientProcessingEngine class
