package org.example.BoruvkaForkJoin;

import org.example.Graph.Edge;
import org.example.Subset;
import java.util.List;
import java.util.concurrent.RecursiveTask;

import static org.example.Subset.findSubsetRoot;

public class CheapestEdgeTask extends RecursiveTask<Edge[]> {
    private final int THRESHOLD;

    private final List<Edge> edges;
    private final int start;
    private final int end;
    private final Subset[] subsets;
    private final int numVertices;

    public CheapestEdgeTask(List<Edge> edges, int start, int end, Subset[] subsets, int numVertices, int threshold) {
        this.edges = edges;
        this.start = start;
        this.end = end;
        this.subsets = subsets;
        this.numVertices = numVertices;
        THRESHOLD = threshold;
    }

    @Override
    protected Edge[] compute() {
        if (end - start <= THRESHOLD) {
            return computeLocally();
        } else {
            int mid = (start + end) / 2;
            var left = new CheapestEdgeTask(edges, start, mid, subsets, numVertices, THRESHOLD);
            var right = new CheapestEdgeTask(edges, mid, end, subsets, numVertices, THRESHOLD);

            left.fork();
            Edge[] rightResult = right.compute();
            Edge[] leftResult = left.join();

            return mergeResults(leftResult, rightResult);
        }
    }

    private Edge[] computeLocally() {
        Edge[] localCheapest = new Edge[numVertices];
        for (int i = start; i < end; i++) {
            Edge edge = edges.get(i);

            int set1 = findSubsetRoot(subsets, edge.source());
            int set2 = findSubsetRoot(subsets, edge.destination());

            if (set1 == set2) continue;

            updateCheapest(localCheapest, set1, edge);
            updateCheapest(localCheapest, set2, edge);
        }
        return localCheapest;
    }

    private Edge[] mergeResults(Edge[] left, Edge[] right) {
        Edge[] merged = new Edge[numVertices];
        for (int i = 0; i < numVertices; i++) {
            merged[i] = left[i];
            updateCheapest(merged, i, right[i]);
        }
        return merged;
    }

    private void updateCheapest(Edge[] arr, int index, Edge edge) {
        if (edge == null) return;
        if (arr[index] == null || edge.weight() < arr[index].weight()) {
            arr[index] = edge;
        }
    }
}