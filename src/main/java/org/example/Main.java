package org.example;

import org.example.BoruvkaForkJoin.BoruvkaForkJoin;
import org.example.BoruvkaParallelAtomicReferenceArray.BoruvkaParallelAtomicReferenceArray;
import org.example.BoruvkaParallelSeparateCheapest.BoruvkaParallelSeparateCheapest;
import org.example.Graph.Graph;

import java.util.function.BiFunction;

public class Main {
    static void main(String[] args) {
        int[] sizes = {13000};
        int[] threadsConfig = {4, 8, 12, 16};
        int maxWeight = 1000;
        double density = 0.7;
        System.out.println("--- Generating Matrices ---");
        Graph[] graphs = new Graph[sizes.length];
        for (int i = 0; i < sizes.length; i++) {
            var weightMatrix = WeightMatrixGenerator.generateMatrix(sizes[i], maxWeight, density, 5);
            graphs[i] = new Graph(weightMatrix);
            int counter = i + 1;
            System.out.println("--- " + counter + " matrix generated ---");
        }

        System.out.println("--- Start Testing ---");

        measureBoruvka(graphs, sizes, new int[]{1}, (graph, t) -> new BoruvkaSequential(graph), "Boruvka Sequential");
        measureBoruvka(graphs, sizes, threadsConfig, BoruvkaForkJoin::new, "Boruvka ForkJoin");
        measureBoruvka(graphs, sizes, threadsConfig, BoruvkaParallelSeparateCheapest::new, "Boruvka Separate Cheapest");
        measureBoruvka(graphs, sizes, threadsConfig, BoruvkaParallelAtomicReferenceArray::new, "Boruvka AtomicReferenceArray");
    }

    static void measureBoruvka(Graph[] graphs, int[] sizes, int[] threadsConfig, BiFunction<Graph, Integer, BoruvkaAlgorithm> algorithmFactory, String label) {
        int warmUpRuns = 2;
        int realRuns = 20;

        for (int threads : threadsConfig) {
            for (int i = 0; i < sizes.length; i++) {
                BoruvkaAlgorithm algorithm = algorithmFactory.apply(graphs[i], threads);

                for (int w = 0; w < warmUpRuns; w++) {
                    algorithm.getMST();
                }

                long totalTime = 0;
                int lastMst = 0;

                for (int r = 0; r < realRuns; r++) {
                    long start = System.nanoTime();
                    lastMst = algorithm.getMST().getSumOfWeights();
                    long end = System.nanoTime();
                    totalTime += (end - start);
                }

                long averageTimeMs = (totalTime / realRuns) / 1_000_000;

                String fullLabel = (threads > 1) ? String.format("%s (%d threads)", label, threads) : label;
                System.out.printf("Vertices: %6d | %-35s | Avg: %5d ms | MST: %d%n",
                        sizes[i], fullLabel, averageTimeMs, lastMst);
            }
            System.out.println("-----------------------------------------------------------------------");
        }
    }
}