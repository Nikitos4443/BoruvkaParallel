package org.example;

import org.example.BoruvkaForkJoin.BoruvkaForkJoin;
import org.example.BoruvkaForkJoinAtomic.BoruvkaForkJoinAtomic;
import org.example.BoruvkaParallelAtomicReferenceArray.BoruvkaParallelAtomicReferenceArray;
import org.example.BoruvkaParallelFullParallelization.BoruvkaParallelFullParallelization;
import org.example.BoruvkaParallelSynchronized.BoruvkaParallelSynchronized;
import org.example.BoruvkaParallelSeparateCheapest.BoruvkaParallelSeparateCheapest;
import org.example.Graph.Edge;
import org.example.Graph.Graph;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoruvkaTest {

    private static final int[][] MATRIX = {
            {0, 5, 1, 6, 0},
            {5, 0, 3, 0, 4},
            {1, 3, 0, 7, 2},
            {6, 0, 7, 0, 1},
            {0, 4, 2, 1, 0}
    };

    private static final int EXPECTED_MST_WEIGHT = 7;
    private static final int EXPECTED_EDGE_COUNT = 4;

    private Graph graph;

    @BeforeEach
    void setUp() {
        graph = new Graph(MATRIX);
    }

    private void assertMstGraph(Graph mst) {
        assertNotNull(mst);
        assertEquals(EXPECTED_EDGE_COUNT, mst.getEdges().size(),
                "MST must have exactly n-1 edges");
        assertEquals(EXPECTED_MST_WEIGHT, mst.getSumOfWeights(),
                "MST total weight must equal expected value");
    }

    @Test
    void boruvkaSequential_smallGraph_correctMST() {
        BoruvkaSequential alg = new BoruvkaSequential(graph);
        assertMstGraph(alg.getMST());
    }

    @Test
    void kruskalSequential_smallGraph_correctMST() {
        KruskalSequential alg = new KruskalSequential(graph);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaForkJoin_singleThread_correctMST() {
        BoruvkaForkJoin alg = new BoruvkaForkJoin(graph, 1);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaForkJoin_multiThread_correctMST() {
        BoruvkaForkJoin alg = new BoruvkaForkJoin(graph, 4);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaForkJoinAtomic_singleThread_correctMST() {
        BoruvkaForkJoinAtomic alg = new BoruvkaForkJoinAtomic(graph, 1);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaForkJoinAtomic_multiThread_correctMST() {
        BoruvkaForkJoinAtomic alg = new BoruvkaForkJoinAtomic(graph, 4);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaParallelSecondStage_singleThread_correctWeight() {
        BoruvkaParallelSynchronized alg = new BoruvkaParallelSynchronized(graph, 1);
        assertEquals(EXPECTED_MST_WEIGHT, alg.getMST());
    }

    @Test
    void boruvkaParallelSecondStage_multiThread_correctWeight() {
        BoruvkaParallelSynchronized alg = new BoruvkaParallelSynchronized(graph, 4);
        assertEquals(EXPECTED_MST_WEIGHT, alg.getMST());
    }

    @Test
    void boruvkaParallelThirdStage_singleThread_correctMST() {
        BoruvkaParallelSeparateCheapest alg = new BoruvkaParallelSeparateCheapest(graph, 1);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaParallelThirdStage_multiThread_correctMST() {
        BoruvkaParallelSeparateCheapest alg = new BoruvkaParallelSeparateCheapest(graph, 4);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaParallelFourthStage_singleThread_correctWeight() {
        BoruvkaParallelFullParallelization alg = new BoruvkaParallelFullParallelization(graph, 1);
        assertEquals(EXPECTED_MST_WEIGHT, alg.getMST());
    }

    @Test
    void boruvkaParallelFourthStage_multiThread_correctWeight() {
        BoruvkaParallelFullParallelization alg = new BoruvkaParallelFullParallelization(graph, 4);
        assertEquals(EXPECTED_MST_WEIGHT, alg.getMST());
    }

    @Test
    void boruvkaParallelAtomicReferenceArray_singleThread_correctMST() {
        BoruvkaParallelAtomicReferenceArray alg = new BoruvkaParallelAtomicReferenceArray(graph, 1);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaParallelAtomicReferenceArray_multiThread_correctMST() {
        BoruvkaParallelAtomicReferenceArray alg = new BoruvkaParallelAtomicReferenceArray(graph, 4);
        assertMstGraph(alg.getMST());
    }

    @Test
    void boruvkaSequential_singleEdgeGraph_correctMST() {
        Graph g = new Graph(List.of(new Edge(0, 1, 10), new Edge(1, 0, 10)), 2);
        BoruvkaSequential alg = new BoruvkaSequential(g);
        Graph mst = alg.getMST();
        assertEquals(1, mst.getEdges().size());
        assertEquals(10, mst.getSumOfWeights());
    }

    @Test
    void kruskalSequential_singleEdgeGraph_correctMST() {
        Graph g = new Graph(List.of(new Edge(0, 1, 10), new Edge(1, 0, 10)), 2);
        KruskalSequential alg = new KruskalSequential(g);
        Graph mst = alg.getMST();
        assertEquals(1, mst.getEdges().size());
        assertEquals(10, mst.getSumOfWeights());
    }

    @Test
    void allImplementations_agreeOnWeight() {
        int seq = new BoruvkaSequential(graph).getMST().getSumOfWeights();
        int kruskal = new KruskalSequential(graph).getMST().getSumOfWeights();
        int fj = new BoruvkaForkJoin(graph, 2).getMST().getSumOfWeights();
        int fjAtomic = new BoruvkaForkJoinAtomic(graph, 2).getMST().getSumOfWeights();
        int p2 = new BoruvkaParallelSynchronized(graph, 2).getMST();
        int p3 = new BoruvkaParallelSeparateCheapest(graph, 2).getMST().getSumOfWeights();
        int p4 = new BoruvkaParallelFullParallelization(graph, 2).getMST();
        int pf = new BoruvkaParallelAtomicReferenceArray(graph, 2).getMST().getSumOfWeights();

        assertEquals(seq, kruskal);
        assertEquals(seq, fj);
        assertEquals(seq, fjAtomic);
        assertEquals(seq, p2);
        assertEquals(seq, p3);
        assertEquals(seq, p4);
        assertEquals(seq, pf);
    }
}

