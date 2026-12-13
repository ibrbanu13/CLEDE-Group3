package test;

import src.model.Package;
import src.structures.PackageBST;
import java.util.Arrays;

public class PackageBSTTests {
    public static void run() {
        System.out.println("--- PackageBST ---");
        emptyTree();
        insertAndFind();
        duplicateRejected();
        deleteLeaf();
        deleteOneChildLeft();
        deleteOneChildRight();
        deleteTwoChildren();
        deleteRoot();
        deleteMissing();
    }

    static int[] ids(PackageBST t) {
        Package[] a = t.toArray();
        int[] out = new int[a.length];
        for (int i = 0; i < a.length; i++) out[i] = a[i].getNumericId();
        return out;
    }

    static PackageBST build(int... keys) {
        PackageBST t = new PackageBST();
        for (int k : keys) t.insert(TestUtil.pkg(k));
        return t;
    }

    static void emptyTree() {
        PackageBST t = new PackageBST();
        TestUtil.check("BST empty: isEmpty", t.isEmpty());
        TestUtil.checkEquals("BST empty: size", 0, t.size());
        TestUtil.check("BST empty: find is null", t.find(1) == null);
        TestUtil.expectError("BST empty: delete throws", () -> t.delete(1));
    }

    static void insertAndFind() {
        PackageBST t = build(50, 30, 70);
        TestUtil.check("BST find hit", t.find(30) != null && t.find(30).getNumericId() == 30);
        TestUtil.check("BST find miss", t.find(99) == null);
        TestUtil.checkEquals("BST size 3", 3, t.size());
        TestUtil.check("BST in-order sorted", Arrays.equals(ids(t), new int[]{30, 50, 70}));
    }

    static void duplicateRejected() {
        PackageBST t = build(5);
        TestUtil.expectError("BST duplicate insert throws", () -> t.insert(TestUtil.pkg(5)));
        TestUtil.checkEquals("BST duplicate leaves size 1", 1, t.size());
        TestUtil.expectError("BST null insert throws", () -> t.insert(null));
    }

    static void deleteLeaf() {
        PackageBST t = build(50, 30, 70);
        t.delete(30);
        TestUtil.check("BST leaf delete: gone", t.find(30) == null);
        TestUtil.check("BST leaf delete: rest intact", Arrays.equals(ids(t), new int[]{50, 70}));
    }

    static void deleteOneChildLeft() {
        PackageBST t = build(50, 30, 20);   // 30 has only a left child
        t.delete(30);
        TestUtil.check("BST one-child (left) delete", Arrays.equals(ids(t), new int[]{20, 50}));
    }

    static void deleteOneChildRight() {
        PackageBST t = build(50, 30, 40);   // 30 has only a right child
        t.delete(30);
        TestUtil.check("BST one-child (right) delete", Arrays.equals(ids(t), new int[]{40, 50}));
    }

    static void deleteTwoChildren() {
        PackageBST t = build(50, 30, 70, 20, 40, 60, 80);
        t.delete(30);
        TestUtil.check("BST two-child delete: gone", t.find(30) == null);
        TestUtil.check("BST two-child delete: order kept",
                Arrays.equals(ids(t), new int[]{20, 40, 50, 60, 70, 80}));
        TestUtil.checkEquals("BST two-child delete: size", 6, t.size());
    }

    static void deleteRoot() {
        PackageBST t = build(50, 30, 70);
        t.delete(50);
        TestUtil.check("BST root delete: order kept", Arrays.equals(ids(t), new int[]{30, 70}));
    }

    static void deleteMissing() {
        PackageBST t = build(1);
        TestUtil.expectError("BST delete missing ID throws", () -> t.delete(99));
        TestUtil.checkEquals("BST delete missing leaves size 1", 1, t.size());
    }
}