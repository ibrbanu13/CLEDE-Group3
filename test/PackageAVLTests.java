package test;

import src.model.Package;
import src.structures.PackageAVL;
import java.util.Random;

public class PackageAVLTests {
    public static void run() {
        System.out.println("--- PackageAVL ---");
        rrCase();
        llCase();
        lrCase();
        rlCase();
        deleteRebalance();
        sortedStress();
        randomStress();
        inheritedErrors();
    }

    static PackageAVL build(int... keys) {
        PackageAVL t = new PackageAVL();
        for (int k : keys) t.insert(TestUtil.pkg(k));
        return t;
    }

    static void rrCase() {
        PackageAVL t = build(10, 20, 30);
        TestUtil.checkEquals("AVL RR: root", 20, t.rootId());
        TestUtil.check("AVL RR: counted once", t.rrCount() == 1 && t.rotationCount() == 1);
        TestUtil.check("AVL RR: balanced", t.isBalanced());
    }

    static void llCase() {
        PackageAVL t = build(30, 20, 10);
        TestUtil.checkEquals("AVL LL: root", 20, t.rootId());
        TestUtil.check("AVL LL: counted once", t.llCount() == 1 && t.rotationCount() == 1);
        TestUtil.check("AVL LL: balanced", t.isBalanced());
    }

    static void lrCase() {
        PackageAVL t = build(30, 10, 20);
        TestUtil.checkEquals("AVL LR: root", 20, t.rootId());
        TestUtil.check("AVL LR: counted once", t.lrCount() == 1 && t.rotationCount() == 1);
        TestUtil.check("AVL LR: balanced", t.isBalanced());
    }

    static void rlCase() {
        PackageAVL t = build(10, 30, 20);
        TestUtil.checkEquals("AVL RL: root", 20, t.rootId());
        TestUtil.check("AVL RL: counted once", t.rlCount() == 1 && t.rotationCount() == 1);
        TestUtil.check("AVL RL: balanced", t.isBalanced());
    }

    static void deleteRebalance() {
        PackageAVL t = build(20, 10, 30, 5);
        TestUtil.checkEquals("AVL delete setup: no rotations yet", 0, t.rotationCount());
        t.delete(30);   // 20 becomes left-heavy -> LL rotation
        TestUtil.checkEquals("AVL delete: root becomes 10", 10, t.rootId());
        TestUtil.checkEquals("AVL delete: LL counted", 1, t.llCount());
        TestUtil.check("AVL delete: balanced", t.isBalanced());
    }

    static void sortedStress() {
        PackageAVL t = new PackageAVL();
        for (int i = 1; i <= 1000; i++) t.insert(TestUtil.pkg(i));
        TestUtil.checkEquals("AVL sorted 1..1000: size", 1000, t.size());
        TestUtil.check("AVL sorted 1..1000: balanced", t.isBalanced());
        TestUtil.check("AVL sorted 1..1000: height <= 14", t.height() <= 14);
    }

    static void randomStress() {
        PackageAVL t = new PackageAVL();
        Random rnd = new Random(42);            // fixed seed: repeatable
        boolean[] present = new boolean[200];
        int expected = 0;
        boolean allBalanced = true;

        for (int step = 0; step < 2000; step++) {
            int id = 1 + rnd.nextInt(199);
            if (present[id]) { t.delete(id); present[id] = false; expected--; }
            else             { t.insert(TestUtil.pkg(id)); present[id] = true; expected++; }
            if (!t.isBalanced()) allBalanced = false;
        }

        TestUtil.check("AVL random: balanced after every step", allBalanced);
        TestUtil.checkEquals("AVL random: size matches", expected, t.size());

        Package[] a = t.toArray();
        boolean sorted = true, matches = true;
        for (int i = 0; i < a.length; i++) {
            if (i > 0 && a[i - 1].getNumericId() >= a[i].getNumericId()) sorted = false;
            if (!present[a[i].getNumericId()]) matches = false;
        }
        TestUtil.check("AVL random: in-order sorted", sorted);
        TestUtil.check("AVL random: contents match", matches);
    }

    static void inheritedErrors() {
        PackageAVL t = build(1, 2);
        TestUtil.expectError("AVL duplicate insert throws", () -> t.insert(TestUtil.pkg(1)));
        TestUtil.expectError("AVL delete missing throws", () -> t.delete(99));
        TestUtil.checkEquals("AVL errors leave size at 2", 2, t.size());
    }
}