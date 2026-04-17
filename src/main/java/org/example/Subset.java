package org.example;

public class Subset {
    private int root;
    private int size;

    public static int findSubsetRoot(Subset[] subsets, int i) {
        if (subsets[i].root() != i)
            subsets[i].setRoot(findSubsetRoot(subsets, subsets[i].root()));

        return subsets[i].root();
    }

    public static void mergeSubsets(Subset[] subsets, int x, int y) {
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

    public Subset(int root, int size) {
        this.root = root;
        this.size = size;
    }

    public int root() {
        return root;
    }
    public int getSize() {
        return size;
    }
    public void setRoot(int newRoot) {
        this.root = newRoot;
    }
    public void setSize(int newSize) {
        this.size = newSize;
    }
}
