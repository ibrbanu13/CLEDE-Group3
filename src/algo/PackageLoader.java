package src.algo;

import src.CledeException;
import src.model.Package;

public class PackageLoader {

    public static class Result {
        private final int totalValue;
        private final int totalWeight;
        private final Package[] chosen;

        private Result(int totalValue, int totalWeight, Package[] chosen) {
            this.totalValue = totalValue;
            this.totalWeight = totalWeight;
            this.chosen = chosen;
        }

        public int getTotalValue() { return totalValue; }
        public int getTotalWeight() { return totalWeight; }
        public Package[] getChosen() { return chosen; }
    }

    public static Result load(Package[] items, int capacity) {
        if (items == null) throw new CledeException("Package list is null");
        if (capacity < 0) throw new CledeException("Capacity must be nonnegative: " + capacity);
        for (Package p : items) {
            if (p == null) throw new CledeException("Package list contains a null entry");
            if (p.getWeight() < 0 || p.getValue() < 0)
                throw new CledeException("Weight and value must be nonnegative: " + p.getId());
        }

        int n = items.length;
        int[][] dp = new int[n + 1][capacity + 1];

        for (int i=1; i<=n; i++) {
            int weight = items[i-1].getWeight();
            int value = items[i-1].getValue();
            for (int currentCapacity=0; currentCapacity<=capacity; currentCapacity++){
                dp[i][currentCapacity] = dp[i-1][currentCapacity];
                if (weight <= currentCapacity) {
                    dp[i][currentCapacity] = Math.max(dp[i][currentCapacity],
                            dp[i-1][currentCapacity - weight] + value);
                }
            }
        }

        boolean[] taken = new boolean[n];
        int count = 0, weight = 0, c = capacity;
        for (int i=n; i>=1; i--) {
            if(dp[i][c] != dp[i-1][c]) {
                taken[i-1] = true;
                weight += items[i-1].getWeight();
                c -= items[i-1].getWeight();
                count++;
            }
        }

        Package[] chosen = new Package[count];
        int index = 0;
        for (int i=0; i<n; i++) {
            if(taken[i]) chosen[index++] = items[i];
        }

        return new Result(dp[n][capacity], weight, chosen);
    }
}