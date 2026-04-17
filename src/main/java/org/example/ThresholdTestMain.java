package org.example;

import org.example.BoruvkaForkJoin.BoruvkaForkJoin;
import org.example.Graph.Graph;

public class ThresholdTestMain {
    public static void main(String[] args) {
        int[] sizes = {5000, 9000, 13000};
        int[] threadsConfig = {12};
        int[] thresholds = {20000, 50000, 100000, 200000};

        double density = 0.6;
        int maxWeight = 1000;

        System.out.println("--- Generating Graphs for Threshold Tuning ---");
        Graph[] graphs = new Graph[sizes.length];
        for (int i = 0; i < sizes.length; i++) {
            var matrix = WeightMatrixGenerator.generateMatrix(sizes[i], maxWeight, density, 42);
            graphs[i] = new Graph(matrix);
            System.out.println("Graph " + sizes[i] + " vertices generated.");
        }

        System.out.println("\n--- Starting Threshold Sensitivity Analysis ---");
        System.out.println("Format: Vertices | Threads | Threshold | Avg Time | MST Sum");
        System.out.println("-----------------------------------------------------------------------");

        for (int sizeIdx = 0; sizeIdx < sizes.length; sizeIdx++) {
            Graph currentGraph = graphs[sizeIdx];
            int numVertices = sizes[sizeIdx];

            for (int threads : threadsConfig) {
                for (int threshold : thresholds) {

                    BoruvkaForkJoin algorithm = new BoruvkaForkJoin(currentGraph, threads);

                    for (int w = 0; w < 2; w++) {
                        algorithm.getMST();
                    }

                    int runs = 20;
                    long totalTime = 0;
                    int lastMst = 0;

                    for (int r = 0; r < runs; r++) {
                        long start = System.nanoTime();
                        lastMst = algorithm.getMST().getSumOfWeights();
                        long end = System.nanoTime();
                        totalTime += (end - start);
                    }

                    long avgTimeMs = (totalTime / runs) / 1_000_000;

                    System.out.printf("V: %6d | T: %2d | Th: %6d | Time: %4d ms | MST: %d%n",
                            numVertices, threads, threshold, avgTimeMs, lastMst);
                }
                System.out.println("-----------------------------------------------------------------------");
            }
        }
    }
}