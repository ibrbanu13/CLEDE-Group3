package src.structures;

import src.CledeException;
import src.model.Request;
import src.model.RequestState;
import src.model.RequestType;

import java.util.ArrayList;

public class EmergencyHeap {

    private ArrayList<Request> heap;

    public EmergencyHeap() {
        heap = new ArrayList<>();
    }

    private boolean higherPriority(Request a, Request b) {

        if (a.getUrgencyLevel() != b.getUrgencyLevel()) {
            return a.getUrgencyLevel() > b.getUrgencyLevel();
        }

        return a.getArrivalNumber() < b.getArrivalNumber();
    }

    public void insert(Request request) {

        if (request == null) {
            throw new CledeException("Cannot insert a null request.");
        }

        if (request.getType() != RequestType.EMERGENCY) {
            throw new CledeException(
                "Only emergency requests can be added to the emergency heap."
            );
        }

        if (request.getState() != RequestState.PENDING) {
            throw new CledeException(
                "Only pending requests can be added to the emergency heap."
            );
        }

        if (containsId(request.getId())) {
            throw new CledeException(
                "Request ID " + request.getId() + " already exists in the heap."
            );
        }

        heap.add(request);

        siftUp(heap.size() - 1);
    }

    private void siftUp(int index) {

        while (index > 0) {

            int parentIndex = (index - 1) / 2;

            if (higherPriority(heap.get(index), heap.get(parentIndex))) {

                swap(index, parentIndex);
                index = parentIndex;

            } else {
                break;
            }
        }
    }

    public Request extractMax() {

        if (isEmpty()) {
            throw new CledeException(
                "Cannot extract: the emergency heap is empty."
            );
        }

        Request highestPriority = heap.get(0);

        Request lastRequest = heap.remove(heap.size() - 1);

        if (!isEmpty()) {
            heap.set(0, lastRequest);
            siftDown(0);
        }

        return highestPriority;
    }

    private void siftDown(int index) {

        int size = heap.size();

        while (true) {

            int leftIndex = 2 * index + 1;
            int rightIndex = 2 * index + 2;

            int highestIndex = index;

            if (leftIndex < size &&
                higherPriority(heap.get(leftIndex), heap.get(highestIndex))) {

                highestIndex = leftIndex;
            }

            if (rightIndex < size &&
                higherPriority(heap.get(rightIndex), heap.get(highestIndex))) {

                highestIndex = rightIndex;
            }

            if (highestIndex == index) {
                break;
            }

            swap(index, highestIndex);
            index = highestIndex;
        }
    }

    public Request peek() {

        if (isEmpty()) {
            throw new CledeException(
                "Cannot peek: the emergency heap is empty."
            );
        }

        return heap.get(0);
    }

    public boolean removeById(String requestId) {

        if (requestId == null || requestId.trim().isEmpty()) {
            throw new CledeException(
                "Request ID cannot be null or empty."
            );
        }

        int index = -1;

        for (int i = 0; i < heap.size(); i++) {

            if (heap.get(i).getId().equals(requestId)) {
                index = i;
                break;
            }
        }

        if (index == -1) {
            return false;
        }

        int lastIndex = heap.size() - 1;
        Request lastRequest = heap.remove(lastIndex);

        if (index == lastIndex) {
            return true;
        }

        heap.set(index, lastRequest);

        if (index > 0 &&
            higherPriority(heap.get(index), heap.get((index - 1) / 2))) {

            siftUp(index);

        } else {
            siftDown(index);
        }

        return true;
    }

    private boolean containsId(String requestId) {

        for (Request request : heap) {

            if (request.getId().equals(requestId)) {
                return true;
            }
        }

        return false;
    }

    public ArrayList<Request> getOrderedRequests() {

        EmergencyHeap copy = new EmergencyHeap();

        copy.heap = new ArrayList<>(this.heap);

        ArrayList<Request> orderedRequests = new ArrayList<>();

        while (!copy.isEmpty()) {
            orderedRequests.add(copy.extractMax());
        }

        return orderedRequests;
    }

    private void swap(int i, int j) {

        Request temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public int size() {
        return heap.size();
    }
}
