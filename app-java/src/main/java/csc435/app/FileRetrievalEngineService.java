package csc435.app;

import io.grpc.stub.StreamObserver;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FileRetrievalEngineService extends FileRetrievalEngineGrpc.FileRetrievalEngineImplBase {
    private IndexStore store;
    private int nextClientId = 1;  // Reset only if store is new

    public FileRetrievalEngineService(IndexStore store) {
        this.store = store;
    }

    @Override
    public void register(com.google.protobuf.Empty request, StreamObserver<RegisterRep> responseObserver) {
        responseObserver.onNext(doRegister());
        responseObserver.onCompleted();
    }

    @Override
    public void computeIndex(IndexReq request, StreamObserver<IndexRep> responseObserver) {
        responseObserver.onNext(doIndex(request));
        responseObserver.onCompleted();
    }

    @Override
    public void computeSearch(SearchReq request, StreamObserver<SearchRep> responseObserver) {
        responseObserver.onNext(doSearch(request));
        responseObserver.onCompleted();
    }

    private RegisterRep doRegister() {
        int clientId = nextClientId++;
        return RegisterRep.newBuilder().setClientId(clientId).build();
    }

    private IndexRep doIndex(IndexReq request) {
        long docNumber = store.putDocument(request.getDocumentPath(), request.getClientId());
        store.updateIndex(docNumber, new HashMap<>(request.getWordFrequenciesMap()));
        return IndexRep.newBuilder().setAck("OK").build();
    }

    private SearchRep doSearch(SearchReq request) {
        Map<Long, Long> combinedResults = null;
        for (String term : request.getTermsList()) {
            ArrayList<IndexStore.DocFreqPair> termResults = store.lookupIndex(term.toLowerCase());
            Map<Long, Long> docFrequencies = new HashMap<>();
            for (IndexStore.DocFreqPair pair : termResults) {
                docFrequencies.put(pair.documentNumber, pair.wordFrequency);
            }

            if (combinedResults == null) {
                combinedResults = docFrequencies;
            } else {
                combinedResults.keySet().retainAll(docFrequencies.keySet());
                for (Long doc : combinedResults.keySet()) {
                    combinedResults.put(doc, combinedResults.get(doc) + docFrequencies.get(doc));
                }
            }
        }

        SearchRep.Builder reply = SearchRep.newBuilder();
        if (combinedResults == null || combinedResults.isEmpty()) {
            return reply.build();
        }

        Map<String, Long> searchResults = new HashMap<>();
        ArrayList<Map.Entry<Long, Long>> sortedResults = new ArrayList<>(combinedResults.entrySet());
        sortedResults.sort(Map.Entry.<Long, Long>comparingByValue().reversed());
        for (int i = 0; i < Math.min(10, sortedResults.size()); i++) {
            Map.Entry<Long, Long> entry = sortedResults.get(i);
            String path = store.getDocument(entry.getKey());
            int clientId = store.getClientId(entry.getKey());
            searchResults.put("Client " + clientId + ":" + path, entry.getValue());
        }
        reply.putAllSearchResults(searchResults);
        return reply.build();
    }
}
