
package src.structures;

import src.CledeException;
import src.model.Request;
import src.model.RequestState;
import src.model.RequestType;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class RequestQueue implements Iterable<Request> {

    private static class Node {
        Request data;
        Node next;

        Node(Request data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public RequestQueue() {
        head = null;
        tail = null;
        size = 0;
    }

    public void enqueue(Request request) {

        if (request == null) {
            throw new CledeException("Cannot enqueue a null request.");
        }

        if (request.getType() != RequestType.ROUTINE) {
            throw new CledeException("Only routine requests can be added to the routine queue.");
        }

        if (request.getState() != RequestState.PENDING) {
            throw new CledeException("Only pending requests can be added to the routine queue.");
        }

        Node newNode = new Node(request);

        if (isEmpty()) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }

        size++;
    }

    public Request dequeue() {

        if (isEmpty()) {
            throw new CledeException("Cannot dequeue: the routine queue is empty.");
        }

        Request removedRequest = head.data;

        head = head.next;

        if (head == null) {
            tail = null;
        }

        size--;

        return removedRequest;
    }

    public Request peek() {

        if (isEmpty()) {
            throw new CledeException("Cannot peek: the routine queue is empty.");
        }

        return head.data;
    }

    public boolean isEmpty() {
        return head == null;
    }

    public int size() {
        return size;
    }

    public boolean removeById(String requestId) {

        if (requestId == null || requestId.trim().isEmpty()) {
            throw new CledeException("Request ID cannot be null or empty.");
        }

        Node current = head;
        Node previous = null;

        while (current != null) {

            if (current.data.getId().equals(requestId)) {

                if (previous == null) {
                    head = current.next;
                } else {
                    previous.next = current.next;
                }

                if (current == tail) {
                    tail = previous;
                }

                size--;

                if (head == null) {
                    tail = null;
                }

                return true;
            }

            previous = current;
            current = current.next;
        }

        return false;
    }
    @Override
    public Iterator<Request> iterator() {

        return new Iterator<Request>() {

            private Node current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public Request next() {

                if (!hasNext()) {
                    throw new NoSuchElementException();
                }

                Request request = current.data;
                current = current.next;

                return request;
            }
        };
    }
}
