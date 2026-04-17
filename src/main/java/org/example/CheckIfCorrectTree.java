package org.example;

import org.example.Graph.Graph;

public class CheckIfCorrectTree {
    public static void main(String[] args) {
        int[][] matrix = new int[][] {
                { 0, 5, 1, 6, 0 },
                { 5, 0, 3, 0, 4 },
                { 1, 3, 0, 7, 2 },
                { 6, 0, 7, 0, 1 },
                { 0, 4, 2, 1, 0 }
        };

        Graph graph = new Graph(matrix);

        BoruvkaSequential boruvka = new BoruvkaSequential(graph);
        Graph mst = boruvka.getMST();
        System.out.print("Graph: \n");
        System.out.println(mst.toString());
        System.out.printf("Weights sum: %d", mst.getSumOfWeights());
    }
}
