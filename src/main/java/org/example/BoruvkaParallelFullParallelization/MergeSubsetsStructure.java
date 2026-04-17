package org.example.BoruvkaParallelFullParallelization;

import org.example.Subset;

public class MergeSubsetsStructure {

    public int totalTreesReduced;
    public int mstWeight;
    public Subset[] subsets;

    public MergeSubsetsStructure(int totalTreesReduced, int mstWeight, Subset[] subsets) {
        this.totalTreesReduced = totalTreesReduced;
        this.mstWeight = mstWeight;
        this.subsets = subsets;
    }
}
