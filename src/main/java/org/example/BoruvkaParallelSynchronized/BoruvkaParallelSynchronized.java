package org.example.BoruvkaParallelSynchronized;

import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class BoruvkaParallelSynchronized {

    private final Graph graph;
    private final int numThreads;

    public BoruvkaParallelSynchronized(Graph graph, int numThreads) {
        this.graph = graph;
        this.numThreads = numThreads;
    }

    public int getMST() {
        var subsets = new Subset[graph.getNumVertices()];
        var cheapest = new Edge[graph.getNumVertices()];
        var mstWeight = 0;

        for (int v = 0; v < graph.getNumVertices(); v++)
        {
            subsets[v] = new Subset(v, 0);
            cheapest[v] = null;
        }

        var treesNumber = graph.getNumVertices();
        ExecutorService pool = Executors.newFixedThreadPool(numThreads);

        while(treesNumber > 1) {
            for(int v = 0; v < graph.getNumVertices(); v++) {
                cheapest[v] = null;
            }

            int totalEdges = graph.getEdges().size();
            int chunkSize = (totalEdges + numThreads - 1) / numThreads;
            List<Future> futures = new ArrayList<>();

            for (int i = 0; i < numThreads; i++) {
                int start = i * chunkSize;
                if (start >= graph.getEdges().size()) break;
                int end = Math.min(start + chunkSize - 1, graph.getEdges().size() - 1);

                UpdateCheapestCallable task = new UpdateCheapestCallable(subsets, cheapest, start, end, graph);

                futures.add(pool.submit(task));
            }

            for (Future<?> future : futures) {
                try {
                    future.get();
                } catch (InterruptedException | ExecutionException e) {
                    e.printStackTrace();
                }
            }

            for (int i = 0; i < graph.getNumVertices(); i++) {
                Edge edge = cheapest[i];

                if (edge != null)
                {
                    int set1 = findSubsetRoot(subsets, edge.source());
                    int set2 = findSubsetRoot(subsets, edge.destination());

                    if (set1 != set2)
                    {
                        mstWeight += edge.weight();

                        mergeSubsets(subsets, set1, set2);
                        treesNumber--;
                    }
                }
            }
        }

        pool.shutdown();

        return mstWeight;
    }

    private int findSubsetRoot(Subset[] subsets, int i) {
        if (subsets[i].root() != i)
            subsets[i].setRoot(findSubsetRoot(subsets, subsets[i].root()));

        return subsets[i].root();
    }

    private void mergeSubsets(Subset[] subsets, int x, int y) {
        int xroot = findSubsetRoot(subsets, x);
        int yroot = findSubsetRoot(subsets, y);

        if (subsets[xroot].getSize() < subsets[yroot].getSize())
            subsets[xroot].setRoot(yroot);
        else if (subsets[xroot].getSize() > subsets[yroot].getSize())
            subsets[yroot].setRoot(xroot);
        else
        {
            subsets[yroot].setRoot(xroot);
            subsets[xroot].setSize(subsets[xroot].getSize() + 1);
        }
    }
}
