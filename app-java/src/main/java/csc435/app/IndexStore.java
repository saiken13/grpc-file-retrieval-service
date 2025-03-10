package csc435.app;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class IndexStore {
    private final Map<String, Long> documentMap;
    private final Map<Long, Integer> clientMap;  // New: tracks client ID per document
    private final Map<String, ArrayList<DocFreqPair>> termIndex;
    private final ReentrantLock docLock;
    private final ReentrantLock termLock;
    private long nextDocNumber;

    public static class DocFreqPair {
        public long documentNumber;
        public long wordFrequency;

        public DocFreqPair(long documentNumber, long wordFrequency) {
            this.documentNumber = documentNumber;
            this.wordFrequency = wordFrequency;
        }
    }

    public IndexStore() {
        documentMap = new HashMap<>();
        clientMap = new HashMap<>();
        termIndex = new HashMap<>();
        docLock = new ReentrantLock();
        termLock = new ReentrantLock();
        nextDocNumber = 1;
    }

    public long putDocument(String documentPath, int clientId) {  // Added clientId
        docLock.lock();
        try {
            Long docNumber = documentMap.get(documentPath);
            if (docNumber == null) {
                docNumber = nextDocNumber++;
                documentMap.put(documentPath, docNumber);
                clientMap.put(docNumber, clientId);
            }
            return docNumber;
        } finally {
            docLock.unlock();
        }
    }

    public String getDocument(long documentNumber) {
        docLock.lock();
        try {
            for (Map.Entry<String, Long> entry : documentMap.entrySet()) {
                if (entry.getValue().equals(documentNumber)) {
                    return entry.getKey();
                }
            }
            return "";
        } finally {
            docLock.unlock();
        }
    }

    public int getClientId(long documentNumber) {  // New method
        docLock.lock();
        try {
            return clientMap.getOrDefault(documentNumber, 0);
        } finally {
            docLock.unlock();
        }
    }

    public void updateIndex(long documentNumber, HashMap<String, Long> wordFrequencies) {
        termLock.lock();
        try {
            for (Map.Entry<String, Long> entry : wordFrequencies.entrySet()) {
                String term = entry.getKey().toLowerCase();
                termIndex.computeIfAbsent(term, k -> new ArrayList<>())
                    .add(new DocFreqPair(documentNumber, entry.getValue()));
            }
        } finally {
            termLock.unlock();
        }
    }

    public ArrayList<DocFreqPair> lookupIndex(String term) {
        termLock.lock();
        try {
            return new ArrayList<>(termIndex.getOrDefault(term.toLowerCase(), new ArrayList<>()));
        } finally {
            termLock.unlock();
        }
    }
}
