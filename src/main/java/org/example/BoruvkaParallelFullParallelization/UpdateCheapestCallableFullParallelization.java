package org.example.BoruvkaParallelFullParallelization;

import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.concurrent.Callable;

import static org.example.Subset.findSubsetRoot;

public class UpdateCheapestCallableFullParallelization implements Callable<Edge[]> {
    private final Subset[] subsets;
    private final Graph graph;
    private final int indexStart;
    private final int indexEnd;

    public UpdateCheapestCallableFullParallelization(Subset[] subsets, int indexStart, int indexEnd, Graph graph) {
        this.subsets = subsets;
        this.indexStart = indexStart;
        this.indexEnd = indexEnd;
        this.graph = graph;
    }

    @Override
    public Edge[] call() {
        Edge[] localCheapest = new Edge[graph.getNumVertices()];

        for (int i = indexStart; i <= indexEnd; i++) {
            var edge = graph.getEdges().get(i);
            int set1 = findSubsetRoot(subsets, edge.source());
            int set2 = findSubsetRoot(subsets, edge.destination());

            if (set1 == set2) continue;

            updateCheapest(localCheapest, set1, edge);
            updateCheapest(localCheapest, set2, edge);
        }

        return localCheapest;
    }

    private void updateCheapest(Edge[] local, int setIdx, Edge edge) {
        if (shouldChangeCheapest(edge, local[setIdx])) {
            local[setIdx] = edge;
        }
    }

    private boolean shouldChangeCheapest(Edge edge, Edge cheapest) {
        return cheapest == null || (cheapest.weight() == edge.weight() && edge.hashCode() < cheapest.hashCode()) ||
                cheapest.weight() > edge.weight();
    }
}
