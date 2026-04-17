package org.example.BoruvkaParallelFullParallelization;

import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.example.Subset;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class BoruvkaParallelFullParallelization {
    private final Graph graph;
    private final int numThreads;

    public BoruvkaParallelFullParallelization(Graph graph, int numThreads) {
        this.graph = graph;
        this.numThreads = numThreads;
    }

    public int getMST() {
        var subsets = new Subset[graph.getNumVertices()];
        var cheapest = new Edge[graph.getNumVertices()];
        var mstWeight = 0;

        for (int v = 0; v < graph.getNumVertices(); v++) {
            subsets[v] = new Subset(v, 0);
        }

        var treesNumber = graph.getNumVertices();
        ExecutorService pool = Executors.newFixedThreadPool(numThreads);

        try {
            while (treesNumber > 1) {
                int totalEdges = graph.getEdges().size();
                int chunkSize = (totalEdges + numThreads - 1) / numThreads;
                List<Future<Edge[]>> futures = new ArrayList<>();

                for (int i = 0; i < numThreads; i++) {
                    int start = i * chunkSize;
                    if (start >= totalEdges) break;
                    int end = Math.min(start + chunkSize - 1, totalEdges - 1);
                    futures.add(pool.submit(new UpdateCheapestCallableFullParallelization(subsets, start, end, graph)));
                }

                for (int v = 0; v < graph.getNumVertices(); v++) cheapest[v] = null;

                for (Future<Edge[]> future : futures) {
                    Edge[] local = future.get();
                    for (int i = 0; i < local.length; i++) {
                        if (local[i] != null) {
                            if (cheapest[i] == null || local[i].weight() < cheapest[i].weight() ||
                                    (local[i].weight() == cheapest[i].weight() && local[i].hashCode() < cheapest[i].hashCode())) {
                                cheapest[i] = local[i];
                            }
                        }
                    }
                }

                int totalVertices = graph.getNumVertices();
                int chunkSizeVertices = (totalVertices + numThreads - 1) / numThreads;
                List<Future<MergeSubsetsStructure>> futuresMerge = new ArrayList<>();

                for (int i = 0; i < numThreads; i++) {
                    int start = i * chunkSizeVertices;
                    if (start >= totalVertices) break;
                    int end = Math.min(start + chunkSizeVertices - 1, totalVertices - 1);

                    futuresMerge.add(pool.submit(new MergeSubsetsCallable(subsets, start, end, cheapest, graph)));
                }

                boolean combined = false;

                for (Future<MergeSubsetsStructure> future : futuresMerge) {
                    MergeSubsetsStructure local = future.get();

                    mstWeight += local.mstWeight;

                    if (local.totalTreesReduced > 0) {
                        treesNumber -= local.totalTreesReduced;
                        combined = true;
                    }
                }

                if (!combined) {
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            pool.shutdown();
        }
        return mstWeight;
    }
}
