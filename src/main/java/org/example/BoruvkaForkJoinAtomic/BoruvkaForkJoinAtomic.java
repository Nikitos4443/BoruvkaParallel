package org.example.BoruvkaForkJoinAtomic;

import org.example.AbstractBoruvka;
import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.List;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicReferenceArray;

public class BoruvkaForkJoinAtomic extends AbstractBoruvka {

    private final int numThreads;
    private final int threshold;
    private ForkJoinPool pool;

    public BoruvkaForkJoinAtomic(Graph graph, int numThreads) {
        super(graph);
        this.numThreads = numThreads;
        this.threshold = 5000;
    }

    @Override
    public Graph getMST() {
        this.pool = new ForkJoinPool(numThreads);
        try {
            return super.getMST();
        } finally {
            pool.shutdown();
        }
    }

    @Override
    protected Edge[] findCheapestEdges(Subset[] subsets) {
        List<Edge> allEdges = graph.getEdges();
        int numVertices = graph.getNumVertices();

        AtomicReferenceArray<Edge> cheapestAtomic = new AtomicReferenceArray<>(numVertices);

        CheapestEdgeTask rootTask = new CheapestEdgeTask(
                allEdges,
                0,
                allEdges.size(),
                subsets,
                cheapestAtomic,
                threshold
        );

        pool.invoke(rootTask);

        Edge[] result = new Edge[numVertices];
        for (int i = 0; i < numVertices; i++) {
            result[i] = cheapestAtomic.get(i);
        }
        return result;
    }
}