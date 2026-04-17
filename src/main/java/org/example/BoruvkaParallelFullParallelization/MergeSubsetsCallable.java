package org.example.BoruvkaParallelFullParallelization;

import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.concurrent.Callable;

import static org.example.Subset.findSubsetRoot;

public class MergeSubsetsCallable implements Callable<MergeSubsetsStructure> {

    private final Subset[] subsets;
    private final Edge[] cheapest;
    private final int indexStart;
    private final int indexEnd;

    public MergeSubsetsCallable(Subset[] subsets, int indexStart, int indexEnd, Edge[] cheapest, Graph graph) {
        this.subsets = subsets;
        this.indexStart = indexStart;
        this.indexEnd = indexEnd;
        this.cheapest = cheapest;
    }

    @Override
    public MergeSubsetsStructure call() {
        int localTreesReduced = 0;
        int localMstWeight = 0;

        for (int i = indexStart; i < indexEnd; i++) {
            Edge edge = cheapest[i];
            if (edge != null) {
                if (mergeSubsetsSafe(subsets, edge.source(), edge.destination())) {
                    localMstWeight += edge.weight();
                    localTreesReduced++;
                }
            }
        }

        return new MergeSubsetsStructure(localTreesReduced, localMstWeight, null);
    }

    private boolean mergeSubsetsSafe(Subset[] subsets, int x, int y) {
        while (true) {
            int xroot = findSubsetRoot(subsets, x);
            int yroot = findSubsetRoot(subsets, y);

            if (xroot == yroot) {
                return false;
            }

            int firstLock = Math.min(xroot, yroot);
            int secondLock = Math.max(xroot, yroot);

            synchronized (subsets[firstLock]) {
                synchronized (subsets[secondLock]) {
                    if (subsets[firstLock].root() == firstLock && subsets[secondLock].root() == secondLock) {

                        if (subsets[xroot].getSize() < subsets[yroot].getSize()) {
                            subsets[xroot].setRoot(yroot);
                        } else if (subsets[xroot].getSize() > subsets[yroot].getSize()) {
                            subsets[yroot].setRoot(xroot);
                        } else {
                            subsets[yroot].setRoot(xroot);
                            subsets[xroot].setSize(subsets[xroot].getSize() + 1);
                        }
                        return true;
                    }
                }
            }
        }
    }
}
