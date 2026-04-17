package org.example.BoruvkaParallelSynchronized;


import org.example.Graph.Edge;

import org.example.Graph.Graph;

import org.example.Subset;


import java.util.concurrent.Callable;

public class UpdateCheapestCallable implements Callable<Void> {
    private final Subset[] subsets;
    private final Edge[] cheapest;
    private final Graph graph;
    private final int indexStart;
    private final int indexEnd;

    public UpdateCheapestCallable(Subset[] subsets, Edge[] cheapest, int indexStart, int indexEnd, Graph graph) {
        this.subsets = subsets;
        this.cheapest = cheapest;
        this.indexStart = indexStart;
        this.indexEnd = indexEnd;
        this.graph = graph;
    }

    @Override
    public Void call() {
        for (int i = indexStart; i <= indexEnd; i++) {
            var edge = graph.getEdges().get(i);

            int set1 = findSubsetRoot(subsets, edge.source());
            int set2 = findSubsetRoot(subsets, edge.destination());

            if (set1 == set2)
                continue;

            updateCheapest(set1, edge);
            updateCheapest(set2, edge);

        }
        return null;
    }


    private int findSubsetRoot(Subset[] subsets, int i) {
        int curr = i;

        while (subsets[curr].root() != curr) {
            curr = subsets[curr].root();
        }
        return curr;
    }


    private void updateCheapest(int setIdx, Edge edge) {
        synchronized (subsets[setIdx]) {
            if (shouldChangeCheapest(edge, cheapest[setIdx])) {
                cheapest[setIdx] = edge;
            }
        }
    }

    private boolean shouldChangeCheapest(Edge edge, Edge cheapest) {
        return cheapest == null || (cheapest.weight() == edge.weight() && edge.hashCode() < cheapest.hashCode()) ||
                cheapest.weight() > edge.weight();
    }
}