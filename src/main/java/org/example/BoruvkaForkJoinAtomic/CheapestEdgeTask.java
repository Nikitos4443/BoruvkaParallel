package org.example.BoruvkaForkJoinAtomic;

import org.example.Graph.Edge;
import org.example.Subset;
import java.util.List;
import java.util.concurrent.RecursiveAction;
import java.util.concurrent.atomic.AtomicReferenceArray;

import static org.example.Subset.findSubsetRoot;

public class CheapestEdgeTask extends RecursiveAction {
    private final List<Edge> edges;
    private final int start;
    private final int end;
    private final Subset[] subsets;
    private final AtomicReferenceArray<Edge> cheapestArray;
    private final int threshold;

    public CheapestEdgeTask(List<Edge> edges, int start, int end,
                            Subset[] subsets, AtomicReferenceArray<Edge> cheapestArray, int threshold) {
        this.edges = edges;
        this.start = start;
        this.end = end;
        this.subsets = subsets;
        this.cheapestArray = cheapestArray;
        this.threshold = threshold;
    }

    @Override
    protected void compute() {
        if (end - start <= threshold) {
            computeLocally();
        } else {
            int mid = (start + end) / 2;
            invokeAll(
                    new CheapestEdgeTask(edges, start, mid, subsets, cheapestArray, threshold),
                    new CheapestEdgeTask(edges, mid, end, subsets, cheapestArray, threshold)
            );
        }
    }

    private void computeLocally() {
        for (int i = start; i < end; i++) {
            Edge edge = edges.get(i);

            int set1 = findSubsetRoot(subsets, edge.source());
            int set2 = findSubsetRoot(subsets, edge.destination());

            if (set1 == set2) continue;

            updateAtomic(set1, edge);
            updateAtomic(set2, edge);
        }
    }

    private void updateAtomic(int index, Edge newEdge) {
        cheapestArray.accumulateAndGet(index, newEdge, (oldEdge, candidate) -> {
            if (oldEdge == null) return candidate;
            return (candidate.weight() < oldEdge.weight()) ? candidate : oldEdge;
        });
    }
}
