package org.example.BoruvkaParallelSeparateCheapest;

import org.example.AbstractBoruvka;
import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class BoruvkaParallelSeparateCheapest extends AbstractBoruvka {

    private final int numThreads;
    private ExecutorService pool;

    public BoruvkaParallelSeparateCheapest(Graph graph, int numThreads) {
        super(graph);
        this.numThreads = numThreads;
    }

    @Override
    public Graph getMST() {
        this.pool = Executors.newFixedThreadPool(numThreads);
        try {
            return super.getMST();
        } finally {
            this.pool.shutdown();
        }
    }

    @Override
    protected Edge[] findCheapestEdges(Subset[] subsets) {
        int n = graph.getNumVertices();
        int totalEdges = graph.getEdges().size();
        int chunkSize = (totalEdges + numThreads - 1) / numThreads;

        List<Future<Edge[]>> futures = new ArrayList<>();
        Edge[] globalCheapest = new Edge[n];

        try {
            for (int i = 0; i < numThreads; i++) {
                int start = i * chunkSize;
                if (start >= totalEdges) break;
                int end = Math.min(start + chunkSize - 1, totalEdges - 1);

                futures.add(pool.submit(new UpdateSeparateCheapestCallable(subsets, start, end, graph)));
            }

            for (Future<Edge[]> future : futures) {
                Edge[] local = future.get();
                for (int i = 0; i < local.length; i++) {
                    if (local[i] != null) {
                        if (globalCheapest[i] == null || isBetter(local[i], globalCheapest[i])) {
                            globalCheapest[i] = local[i];
                        }
                    }
                }
            }
        } catch (InterruptedException | ExecutionException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }

        return globalCheapest;
    }

    private boolean isBetter(Edge newEdge, Edge currentBest) {
        if (newEdge.weight() < currentBest.weight()) return true;
        if (newEdge.weight() == currentBest.weight()) {
            return newEdge.hashCode() < currentBest.hashCode();
        }
        return false;
    }
}