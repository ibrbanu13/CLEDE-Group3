package src.cli;

import src.CledeException;
import src.model.Package;
import src.structures.PackageAVL;

public class AvlDemo {

    public static void run(String[] tokens) {
        if (tokens.length == 0) {
            sequence("RR case (insert 10, 20, 30)", "10", "20", "30");
            sequence("LL case (insert 30, 20, 10)", "30", "20", "10");
            sequence("LR case (insert 30, 10, 20)", "30", "10", "20");
            sequence("RL case (insert 10, 30, 20)", "10", "30", "20");
            sequence("Rebalance on delete (insert 20, 10, 30, 5, then delete 30)",
                     "20", "10", "30", "5", "-30");
        } else {
            sequence("Custom sequence", tokens);
        }
    }

    private static void sequence(String title, String... tokens) {
        System.out.println("\n== " + title + " ==");
        PackageAVL tree = new PackageAVL();
        tree.setVerbose(true);

        for (String token : tokens) {
            int n = Integer.parseInt(token);
            if (n > 0) {
                System.out.println("insert P" + n);
                tree.insert(new Package("P" + n, "A", 1, 1));
            } else if (n < 0) {
                System.out.println("delete P" + (-n));
                tree.delete(-n);
            } else {
                throw new CledeException("Package numbers must be non-zero (use -N to delete N).");
            }
        }

        StringBuilder order = new StringBuilder();
        for (Package p : tree.toArray()) {
            if (order.length() > 0) order.append(", ");
            order.append(p.getId());
        }

        System.out.println("Root: " + (tree.size() == 0 ? "(empty)" : "P" + tree.rootId())
                + ", height: " + tree.height() + ", size: " + tree.size());
        System.out.println("Rotations: RR=" + tree.rrCount() + " LL=" + tree.llCount()
                + " LR=" + tree.lrCount() + " RL=" + tree.rlCount()
                + " (total " + tree.rotationCount() + ")");
        System.out.println("In-order: " + order);
        System.out.println("Balanced: " + tree.isBalanced());
    }
}