package org.example.BoruvkaForkJoin;

import org.example.AbstractBoruvka;
import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.List;
import java.util.concurrent.ForkJoinPool;

public class BoruvkaForkJoin extends AbstractBoruvka {
    private final int THRESHOLD;
    private final int numThreads;
    private ForkJoinPool pool;

    public BoruvkaForkJoin(Graph graph, int numThreads) {
        super(graph);
        this.numThreads = numThreads;
        this.THRESHOLD = 100000;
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

        CheapestEdgeTask rootTask = new CheapestEdgeTask(
                allEdges,
                0,
                allEdges.size(),
                subsets,
                numVertices,
                THRESHOLD
        );

        return pool.invoke(rootTask);
    }
}