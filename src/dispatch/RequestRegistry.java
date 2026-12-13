
package src.dispatch;

import java.util.ArrayList;

import src.CledeException;
import src.model.Request;
import src.model.RequestState;
import src.model.RequestType;

public class RequestRegistry {

    private final ArrayList<Request> requests;
    private int nextArrivalNumber;

    public RequestRegistry() {
        requests = new ArrayList<>();
        nextArrivalNumber = 1;
    }

    public Request submitRoutine(
            String id,
            String packageId,
            String destination) {

        validateNewRequest(id, destination);

        if (packageId == null || packageId.isBlank()) {
            throw new CledeException(
                "Package ID cannot be null or empty."
            );
        }

        Request request = new Request(
            id,
            packageId,
            destination,
            nextArrivalNumber,
            0,
            RequestType.ROUTINE
        );

        requests.add(request);
        nextArrivalNumber++;

        return request;
    }

    public Request submitEmergency(
            String id,
            String destination,
            int urgencyLevel) {

        validateNewRequest(id, destination);

        if (urgencyLevel < 1 || urgencyLevel > 5) {
            throw new CledeException(
                "Emergency urgency must be between 1 and 5."
            );
        }

        Request request = new Request(
            id,
            null,
            destination,
            nextArrivalNumber,
            urgencyLevel,
            RequestType.EMERGENCY
        );

        requests.add(request);
        nextArrivalNumber++;

        return request;
    }

    private void validateNewRequest(String id, String destination) {

        if (id == null || id.isBlank()) {
            throw new CledeException(
                "Request ID cannot be null or empty."
            );
        }

        if (destination == null || destination.isBlank()) {
            throw new CledeException(
                "Request destination cannot be null or empty."
            );
        }

        if (findById(id) != null) {
            throw new CledeException(
                "Request ID " + id + " already exists."
            );
        }
    }

    public Request findById(String id) {

        if (id == null) {
            return null;
        }

        for (Request request : requests) {

            if (request.getId().equals(id)) {
                return request;
            }
        }

        return null;
    }

    public ArrayList<Request> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public boolean isPackageReferenced(String packageId) {

        if (packageId == null) {
            return false;
        }

        for (Request request : requests) {

            boolean activeRequest =
                request.getState() == RequestState.PENDING ||
                request.getState() == RequestState.ASSIGNED;

            if (activeRequest &&
                packageId.equals(request.getPackageId())) {

                return true;
            }
        }

        return false;
    }

    public int size() {
        return requests.size();
    }

    public boolean isEmpty() {
        return requests.isEmpty();
    }

    public int getNextArrivalNumber() {
        return nextArrivalNumber;
    }
}
