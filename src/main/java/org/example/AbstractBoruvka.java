package org.example;

import org.example.Graph.Edge;
import org.example.Graph.Graph;
import java.util.ArrayList;
import java.util.List;

import static org.example.Subset.findSubsetRoot;
import static org.example.Subset.mergeSubsets;

public abstract class AbstractBoruvka implements BoruvkaAlgorithm {
    protected final Graph graph;

    public AbstractBoruvka(Graph graph) {
        this.graph = graph;
    }

    @Override
    public Graph getMST() {
        int numVertices = graph.getNumVertices();
        var subsets = new Subset[numVertices];
        for (int i = 0; i < numVertices; i++) {
            subsets[i] = new Subset(i, 0);
        }

        List<Edge> mstEdges = new ArrayList<>();
        int treesNumber = numVertices;

        while (treesNumber > 1) {
            Edge[] cheapest = findCheapestEdges(subsets);

            boolean combined = false;
            for (int i = 0; i < numVertices; i++) {
                Edge edge = cheapest[i];
                if (edge != null) {
                    int set1 = findSubsetRoot(subsets, edge.source());
                    int set2 = findSubsetRoot(subsets, edge.destination());

                    if (set1 != set2) {
                        mstEdges.add(edge);
                        mergeSubsets(subsets, set1, set2);
                        treesNumber--;
                        combined = true;
                    }
                }
            }

            if (!combined) break;
        }

        return new Graph(mstEdges, numVertices);
    }

    protected abstract Edge[] findCheapestEdges(Subset[] subsets);
}