/**
 * Manual Linear Search algorithm implementation (O(n)) across both the
 * ReliefRequestMaxHeap (pending requests) and DistributionHistory (completed records).
 *
 * Supports searching by:
 * - Area ID (exact match, case-insensitive)
 * - Area Name (case-insensitive substring match)
 * - Request ID (exact match, case-insensitive)
 *
 * Does NOT use HashMap, HashSet, streams, or built-in collection searching.
 */
public class LinearSearch {

    public static class SearchResult {
        private final AffectedArea matchedArea;
        private final ReliefRequest[] pendingMatches;
        private final DistributionRecord[] completedMatches;

        public SearchResult(
                AffectedArea matchedArea,
                ReliefRequest[] pendingMatches,
                DistributionRecord[] completedMatches) {
            this.matchedArea = matchedArea;
            this.pendingMatches = pendingMatches;
            this.completedMatches = completedMatches;
        }

        public AffectedArea getMatchedArea() { return matchedArea; }
        public ReliefRequest[] getPendingMatches() { return pendingMatches; }
        public DistributionRecord[] getCompletedMatches() { return completedMatches; }

        public int getTotalMatches() {
            return pendingMatches.length + completedMatches.length;
        }
    }

    /**
     * Finds an existing AffectedArea by Area ID using sequential traversal:
     * searches pending heap first, then completed distribution history linked list.
     * Time Complexity: O(n).
     */
    public static AffectedArea findAreaById(
            String areaId,
            ReliefRequestMaxHeap heap,
            DistributionHistory history) {
        if (areaId == null || areaId.trim().isEmpty()) {
            return null;
        }
        String target = areaId.trim();

        // 1. Sequential scan of pending requests in the heap
        if (heap != null) {
            ReliefRequest[] pending = heap.toArray();
            for (int i = 0; i < pending.length; i++) {
                AffectedArea area = pending[i].getAffectedArea();
                if (area != null && area.getAreaId() != null && area.getAreaId().equalsIgnoreCase(target)) {
                    return area;
                }
            }
        }

        // 2. Sequential traversal of completed distributions in the linked list
        if (history != null) {
            DistributionHistory.Node current = history.getHead();
            while (current != null) {
                DistributionRecord rec = current.data;
                if (rec.getAreaId() != null && rec.getAreaId().equalsIgnoreCase(target)) {
                    return rec.toAffectedAreaSnapshot();
                }
                current = current.next;
            }
        }

        return null;
    }

    /**
     * Linear Search by Area ID across pending requests and completed distributions.
     * Time Complexity: O(n).
     */
    public static SearchResult searchByAreaId(
            String areaId,
            ReliefRequestMaxHeap heap,
            DistributionHistory history) {
        return executeSearch(areaId, "AREA_ID", heap, history);
    }

    /**
     * Linear Search by Area Name (case-insensitive) across pending requests and completed distributions.
     * Time Complexity: O(n).
     */
    public static SearchResult searchByAreaName(
            String areaName,
            ReliefRequestMaxHeap heap,
            DistributionHistory history) {
        return executeSearch(areaName, "AREA_NAME", heap, history);
    }

    /**
     * Linear Search by Request ID across pending requests and completed distributions.
     * Time Complexity: O(n).
     */
    public static SearchResult searchByRequestId(
            String requestId,
            ReliefRequestMaxHeap heap,
            DistributionHistory history) {
        return executeSearch(requestId, "REQUEST_ID", heap, history);
    }

    /**
     * Unified Linear Search supporting "AREA_ID", "AREA_NAME", "REQUEST_ID", or "ALL".
     * Time Complexity: O(n), where n = total pending requests + completed distributions.
     */
    public static SearchResult executeSearch(
            String query,
            String mode,
            ReliefRequestMaxHeap heap,
            DistributionHistory history) {
        if (query == null || query.trim().isEmpty()) {
            return new SearchResult(null, new ReliefRequest[0], new DistributionRecord[0]);
        }

        String trimmed = query.trim();
        String normalizedMode = (mode == null || mode.trim().isEmpty()) ? "ALL" : mode.trim().toUpperCase();

        ReliefRequest[] allPending = heap != null ? heap.toArray() : new ReliefRequest[0];
        DistributionRecord[] allCompleted = history != null ? history.toArray() : new DistributionRecord[0];

        // Pass 1: count pending matches
        int pendingCount = 0;
        AffectedArea matchedArea = null;
        for (int i = 0; i < allPending.length; i++) {
            if (matchesPending(allPending[i], trimmed, normalizedMode)) {
                pendingCount++;
                if (matchedArea == null && allPending[i].getAffectedArea() != null) {
                    matchedArea = allPending[i].getAffectedArea();
                }
            }
        }

        // Pass 2: collect pending matches into exact-sized array
        ReliefRequest[] pendingMatches = new ReliefRequest[pendingCount];
        int pIdx = 0;
        for (int i = 0; i < allPending.length; i++) {
            if (matchesPending(allPending[i], trimmed, normalizedMode)) {
                pendingMatches[pIdx++] = allPending[i];
            }
        }

        // Pass 1: count completed matches
        int completedCount = 0;
        for (int i = 0; i < allCompleted.length; i++) {
            if (matchesCompleted(allCompleted[i], trimmed, normalizedMode)) {
                completedCount++;
                if (matchedArea == null) {
                    matchedArea = allCompleted[i].toAffectedAreaSnapshot();
                }
            }
        }

        // Pass 2: collect completed matches into exact-sized array
        DistributionRecord[] completedMatches = new DistributionRecord[completedCount];
        int cIdx = 0;
        for (int i = 0; i < allCompleted.length; i++) {
            if (matchesCompleted(allCompleted[i], trimmed, normalizedMode)) {
                completedMatches[cIdx++] = allCompleted[i];
            }
        }

        return new SearchResult(matchedArea, pendingMatches, completedMatches);
    }

    private static boolean matchesPending(ReliefRequest req, String query, String mode) {
        if (req == null) {
            return false;
        }
        AffectedArea area = req.getAffectedArea();
        String areaId = area != null ? area.getAreaId() : null;
        String areaName = area != null ? area.getAreaName() : null;
        String reqId = req.getRequestId();

        switch (mode) {
            case "AREA_ID":
                return areaId != null && areaId.equalsIgnoreCase(query);
            case "AREA_NAME":
                return areaName != null && areaName.toLowerCase().contains(query.toLowerCase());
            case "REQUEST_ID":
                return reqId != null && reqId.equalsIgnoreCase(query);
            default:
                return (areaId != null && areaId.equalsIgnoreCase(query))
                        || (reqId != null && reqId.equalsIgnoreCase(query))
                        || (areaName != null && areaName.toLowerCase().contains(query.toLowerCase()));
        }
    }

    private static boolean matchesCompleted(DistributionRecord rec, String query, String mode) {
        if (rec == null) {
            return false;
        }
        String areaId = rec.getAreaId();
        String areaName = rec.getAreaName();
        String reqId = rec.getRequestId();

        switch (mode) {
            case "AREA_ID":
                return areaId != null && areaId.equalsIgnoreCase(query);
            case "AREA_NAME":
                return areaName != null && areaName.toLowerCase().contains(query.toLowerCase());
            case "REQUEST_ID":
                return reqId != null && reqId.equalsIgnoreCase(query);
            default:
                return (areaId != null && areaId.equalsIgnoreCase(query))
                        || (reqId != null && reqId.equalsIgnoreCase(query))
                        || (areaName != null && areaName.toLowerCase().contains(query.toLowerCase()));
        }
    }
}
