package org.example.BoruvkaParallelAtomicReferenceArray;

import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReferenceArray;

import static org.example.Subset.findSubsetRoot;

public class UpdateAtomicReferenceCallable implements Callable<Void> {
    private final Subset[] subsets;
    private final Graph graph;
    private final int indexStart;
    private final int indexEnd;
    private final AtomicReferenceArray<Edge> globalCheapest;

    public UpdateAtomicReferenceCallable(Subset[] subsets, int indexStart, int indexEnd,
                                         Graph graph, AtomicReferenceArray<Edge> globalCheapest) {
        this.subsets = subsets;
        this.indexStart = indexStart;
        this.indexEnd = indexEnd;
        this.graph = graph;
        this.globalCheapest = globalCheapest;
    }

    @Override
    public Void call() {
        for (int i = indexStart; i <= indexEnd; i++) {
            var edge = graph.getEdges().get(i);
            int set1 = findSubsetRoot(subsets, edge.source());
            int set2 = findSubsetRoot(subsets, edge.destination());

            if (set1 == set2) continue;

            updateCheapestAtomic(set1, edge);
            updateCheapestAtomic(set2, edge);
        }
        return null;
    }

    private void updateCheapestAtomic(int setIdx, Edge newEdge) {
        Edge currentGlobal = globalCheapest.get(setIdx);
        if (!shouldChangeCheapest(newEdge, currentGlobal)) return;

        while (true) {
            if (globalCheapest.compareAndSet(setIdx, currentGlobal, newEdge)) break;

            currentGlobal = globalCheapest.get(setIdx);
            if (!shouldChangeCheapest(newEdge, currentGlobal)) break;
        }
    }

    private boolean shouldChangeCheapest(Edge edge, Edge cheapest) {
        return cheapest == null || (cheapest.weight() == edge.weight() && edge.hashCode() < cheapest.hashCode()) ||
                cheapest.weight() > edge.weight();
    }
}
