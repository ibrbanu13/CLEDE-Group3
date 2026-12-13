package test;

import src.algo.PackageLoader;
import src.model.Package;

public class PackageLoaderTests {
    public static void run() {
        System.out.println("--- PackageLoader ---");
        classicCase();
        everythingFits();
        nothingFits();
        zeroCapacity();
        emptyInput();
        tieRule();
        deterministic();
        invalidInput();
    }

    static boolean has(PackageLoader.Result r, String id) {
        for (Package p : r.getChosen()) if (p.getId().equals(id)) return true;
        return false;
    }

    static void classicCase() {
        Package[] items = { TestUtil.pkg(1, 10, 60), TestUtil.pkg(2, 20, 100), TestUtil.pkg(3, 30, 120) };
        PackageLoader.Result r = PackageLoader.load(items, 50);
        TestUtil.checkEquals("Loader classic: value", 220, r.getTotalValue());
        TestUtil.checkEquals("Loader classic: weight", 50, r.getTotalWeight());
        TestUtil.check("Loader classic: takes P2 and P3",
                r.getChosen().length == 2 && has(r, "P2") && has(r, "P3"));
    }

    static void everythingFits() {
        Package[] items = { TestUtil.pkg(1, 10, 60), TestUtil.pkg(2, 20, 100), TestUtil.pkg(3, 30, 120) };
        PackageLoader.Result r = PackageLoader.load(items, 100);
        TestUtil.checkEquals("Loader all fit: value", 280, r.getTotalValue());
        TestUtil.checkEquals("Loader all fit: count", 3, r.getChosen().length);
    }

    static void nothingFits() {
        PackageLoader.Result r = PackageLoader.load(new Package[]{ TestUtil.pkg(1, 10, 100) }, 5);
        TestUtil.checkEquals("Loader oversized: value", 0, r.getTotalValue());
        TestUtil.checkEquals("Loader oversized: count", 0, r.getChosen().length);
    }

    static void zeroCapacity() {
        PackageLoader.Result r = PackageLoader.load(new Package[]{ TestUtil.pkg(1, 3, 50) }, 0);
        TestUtil.checkEquals("Loader capacity 0: value", 0, r.getTotalValue());
    }

    static void emptyInput() {
        PackageLoader.Result r = PackageLoader.load(new Package[0], 10);
        TestUtil.checkEquals("Loader empty input: value", 0, r.getTotalValue());
        TestUtil.checkEquals("Loader empty input: count", 0, r.getChosen().length);
    }

    static void tieRule() {
        Package[] items = { TestUtil.pkg(1, 5, 10), TestUtil.pkg(2, 5, 10) };
        PackageLoader.Result r = PackageLoader.load(items, 5);
        TestUtil.checkEquals("Loader tie: value", 10, r.getTotalValue());
        TestUtil.check("Loader tie: earlier package chosen",
                r.getChosen().length == 1 && has(r, "P1"));
    }

    static void deterministic() {
        Package[] items = { TestUtil.pkg(1, 5, 10), TestUtil.pkg(2, 5, 10), TestUtil.pkg(3, 4, 7) };
        PackageLoader.Result a = PackageLoader.load(items, 9);
        PackageLoader.Result b = PackageLoader.load(items, 9);
        boolean same = a.getTotalValue() == b.getTotalValue()
                && a.getChosen().length == b.getChosen().length;
        for (int i = 0; same && i < a.getChosen().length; i++) {
            if (!a.getChosen()[i].getId().equals(b.getChosen()[i].getId())) same = false;
        }
        TestUtil.check("Loader deterministic: same input, same output", same);
    }

    static void invalidInput() {
        Package[] items = { TestUtil.pkg(1, 5, 10) };
        TestUtil.expectError("Loader negative capacity throws", () -> PackageLoader.load(items, -1));
        TestUtil.expectError("Loader null array throws", () -> PackageLoader.load(null, 10));
        TestUtil.expectError("Loader negative weight throws",
                () -> PackageLoader.load(new Package[]{ TestUtil.pkg(1, -1, 5) }, 10));
    }
}