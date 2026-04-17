package org.example.BoruvkaParallelAtomicReferenceArray;

import org.example.AbstractBoruvka;
import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReferenceArray;

public class BoruvkaParallelAtomicReferenceArray extends AbstractBoruvka {

    private final int numThreads;
    private ExecutorService pool;

    public BoruvkaParallelAtomicReferenceArray(Graph graph, int numThreads) {
        super(graph);
        this.numThreads = numThreads;
    }

    @Override
    public Graph getMST() {
        this.pool = Executors.newFixedThreadPool(numThreads);
        try {
            return super.getMST();
        } finally {
            pool.shutdown();
        }
    }

    @Override
    protected Edge[] findCheapestEdges(Subset[] subsets) {
        int n = graph.getNumVertices();
        AtomicReferenceArray<Edge> atomicCheapest = new AtomicReferenceArray<>(n);

        int totalEdges = graph.getEdges().size();
        int chunkSize = (totalEdges + numThreads - 1) / numThreads;
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            int start = i * chunkSize;
            if (start >= totalEdges) break;
            int end = Math.min(start + chunkSize - 1, totalEdges - 1);

            tasks.add(new UpdateAtomicReferenceCallable(subsets, start, end, graph, atomicCheapest));
        }

        try {
            pool.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            e.printStackTrace();
        }

        Edge[] cheapest = new Edge[n];
        for (int i = 0; i < n; i++) {
            cheapest[i] = atomicCheapest.get(i);
        }

        return cheapest;
    }
}