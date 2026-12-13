package test;

import src.structures.AuditLog;

public class AuditLogTests {
    public static void run() {
        System.out.println("--- AuditLog ---");
        emptyLog();
        appendOrderAndNumbers();
        newestFirstIsReverse();
        earlierEntriesUnchanged();
    }

    static void emptyLog() {
        AuditLog log = new AuditLog();
        TestUtil.checkEquals("Log empty: size", 0, log.size());
        TestUtil.checkEquals("Log empty: oldest-first length", 0, log.toLinesOldestFirst().length);
        TestUtil.checkEquals("Log empty: newest-first length", 0, log.toLinesNewestFirst().length);
    }

    static void appendOrderAndNumbers() {
        AuditLog log = new AuditLog();
        log.append("ADD V1");
        log.append("SUBMIT R1");
        log.append("DISPATCH");
        TestUtil.checkEquals("Log size 3", 3, log.size());
        String[] lines = log.toLinesOldestFirst();
        TestUtil.checkEquals("Log line 1", "#1 ADD V1", lines[0]);
        TestUtil.checkEquals("Log line 2", "#2 SUBMIT R1", lines[1]);
        TestUtil.checkEquals("Log line 3", "#3 DISPATCH", lines[2]);
    }

    static void newestFirstIsReverse() {
        AuditLog log = new AuditLog();
        for (int i = 1; i <= 5; i++) log.append("event " + i);
        String[] fwd = log.toLinesOldestFirst();
        String[] rev = log.toLinesNewestFirst();
        boolean ok = fwd.length == rev.length;
        for (int i = 0; ok && i < fwd.length; i++) {
            if (!fwd[i].equals(rev[fwd.length - 1 - i])) ok = false;
        }
        TestUtil.check("Log newest-first is exact reverse (prev links correct)", ok);
    }

    static void earlierEntriesUnchanged() {
        AuditLog log = new AuditLog();
        log.append("first");
        log.append("second");
        String[] before = log.toLinesOldestFirst();
        log.append("third");
        String[] after = log.toLinesOldestFirst();
        TestUtil.checkEquals("Log append-only: size grew by 1", before.length + 1, after.length);
        TestUtil.checkEquals("Log append-only: line 1 unchanged", before[0], after[0]);
        TestUtil.checkEquals("Log append-only: line 2 unchanged", before[1], after[1]);
    }
}