package org.example;

import java.util.Random;

public class WeightMatrixGenerator {

    public static int[][] generateMatrix(int size, int maxWeight, double density, long seed) {
        int[][] matrix = new int[size][size];
        Random random = new Random(seed);

        for (int i = 0; i < size - 1; i++) {
            int weight = random.nextInt(maxWeight) + 1;
            matrix[i][i+1] = weight;
            matrix[i+1][i] = weight;
        }

        for (int i = 0; i < size; i++) {
            for (int j = i + 1; j < size; j++) {
                if (matrix[i][j] == 0 && random.nextDouble() < density) {
                    int weight = random.nextInt(maxWeight) + 1;
                    matrix[i][j] = weight;
                    matrix[j][i] = weight;
                }
            }
        }
        return matrix;
    }

    public static int[][] generateMatrix(int size, int maxWeight, double density) {
        return generateMatrix(size, maxWeight, density, System.currentTimeMillis());
    }

    public static void printMatrix(int[][] matrix) {
        for (int[] row : matrix) {
            for (int val : row) {
                System.out.printf("%4d ", val);
            }
            System.out.println();
        }
    }
}