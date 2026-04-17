package org.example.Graph;

import java.util.ArrayList;
import java.util.List;

public class Graph {
    private final List<Edge> edges;
    private final int numVertices;

    public Graph(List<Edge> edges, int numVertices) {
        this.edges = edges;
        this.numVertices = numVertices;
    }

    public Graph(int[][] weightMatrix) {
        this.numVertices = weightMatrix.length;
        this.edges = new ArrayList<>();

        for (int i = 0; i < numVertices; i++) {
            for (int j = 0; j < weightMatrix[i].length; j++) {
                int weight = weightMatrix[i][j];
                if (weight != 0) {
                    this.edges.add(new Edge(i, j, weight));
                }
            }
        }
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public int getNumVertices() {
        return numVertices;
    }

    public int getSumOfWeights() {
        return edges.stream().mapToInt(Edge::weight).sum();
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Number of vertices: ").append(numVertices).append("\n");
        sb.append("List of unique edges:\n");

        List<Edge> printedEdges = new ArrayList<>();

        for (Edge edge : edges) {
            boolean duplicate = false;
            for (Edge p : printedEdges) {
                if ((p.source() == edge.destination() && p.destination() == edge.source()) ||
                        (p.source() == edge.source() && p.destination() == edge.destination())) {
                    duplicate = true;
                    break;
                }
            }

            if (!duplicate) {
                sb.append(String.format("  Vertex %d --- (weight %d) --- Vertex %d\n",
                        edge.source(), edge.weight(), edge.destination()));
                printedEdges.add(edge);
            }
        }
        return sb.toString();
    }
}
