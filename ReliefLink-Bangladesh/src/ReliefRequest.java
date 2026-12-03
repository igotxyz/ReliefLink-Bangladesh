/**
 * Represents a pending disaster relief request for a single supply item
 * submitted for an AffectedArea. Stored inside ReliefRequestMaxHeap.
 */
public class ReliefRequest {
    private String requestId;
    private AffectedArea affectedArea;
    private String supplyId;
    private int requestedQuantity;
    private int urgencyLevel;          // 5 = Critical, 4 = High, 3 = Moderate, 2 = Low, 1 = Minimal
    private String urgencyJustification;
    private long arrivalSequence;      // Monotonically increasing sequence for FIFO tie-breaking
    private String creationTimestamp;
    private String requestStatus;      // PENDING, COMPLETED

    public ReliefRequest() {
    }

    public ReliefRequest(
            String requestId,
            AffectedArea affectedArea,
            String supplyId,
            int requestedQuantity,
            int urgencyLevel,
            String urgencyJustification,
            long arrivalSequence,
            String creationTimestamp,
            String requestStatus) {
        this.requestId = requestId;
        this.affectedArea = affectedArea;
        this.supplyId = supplyId;
        this.requestedQuantity = requestedQuantity;
        this.urgencyLevel = urgencyLevel;
        this.urgencyJustification = urgencyJustification;
        this.arrivalSequence = arrivalSequence;
        this.creationTimestamp = creationTimestamp;
        this.requestStatus = requestStatus;
    }

    public static String getUrgencyLabel(int level) {
        switch (level) {
            case 5:
                return "Critical";
            case 4:
                return "High";
            case 3:
                return "Moderate";
            case 2:
                return "Low";
            case 1:
                return "Minimal";
            default:
                return "Unknown";
        }
    }

    public String getRequestId() { return requestId; }
    public void setRequestId(String requestId) { this.requestId = requestId; }

    public AffectedArea getAffectedArea() { return affectedArea; }
    public void setAffectedArea(AffectedArea affectedArea) { this.affectedArea = affectedArea; }

    public String getSupplyId() { return supplyId; }
    public void setSupplyId(String supplyId) { this.supplyId = supplyId; }

    public int getRequestedQuantity() { return requestedQuantity; }
    public void setRequestedQuantity(int requestedQuantity) { this.requestedQuantity = requestedQuantity; }

    public int getUrgencyLevel() { return urgencyLevel; }
    public void setUrgencyLevel(int urgencyLevel) { this.urgencyLevel = urgencyLevel; }

    public String getUrgencyJustification() { return urgencyJustification; }
    public void setUrgencyJustification(String urgencyJustification) { this.urgencyJustification = urgencyJustification; }

    public long getArrivalSequence() { return arrivalSequence; }
    public void setArrivalSequence(long arrivalSequence) { this.arrivalSequence = arrivalSequence; }

    public String getCreationTimestamp() { return creationTimestamp; }
    public void setCreationTimestamp(String creationTimestamp) { this.creationTimestamp = creationTimestamp; }

    public String getRequestStatus() { return requestStatus; }
    public void setRequestStatus(String requestStatus) { this.requestStatus = requestStatus; }
}
