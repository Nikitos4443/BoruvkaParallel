package org.example;

import org.example.Graph.Edge;
import org.example.Graph.Graph;

public class BoruvkaSequential extends AbstractBoruvka {
    public BoruvkaSequential(Graph graph) { super(graph); }

    @Override
    protected Edge[] findCheapestEdges(Subset[] subsets) {
        Edge[] cheapest = new Edge[graph.getNumVertices()];
        for (Edge edge : graph.getEdges()) {
            int set1 = Subset.findSubsetRoot(subsets, edge.source());
            int set2 = Subset.findSubsetRoot(subsets, edge.destination());

            if (set1 == set2) continue;

            if (cheapest[set1] == null || edge.weight() < cheapest[set1].weight())
                cheapest[set1] = edge;
            if (cheapest[set2] == null || edge.weight() < cheapest[set2].weight())
                cheapest[set2] = edge;
        }
        return cheapest;
    }
}
