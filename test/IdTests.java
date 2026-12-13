package test;

import src.IdUtil;
import src.model.Package;

public class IdTests {
    public static void run() {
        System.out.println("--- IDs ---");
        packageIds();
        otherPrefixes();
        invalidIds();
        numericOrdering();
    }

    static void packageIds() {
        TestUtil.checkEquals("package P12 -> 12", 12, new Package("P12", "A", 1, 1).getNumericId());
        TestUtil.checkEquals("package P01 -> 1", 1, new Package("P01", "A", 1, 1).getNumericId());
    }

    static void otherPrefixes() {
        TestUtil.checkEquals("IdUtil V15 -> 15", 15, IdUtil.numericPart("V15", 'V', "vehicle"));
    }

    static void invalidIds() {
        TestUtil.expectError("null ID throws", () -> IdUtil.numericPart(null, 'V', "vehicle"));
        TestUtil.expectError("empty ID throws", () -> IdUtil.numericPart("", 'V', "vehicle"));
        TestUtil.expectError("prefix only throws", () -> IdUtil.numericPart("V", 'V', "vehicle"));
        TestUtil.expectError("non-numeric throws", () -> IdUtil.numericPart("Vx", 'V', "vehicle"));
        TestUtil.expectError("wrong prefix throws", () -> IdUtil.numericPart("P1", 'V', "vehicle"));
        TestUtil.expectError("no prefix throws", () -> IdUtil.numericPart("15", 'V', "vehicle"));
        TestUtil.expectError("negative number throws", () -> IdUtil.numericPart("V-5", 'V', "vehicle"));
        TestUtil.expectError("plus sign throws", () -> IdUtil.numericPart("V+5", 'V', "vehicle"));
    }

    static void numericOrdering() {
        int v2 = IdUtil.numericPart("V2", 'V', "vehicle");
        int v10 = IdUtil.numericPart("V10", 'V', "vehicle");
        TestUtil.check("V2 sorts before V10 numerically", v2 < v10);
    }
}