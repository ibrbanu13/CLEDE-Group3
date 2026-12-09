package src.structures;

public class AuditLog {
    private static class Entry {
        final int eventNo;
        final String text;
        Entry next, prev;

        Entry(int eventNo, String text) {
            this.eventNo = eventNo;
            this.text = text;
            this.next = null;
            this.prev = null;
        }
    }

    private Entry head, tail;
    private int size, nextEvent = 1;

    public int append(String text) {
        Entry newEntry = new Entry(nextEvent++, text);
        if (head == null) {
            head = newEntry;
            tail = newEntry;
        } else {
            tail.next = newEntry;
            newEntry.prev = tail;
            tail = newEntry;
        }
        size++;
        return newEntry.eventNo;
    }

    public int size() {
        return size;
    }
}