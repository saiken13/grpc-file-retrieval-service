package csc435.app;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class ClientAppInterface {
    private ClientProcessingEngine engine;

    public ClientAppInterface(ClientProcessingEngine engine) {
        this.engine = engine;
    }

    public void readCommands() {
        Scanner sc = new Scanner(System.in);
        String command;
        
        while (true) {
            System.out.print("> ");
            command = sc.nextLine().trim();

            if (command.equals("quit")) {
                System.out.println("Exiting...");
                break;
            }

            if (command.startsWith("connect")) {
                String[] parts = command.split("\\s+", 3);
                if (parts.length != 3) {
                    System.out.println("Usage: connect <server_ip> <port>");
                    continue;
                }
                engine.connect(parts[1], parts[2]);
                continue;
            }

            if (command.equals("get_info")) {
                int clientId = (int) engine.getInfo();
                System.out.println("Client ID: " + clientId);
                continue;
            }
            
            if (command.startsWith("index")) {
                String[] parts = command.split("\\s+", 2);
                if (parts.length != 2) {
                    System.out.println("Usage: index <folder_path>");
                    continue;
                }
                ClientProcessingEngine.IndexResult result = engine.indexFiles(parts[1]);
                System.out.printf("Completed indexing %d bytes of data%n", result.totalBytesRead);
                System.out.printf("Completed indexing in %.3f seconds%n", result.executionTime);
                continue;
            }

            if (command.startsWith("search")) {
                String[] parts = command.split("\\s+", 2);
                if (parts.length != 2) {
                    System.out.println("Usage: search <term1> <term2> ...");
                    continue;
                }
                ClientProcessingEngine.SearchResult result = engine.searchFiles(new ArrayList<>(Arrays.asList(parts[1].split("\\s+"))));
                System.out.printf("Search completed in %.1f seconds%n", result.executionTime);
                System.out.printf("Search results (top 10 out of %d):%n", result.documentFrequencies.size());
                for (int i = 0; i < Math.min(10, result.documentFrequencies.size()); i++) {
                    ClientProcessingEngine.DocPathFreqPair pair = result.documentFrequencies.get(i);
                    System.out.printf("* %s:%d%n", pair.documentPath, pair.wordFrequency);
                }
                continue;
            }

            System.out.println("unrecognized command!");
        }

        sc.close();
    }
}
