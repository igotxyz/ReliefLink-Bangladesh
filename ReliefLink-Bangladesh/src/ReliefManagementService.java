import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Synchronized business-logic and DSA coordinator for ReliefLink Bangladesh.
 *
 * Strictly maintains ONLY the three mandatory persistent data structures:
 * 1. ReliefRequestMaxHeap (pending relief requests)
 * 2. DistributionHistory (completed distribution records)
 * 3. ReliefInventory (fixed-capacity supply array)
 */
public class ReliefManagementService {
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ReliefRequestMaxHeap pendingHeap;
    private final DistributionHistory distributionHistory;
    private final ReliefInventory inventory;
    private final DataStore dataStore;
    private final DataStore.Metadata metadata;

    public static class ProcessOutcome {
        public final boolean success;
        public final String message;
        public final DistributionRecord record;
        public final ReliefRequest request;
        public final int availableQuantity;
        public final int shortageQuantity;

        public ProcessOutcome(
                boolean success,
                String message,
                DistributionRecord record,
                ReliefRequest request,
                int availableQuantity,
                int shortageQuantity) {
            this.success = success;
            this.message = message;
            this.record = record;
            this.request = request;
            this.availableQuantity = availableQuantity;
            this.shortageQuantity = shortageQuantity;
        }
    }

    public static class DashboardStats {
        public int totalUniqueAreas;
        public int totalPendingRequests;
        public int criticalRequests;
        public int highPriorityRequests;
        public int completedDistributions;
        public int totalInventoryItems;
        public int lowStockItems;
        public long totalQuantityDistributed;
        public long totalAffectedPopulation;
    }

    public static class GroupCount {
        public final String label;
        public int count;
        public long secondaryTotal;

        public GroupCount(String label, int count, long secondaryTotal) {
            this.label = label;
            this.count = count;
            this.secondaryTotal = secondaryTotal;
        }
    }

    public ReliefManagementService(String dataDirPath) {
        this.pendingHeap = new ReliefRequestMaxHeap();
        this.distributionHistory = new DistributionHistory();
        this.inventory = new ReliefInventory(ReliefInventory.DEFAULT_CAPACITY);
        this.dataStore = new DataStore(dataDirPath);
        this.metadata = new DataStore.Metadata();
    }

    public synchronized void initialize() throws IOException {
        dataStore.loadAll(pendingHeap, inventory, distributionHistory, metadata);
    }

    public synchronized int getLastCorruptRecordCount() {
        return dataStore.getLastCorruptRecordCount();
    }

    public synchronized ReliefRequestMaxHeap getPendingHeap() {
        return pendingHeap;
    }

    public synchronized DistributionHistory getDistributionHistory() {
        return distributionHistory;
    }

    public synchronized ReliefInventory getInventory() {
        return inventory;
    }

    public synchronized ReliefRequest peekNextRequest() {
        return pendingHeap.peekMax();
    }

    public synchronized ReliefRequest[] getPendingRequestsPriorityOrder() {
        return pendingHeap.getPriorityOrderedRequests();
    }

    public synchronized SupplyItem[] getAllInventoryItems() {
        return inventory.displayInventory();
    }

    public synchronized SupplyItem[] searchInventory(String query) {
        return inventory.searchByQuery(query);
    }

    public synchronized SupplyItem[] getLowStockItems() {
        return inventory.lowStockCheck();
    }

    public synchronized SupplyItem findSupply(String supplyId) {
        return inventory.searchSupply(supplyId);
    }

    public synchronized DistributionRecord[] getDistributionHistoryRecords(String sortOrder) {
        if ("asc".equalsIgnoreCase(sortOrder)) {
            return MergeSort.sortHistoryByPopulation(distributionHistory, true);
        }
        if ("desc".equalsIgnoreCase(sortOrder)) {
            return MergeSort.sortHistoryByPopulation(distributionHistory, false);
        }
        return distributionHistory.displayHistory();
    }

    public synchronized LinearSearch.SearchResult search(String query, String mode) {
        return LinearSearch.executeSearch(query, mode, pendingHeap, distributionHistory);
    }

    public synchronized AffectedArea findAreaById(String areaId) {
        return LinearSearch.findAreaById(areaId, pendingHeap, distributionHistory);
    }

    /**
     * Registers a new affected area together with its initial relief request in
     * the Binary Max-Heap (no separate area registry structure is used).
     */
    public synchronized ReliefRequest registerAreaAndInitialRequest(
            String areaName,
            String division,
            String district,
            String upazila,
            String localGovernmentType,
            String unionName,
            String wardNumber,
            String localityName,
            String localityType,
            String disasterType,
            String disasterEventName,
            int affectedPopulation,
            int affectedHouseholds,
            int damageLevel,
            String roadAccessStatus,
            String drinkingWaterStatus,
            String shelterStatus,
            String coordinationLevel,
            String warningSource,
            String warningReference,
            String warningIssuedAt,
            String bmdSignalReference,
            String warningVerificationDate,
            String warningNotes,
            String supplyId,
            int requestedQuantity,
            int urgencyLevel,
            String urgencyJustification) throws IOException {

        validateAreaFields(areaName, division, district, upazila, localityName,
                disasterType, affectedPopulation, affectedHouseholds, damageLevel);
        validateRequestFields(supplyId, requestedQuantity, urgencyLevel, urgencyJustification);

        SupplyItem supply = inventory.searchSupply(supplyId);
        if (supply == null) {
            throw new IllegalArgumentException("Selected supply item does not exist in inventory: " + supplyId);
        }

        String now = nowTimestamp();
        String areaId = nextUniqueAreaId();
        String requestId = nextUniqueRequestId();
        long arrivalSeq = metadata.arrivalSequenceCounter++;

        AffectedArea area = new AffectedArea(
                areaId,
                areaName.trim(),
                division.trim(),
                district.trim(),
                upazila.trim(),
                safeStr(localGovernmentType, "Union Parishad"),
                safeStr(unionName, ""),
                safeStr(wardNumber, ""),
                localityName.trim(),
                safeStr(localityType, "Village"),
                disasterType.trim(),
                safeStr(disasterEventName, ""),
                affectedPopulation,
                affectedHouseholds,
                damageLevel,
                safeStr(roadAccessStatus, "Passable"),
                safeStr(drinkingWaterStatus, "Disrupted"),
                safeStr(shelterStatus, "Needed"),
                safeStr(coordinationLevel, "Upazila"),
                safeStr(warningSource, ""),
                safeStr(warningReference, ""),
                safeStr(warningIssuedAt, ""),
                safeStr(bmdSignalReference, ""),
                safeStr(warningVerificationDate, ""),
                safeStr(warningNotes, ""),
                now
        );

        ReliefRequest request = new ReliefRequest(
                requestId,
                area,
                supply.getSupplyId(),
                requestedQuantity,
                urgencyLevel,
                urgencyJustification.trim(),
                arrivalSeq,
                now,
                "PENDING"
        );

        pendingHeap.insert(request);
        saveAll();
        return request;
    }

    /**
     * Submits an additional relief request for an already-registered Area ID.
     * Finds the existing AffectedArea using LinearSearch across the heap first
     * and then the distribution history linked list.
     */
    public synchronized ReliefRequest createAdditionalRequest(
            String areaId,
            String supplyId,
            int requestedQuantity,
            int urgencyLevel,
            String urgencyJustification) throws IOException {
        if (areaId == null || areaId.trim().isEmpty()) {
            throw new IllegalArgumentException("Area ID is required.");
        }
        AffectedArea existing = LinearSearch.findAreaById(areaId.trim(), pendingHeap, distributionHistory);
        if (existing == null) {
            throw new IllegalArgumentException("Affected Area ID not found in pending requests or history: " + areaId);
        }

        validateRequestFields(supplyId, requestedQuantity, urgencyLevel, urgencyJustification);
        SupplyItem supply = inventory.searchSupply(supplyId);
        if (supply == null) {
            throw new IllegalArgumentException("Selected supply item does not exist in inventory: " + supplyId);
        }

        String now = nowTimestamp();
        String requestId = nextUniqueRequestId();
        long arrivalSeq = metadata.arrivalSequenceCounter++;

        ReliefRequest request = new ReliefRequest(
                requestId,
                existing.copy(),
                supply.getSupplyId(),
                requestedQuantity,
                urgencyLevel,
                urgencyJustification.trim(),
                arrivalSeq,
                now,
                "PENDING"
        );

        pendingHeap.insert(request);
        saveAll();
        return request;
    }

    /**
     * Adds a new supply item to the fixed-capacity ReliefInventory array.
     */
    public synchronized SupplyItem addSupply(
            String customSupplyId,
            String supplyName,
            String category,
            int initialQuantity,
            String unit,
            int minimumStockLevel) throws IOException {
        if (supplyName == null || supplyName.trim().isEmpty()) {
            throw new IllegalArgumentException("Supply name is required.");
        }
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Supply category is required.");
        }
        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException("Supply unit is required.");
        }
        if (initialQuantity < 0 || minimumStockLevel < 0) {
            throw new IllegalArgumentException("Quantities and minimum stock levels cannot be negative.");
        }

        String supplyId = (customSupplyId == null || customSupplyId.trim().isEmpty())
                ? nextUniqueSupplyId()
                : customSupplyId.trim().toUpperCase();

        SupplyItem item = new SupplyItem(
                supplyId,
                supplyName.trim(),
                category.trim(),
                initialQuantity,
                unit.trim(),
                minimumStockLevel,
                nowTimestamp()
        );
        inventory.addSupply(item);
        saveAll();
        return item;
    }

    /**
     * Updates available quantity and minimum stock level for an inventory item.
     */
    public synchronized void updateSupplyStock(
            String supplyId,
            int newQuantity,
            int newMinimumStockLevel) throws IOException {
        inventory.updateStock(supplyId, newQuantity, newMinimumStockLevel, nowTimestamp());
        saveAll();
    }

    /**
     * Adds stock to an existing inventory item (replenishment after shortage).
     */
    public synchronized void replenishSupplyStock(String supplyId, int addQuantity) throws IOException {
        inventory.replenishStock(supplyId, addQuantity, nowTimestamp());
        saveAll();
    }

    /**
     * Atomically processes the highest-priority pending request from the Binary Max-Heap.
     * On insufficient stock: deducts nothing, reinserts the exact request preserving its
     * original arrivalSequence, and appends no DistributionRecord.
     */
    public synchronized ProcessOutcome processNextRequest(
            String distributionPoint,
            String expectedRequestId) throws IOException {
        if (pendingHeap.isEmpty()) {
            return new ProcessOutcome(false, "No pending relief requests in the priority queue.", null, null, 0, 0);
        }

        ReliefRequest top = pendingHeap.peekMax();
        if (expectedRequestId != null && !expectedRequestId.trim().isEmpty()
                && !top.getRequestId().equalsIgnoreCase(expectedRequestId.trim())) {
            return new ProcessOutcome(
                    false,
                    "Queue changed concurrently. Next request is now " + top.getRequestId() + ". Please review and confirm again.",
                    null,
                    top,
                    0,
                    0
            );
        }

        // Remove from heap for processing
        ReliefRequest req = pendingHeap.removeMax();
        SupplyItem item = inventory.searchSupply(req.getSupplyId());
        int available = (item != null) ? item.getAvailableQuantity() : 0;

        if (item == null || !inventory.checkAvailability(req.getSupplyId(), req.getRequestedQuantity())) {
            // Reinsert exact original request preserving urgencyLevel and arrivalSequence
            pendingHeap.insert(req);
            int shortage = Math.max(1, req.getRequestedQuantity() - available);
            String errMsg = (item == null)
                    ? "Requested supply item (" + req.getSupplyId() + ") was not found in inventory. Request "
                            + req.getRequestId() + " remains in queue at original arrival sequence #" + req.getArrivalSequence() + "."
                    : "Insufficient stock for " + item.getSupplyName() + " (" + item.getSupplyId() + "). Available: "
                            + available + " " + item.getUnit() + ", Requested: " + req.getRequestedQuantity()
                            + " " + item.getUnit() + ", Exact shortage: " + shortage + " " + item.getUnit()
                            + ". Request " + req.getRequestId() + " was restored to the heap with original arrival sequence #"
                            + req.getArrivalSequence() + ".";
            return new ProcessOutcome(false, errMsg, null, req, available, shortage);
        }

        // Sufficient stock: deduct once, append to O(1) linked list, persist
        String now = nowTimestamp();
        inventory.deductStock(req.getSupplyId(), req.getRequestedQuantity(), now);

        AffectedArea area = req.getAffectedArea();
        String distId = nextUniqueDistributionId();
        String point = (distributionPoint == null || distributionPoint.trim().isEmpty())
                ? (area.getUpazila() + " Relief Hub (" + area.getCoordinationCommitteeCode() + ")")
                : distributionPoint.trim();

        DistributionRecord record = new DistributionRecord(
                distId,
                req.getRequestId(),
                area.getAreaId(),
                area.getAreaName(),
                area.getDivision(),
                area.getDistrict(),
                area.getUpazila(),
                area.getUnionOrWardDisplay(),
                area.getLocalityName(),
                area.getLocalityType(),
                area.getDisasterType(),
                area.getAffectedPopulation(),
                area.getAffectedHouseholds(),
                area.getDamageLevel(),
                req.getUrgencyLevel(),
                item.getSupplyId(),
                item.getSupplyName(),
                req.getRequestedQuantity(),
                point,
                now,
                "COMPLETED"
        );
        record.setUnit(item.getUnit());
        record.setDisasterEventName(area.getDisasterEventName());
        record.setLocalGovernmentType(area.getLocalGovernmentType());
        record.setCoordinationLevel(area.getCoordinationLevel());
        record.setRoadAccessStatus(area.getRoadAccessStatus());
        record.setDrinkingWaterStatus(area.getDrinkingWaterStatus());
        record.setShelterStatus(area.getShelterStatus());
        record.setWarningSource(area.getWarningSource());
        record.setWarningReference(area.getWarningReference());
        record.setWarningIssuedAt(area.getWarningIssuedAt());
        record.setBmdSignalReference(area.getBmdSignalReference());
        record.setWarningVerificationDate(area.getWarningVerificationDate());
        record.setWarningNotes(area.getWarningNotes());

        distributionHistory.append(record);
        saveAll();

        return new ProcessOutcome(
                true,
                "Distribution " + distId + " completed for " + area.getAreaName() + " (" + req.getRequestId() + ").",
                record,
                req,
                item.getAvailableQuantity(),
                0
        );
    }

    /**
     * Loads fictional Bangladesh educational demonstration data across all four
     * required disaster scenarios without duplicating existing items or areas.
     */
    public synchronized int loadBangladeshDemoData() throws IOException {
        int addedCount = 0;
        String now = nowTimestamp();

        // 1. Add Bangladesh relief inventory items idempotently
        addedCount += addSupplyIfAbsent("SUP-001", "Drinking Water", "Water", 2500, "litres", 600, now);
        addedCount += addSupplyIfAbsent("SUP-002", "Rice", "Food", 1800, "kg", 500, now);
        addedCount += addSupplyIfAbsent("SUP-003", "Dry Food Packages", "Food", 650, "packets", 200, now);
        addedCount += addSupplyIfAbsent("SUP-004", "Water Containers", "Water", 420, "pieces", 120, now);
        addedCount += addSupplyIfAbsent("SUP-005", "Water Purification Tablets", "Water", 85, "packets", 150, now); // Low stock
        addedCount += addSupplyIfAbsent("SUP-006", "ORS Sachets", "Health and Hygiene", 1200, "sachets", 300, now);
        addedCount += addSupplyIfAbsent("SUP-007", "Hygiene Kits", "Health and Hygiene", 340, "kits", 100, now);
        addedCount += addSupplyIfAbsent("SUP-008", "Tarpaulins", "Shelter", 35, "rolls", 80, now); // Low + insufficient for demo shortage
        addedCount += addSupplyIfAbsent("SUP-009", "Blankets", "Shelter", 300, "pieces", 90, now);
        addedCount += addSupplyIfAbsent("SUP-010", "Shelter Kits", "Shelter", 18, "kits", 50, now); // Low stock
        addedCount += addSupplyIfAbsent("SUP-011", "First Aid Kits", "Health and Hygiene", 160, "kits", 40, now);
        addedCount += addSupplyIfAbsent("SUP-012", "Solar Lamps", "Emergency Equipment", 95, "pieces", 30, now);

        // 2. Define 4 fictional Bangladesh disaster areas (only added if not already present)
        AffectedArea shyamnagar = new AffectedArea(
                "AREA-001",
                "Gabura Coastal Belt (Demo)",
                "Khulna",
                "Satkhira",
                "Shyamnagar",
                "Union Parishad",
                "Gabura Union",
                "Ward 4",
                "Gabura Char",
                "Coastal locality",
                "Cyclone",
                "[DEMO] Simulated Coastal Cyclone Preparedness Exercise",
                14800,
                3250,
                5,
                "Blocked",
                "Saline Intrusion / Disrupted",
                "Cyclone Shelters Occupied",
                "Union",
                "BMD / CPP (Manual Simulation Entry)",
                "SIM-BMD-CYC-01 (Fictional Demo Ref)",
                "2026-05-18 09:30",
                "Simulated Reference Only (Not Live Signal)",
                "2026-05-18",
                "Fictional educational demonstration scenario for coastal storm surge response.",
                now
        );

        AffectedArea tahirpur = new AffectedArea(
                "AREA-002",
                "Tanguar Haor Basin (Demo)",
                "Sylhet",
                "Sunamganj",
                "Tahirpur",
                "Union Parishad",
                "Uttar Sreepur Union",
                "Ward 2",
                "Sreepur Haor Para",
                "Haor",
                "Flash Flood",
                "[DEMO] Simulated Pre-Monsoon Haor Flash Flood",
                9400,
                2100,
                4,
                "Boat Only",
                "Contaminated",
                "School Shelters Active",
                "Upazila",
                "BWDB FFWC (Manual Simulation Entry)",
                "SIM-FFWC-HAOR-02 (Fictional Demo Ref)",
                "2026-04-14 07:15",
                "N/A",
                "2026-04-14",
                "Fictional educational demonstration scenario for northeastern Haor flash flooding.",
                now
        );

        AffectedArea chauhali = new AffectedArea(
                "AREA-003",
                "Jamuna Riverbank Cluster (Demo)",
                "Rajshahi",
                "Sirajganj",
                "Chauhali",
                "Union Parishad",
                "Sthal Union",
                "Ward 6",
                "Sthal Char",
                "Char",
                "Riverbank Erosion",
                "[DEMO] Simulated Jamuna Riverbank Erosion Displacement",
                6200,
                1420,
                4,
                "Damaged Embankment",
                "Tube-wells Damaged",
                "Temporary Embankment Shelters",
                "District",
                "DDM / DDMC (Manual Simulation Entry)",
                "SIM-DDMC-ERO-03 (Fictional Demo Ref)",
                "2026-07-22 14:00",
                "N/A",
                "2026-07-22",
                "Fictional educational demonstration scenario for Jamuna char riverbank erosion.",
                now
        );

        AffectedArea godagari = new AffectedArea(
                "AREA-004",
                "Barind Dryland Cluster (Demo)",
                "Rajshahi",
                "Rajshahi",
                "Godagari",
                "Pourashava",
                "Godagari Pourashava",
                "Ward 7",
                "Mohanpur Para",
                "Village",
                "Drought",
                "[DEMO] Simulated Barind Extreme Heat & Water Scarcity",
                11500,
                2650,
                3,
                "Passable",
                "Severe Depletion",
                "Cooling & Hydration Points",
                "Pourashava",
                "DDM / PDMC (Manual Simulation Entry)",
                "SIM-PDMC-DRT-04 (Fictional Demo Ref)",
                "2026-04-28 11:45",
                "N/A",
                "2026-04-28",
                "Fictional educational demonstration scenario for Barind drought and heat stress.",
                now
        );

        // 3. Add initial completed distributions idempotently (so history & Merge Sort are populated immediately)
        addedCount += addDemoHistoryIfAbsent(
                "DIST-0001", "REQ-0001", chauhali, "SUP-003", "Dry Food Packages", "packets",
                120, 4, "Chauhali Upazila Relief Point (UZDMC)", "2026-07-22 16:10:00");
        addedCount += addDemoHistoryIfAbsent(
                "DIST-0002", "REQ-0002", tahirpur, "SUP-002", "Rice", "kg",
                450, 4, "Tahirpur Boat Ghat Hub (UZDMC)", "2026-04-14 11:20:00");
        addedCount += addDemoHistoryIfAbsent(
                "DIST-0003", "REQ-0003", shyamnagar, "SUP-007", "Hygiene Kits", "kits",
                80, 5, "Shyamnagar Cyclone Center (UDMC)", "2026-05-18 13:05:00");

        // 4. Add pending requests across urgency 5..1 with equal-priority FIFO tie-breaking and an intentional shortage item
        // Two Critical (5) requests: REQ-0004 (earlier) then REQ-0005 (later)
        addedCount += addDemoRequestIfAbsent(
                "REQ-0004", shyamnagar, "SUP-001", 400, 5,
                "Immediate saline-free drinking water needed for coastal shelters.",
                "2026-05-18 10:05:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0005", tahirpur, "SUP-001", 300, 5,
                "Safe drinking water urgently required for flooded Haor families.",
                "2026-05-18 10:12:00");

        // Three High (4) requests: REQ-0006 (earlier, also demonstrates insufficient stock: 120 requested vs 35 available Tarpaulins)
        addedCount += addDemoRequestIfAbsent(
                "REQ-0006", shyamnagar, "SUP-008", 120, 4,
                "Emergency tarpaulins needed for storm-damaged roofs (demonstrates stock shortage handling).",
                "2026-05-18 10:20:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0007", chauhali, "SUP-010", 60, 4,
                "Shelter kits for families displaced by riverbank erosion.",
                "2026-05-18 10:25:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0008", tahirpur, "SUP-003", 150, 4,
                "Dry food packages for isolated Haor households.",
                "2026-05-18 10:30:00");

        // Moderate (3) requests
        addedCount += addDemoRequestIfAbsent(
                "REQ-0009", godagari, "SUP-006", 350, 3,
                "ORS sachets for heat-stress hydration camps in Barind.",
                "2026-05-18 10:40:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0010", tahirpur, "SUP-005", 120, 3,
                "Water purification tablets for flood-affected tube-wells.",
                "2026-05-18 10:45:00");

        // Low (2) and Minimal (1) requests + remaining scenario sample supplies
        addedCount += addDemoRequestIfAbsent(
                "REQ-0011", godagari, "SUP-004", 100, 2,
                "Additional water containers for household storage.",
                "2026-05-18 10:50:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0012", chauhali, "SUP-009", 75, 1,
                "Routine follow-up blanket allocation for embankment camp.",
                "2026-05-18 11:00:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0013", shyamnagar, "SUP-003", 180, 3,
                "Dry food packages for coastal cyclone shelter families.",
                "2026-05-18 11:05:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0014", chauhali, "SUP-007", 90, 3,
                "Hygiene kits for char riverbank-erosion camp.",
                "2026-05-18 11:10:00");
        addedCount += addDemoRequestIfAbsent(
                "REQ-0015", godagari, "SUP-001", 320, 3,
                "Drinking water tanker supply for Barind drought wards.",
                "2026-05-18 11:15:00");

        // Advance sequence counters beyond demo IDs so subsequent user registrations never collide
        if (metadata.areaCounter <= 4) metadata.areaCounter = 5;
        if (metadata.requestCounter <= 15) metadata.requestCounter = 16;
        if (metadata.distributionCounter <= 3) metadata.distributionCounter = 4;
        if (metadata.supplyCounter <= 12) metadata.supplyCounter = 13;

        saveAll();
        return addedCount;
    }

    public synchronized void resetAllData() throws IOException {
        pendingHeap.clear();
        distributionHistory.clear();
        inventory.clear();
        metadata.arrivalSequenceCounter = 1;
        metadata.areaCounter = 1;
        metadata.requestCounter = 1;
        metadata.distributionCounter = 1;
        metadata.supplyCounter = 1;
        saveAll();
    }

    /**
     * Computes live dashboard statistics purely from the three mandatory structures.
     */
    public synchronized DashboardStats computeDashboardStats() {
        DashboardStats stats = new DashboardStats();
        ReliefRequest[] pending = pendingHeap.toArray();
        DistributionRecord[] completed = distributionHistory.displayHistory();
        SupplyItem[] items = inventory.displayInventory();

        stats.totalPendingRequests = pending.length;
        stats.completedDistributions = completed.length;
        stats.totalInventoryItems = items.length;
        stats.lowStockItems = inventory.lowStockCheck().length;

        for (int i = 0; i < pending.length; i++) {
            int urg = pending[i].getUrgencyLevel();
            if (urg == 5) stats.criticalRequests++;
            if (urg == 4) stats.highPriorityRequests++;
        }

        for (int i = 0; i < completed.length; i++) {
            stats.totalQuantityDistributed += completed[i].getDistributedQuantity();
        }

        AffectedArea[] uniqueAreas = collectUniqueAreas(pending, completed);
        stats.totalUniqueAreas = uniqueAreas.length;
        for (int i = 0; i < uniqueAreas.length; i++) {
            stats.totalAffectedPopulation += uniqueAreas[i].getAffectedPopulation();
        }
        return stats;
    }

    /**
     * Collects unique AffectedArea profiles dynamically from pending requests and
     * completed history using working arrays (no 4th persistent data structure).
     */
    public synchronized AffectedArea[] getUniqueAffectedAreas() {
        return collectUniqueAreas(pendingHeap.toArray(), distributionHistory.displayHistory());
    }

    private AffectedArea[] collectUniqueAreas(ReliefRequest[] pending, DistributionRecord[] completed) {
        int maxPossible = pending.length + completed.length;
        AffectedArea[] temp = new AffectedArea[maxPossible];
        int uniqueCount = 0;

        for (int i = 0; i < pending.length; i++) {
            AffectedArea a = pending[i].getAffectedArea();
            if (a != null && !containsAreaId(temp, uniqueCount, a.getAreaId())) {
                temp[uniqueCount++] = a;
            }
        }
        for (int i = 0; i < completed.length; i++) {
            String areaId = completed[i].getAreaId();
            if (areaId != null && !containsAreaId(temp, uniqueCount, areaId)) {
                temp[uniqueCount++] = completed[i].toAffectedAreaSnapshot();
            }
        }

        AffectedArea[] result = new AffectedArea[uniqueCount];
        for (int i = 0; i < uniqueCount; i++) {
            result[i] = temp[i];
        }
        return result;
    }

    public synchronized GroupCount[] getRequestsByUrgency() {
        GroupCount[] groups = new GroupCount[] {
                new GroupCount("Critical (5)", 0, 0),
                new GroupCount("High (4)", 0, 0),
                new GroupCount("Moderate (3)", 0, 0),
                new GroupCount("Low (2)", 0, 0),
                new GroupCount("Minimal (1)", 0, 0)
        };
        ReliefRequest[] pending = pendingHeap.toArray();
        for (int i = 0; i < pending.length; i++) {
            int urg = pending[i].getUrgencyLevel();
            if (urg >= 1 && urg <= 5) {
                int idx = 5 - urg;
                groups[idx].count++;
                groups[idx].secondaryTotal += pending[i].getRequestedQuantity();
            }
        }
        return groups;
    }

    public synchronized GroupCount[] getRequestsByDisasterCategory() {
        ReliefRequest[] pending = pendingHeap.toArray();
        GroupCount[] temp = new GroupCount[pending.length];
        int size = 0;
        for (int i = 0; i < pending.length; i++) {
            String cat = pending[i].getAffectedArea().getDisasterType();
            int pop = pending[i].getAffectedArea().getAffectedPopulation();
            int found = findGroupIndex(temp, size, cat);
            if (found >= 0) {
                temp[found].count++;
            } else {
                temp[size++] = new GroupCount(cat, 1, pop);
            }
        }
        return trimGroupCounts(temp, size);
    }

    public synchronized GroupCount[] getGeographicSummary() {
        AffectedArea[] areas = getUniqueAffectedAreas();
        GroupCount[] temp = new GroupCount[areas.length];
        int size = 0;
        for (int i = 0; i < areas.length; i++) {
            String label = areas[i].getDivision() + " — " + areas[i].getDistrict();
            int found = findGroupIndex(temp, size, label);
            if (found >= 0) {
                temp[found].count++;
                temp[found].secondaryTotal += areas[i].getAffectedPopulation();
            } else {
                temp[size++] = new GroupCount(label, 1, areas[i].getAffectedPopulation());
            }
        }
        return trimGroupCounts(temp, size);
    }

    public synchronized GroupCount[] getDistributionByRegion() {
        DistributionRecord[] records = distributionHistory.displayHistory();
        GroupCount[] temp = new GroupCount[records.length];
        int size = 0;
        for (int i = 0; i < records.length; i++) {
            String label = records[i].getDivision() + " / " + records[i].getDistrict();
            int found = findGroupIndex(temp, size, label);
            if (found >= 0) {
                temp[found].count++;
                temp[found].secondaryTotal += records[i].getDistributedQuantity();
            } else {
                temp[size++] = new GroupCount(label, 1, records[i].getDistributedQuantity());
            }
        }
        return trimGroupCounts(temp, size);
    }

    public synchronized GroupCount[] getAreasByDivision() {
        AffectedArea[] areas = getUniqueAffectedAreas();
        GroupCount[] temp = new GroupCount[areas.length];
        int size = 0;
        for (int i = 0; i < areas.length; i++) {
            String div = areas[i].getDivision();
            int found = findGroupIndex(temp, size, div);
            if (found >= 0) {
                temp[found].count++;
                temp[found].secondaryTotal += areas[i].getAffectedPopulation();
            } else {
                temp[size++] = new GroupCount(div, 1, areas[i].getAffectedPopulation());
            }
        }
        return trimGroupCounts(temp, size);
    }

    public synchronized GroupCount[] getDistributionsByDivision() {
        DistributionRecord[] records = distributionHistory.displayHistory();
        GroupCount[] temp = new GroupCount[records.length];
        int size = 0;
        for (int i = 0; i < records.length; i++) {
            String div = records[i].getDivision();
            int found = findGroupIndex(temp, size, div);
            if (found >= 0) {
                temp[found].count++;
                temp[found].secondaryTotal += records[i].getDistributedQuantity();
            } else {
                temp[size++] = new GroupCount(div, 1, records[i].getDistributedQuantity());
            }
        }
        return trimGroupCounts(temp, size);
    }

    public synchronized int countPendingRequestsForArea(String areaId) {
        if (areaId == null || areaId.trim().isEmpty()) {
            return 0;
        }
        ReliefRequest[] pending = pendingHeap.toArray();
        int count = 0;
        for (int i = 0; i < pending.length; i++) {
            AffectedArea a = pending[i].getAffectedArea();
            if (a != null && areaId.equalsIgnoreCase(a.getAreaId())) {
                count++;
            }
        }
        return count;
    }

    private int addSupplyIfAbsent(
            String id, String name, String category, int qty, String unit, int minStock, String ts) {
        if (inventory.searchSupply(id) != null || inventory.isFull()) {
            return 0;
        }
        inventory.addSupply(new SupplyItem(id, name, category, qty, unit, minStock, ts));
        return 1;
    }

    private int addDemoRequestIfAbsent(
            String reqId, AffectedArea area, String supplyId, int qty, int urgency, String just, String ts) {
        LinearSearch.SearchResult existing = LinearSearch.searchByRequestId(reqId, pendingHeap, distributionHistory);
        if (existing.getTotalMatches() > 0) {
            return 0;
        }
        long seq = metadata.arrivalSequenceCounter++;
        pendingHeap.insert(new ReliefRequest(reqId, area.copy(), supplyId, qty, urgency, just, seq, ts, "PENDING"));
        return 1;
    }

    private int addDemoHistoryIfAbsent(
            String distId, String reqId, AffectedArea area, String supplyId, String supplyName,
            String unit, int qty, int urgency, String point, String ts) {
        DistributionRecord[] existing = distributionHistory.displayHistory();
        for (int i = 0; i < existing.length; i++) {
            if (existing[i].getDistributionId().equalsIgnoreCase(distId)) {
                return 0;
            }
        }
        DistributionRecord rec = new DistributionRecord(
                distId, reqId, area.getAreaId(), area.getAreaName(), area.getDivision(),
                area.getDistrict(), area.getUpazila(), area.getUnionOrWardDisplay(),
                area.getLocalityName(), area.getLocalityType(), area.getDisasterType(),
                area.getAffectedPopulation(), area.getAffectedHouseholds(), area.getDamageLevel(),
                urgency, supplyId, supplyName, qty, point, ts, "COMPLETED"
        );
        rec.setUnit(unit);
        rec.setDisasterEventName(area.getDisasterEventName());
        rec.setLocalGovernmentType(area.getLocalGovernmentType());
        rec.setCoordinationLevel(area.getCoordinationLevel());
        rec.setRoadAccessStatus(area.getRoadAccessStatus());
        rec.setDrinkingWaterStatus(area.getDrinkingWaterStatus());
        rec.setShelterStatus(area.getShelterStatus());
        rec.setWarningSource(area.getWarningSource());
        rec.setWarningReference(area.getWarningReference());
        rec.setWarningIssuedAt(area.getWarningIssuedAt());
        rec.setBmdSignalReference(area.getBmdSignalReference());
        rec.setWarningVerificationDate(area.getWarningVerificationDate());
        rec.setWarningNotes(area.getWarningNotes());
        distributionHistory.append(rec);
        return 1;
    }

    private boolean containsAreaId(AffectedArea[] arr, int count, String areaId) {
        for (int i = 0; i < count; i++) {
            if (arr[i].getAreaId() != null && arr[i].getAreaId().equalsIgnoreCase(areaId)) {
                return true;
            }
        }
        return false;
    }

    private int findGroupIndex(GroupCount[] arr, int size, String label) {
        for (int i = 0; i < size; i++) {
            if (arr[i].label.equalsIgnoreCase(label)) {
                return i;
            }
        }
        return -1;
    }

    private GroupCount[] trimGroupCounts(GroupCount[] arr, int size) {
        GroupCount[] trimmed = new GroupCount[size];
        for (int i = 0; i < size; i++) {
            trimmed[i] = arr[i];
        }
        return trimmed;
    }

    private void saveAll() throws IOException {
        dataStore.saveAll(pendingHeap, inventory, distributionHistory, metadata);
    }

    private String nextUniqueAreaId() {
        while (true) {
            String candidate = String.format("AREA-%03d", metadata.areaCounter++);
            if (LinearSearch.findAreaById(candidate, pendingHeap, distributionHistory) == null) {
                return candidate;
            }
        }
    }

    private String nextUniqueRequestId() {
        while (true) {
            String candidate = String.format("REQ-%04d", metadata.requestCounter++);
            if (LinearSearch.searchByRequestId(candidate, pendingHeap, distributionHistory).getTotalMatches() == 0) {
                return candidate;
            }
        }
    }

    private String nextUniqueDistributionId() {
        while (true) {
            String candidate = String.format("DIST-%04d", metadata.distributionCounter++);
            DistributionRecord[] all = distributionHistory.displayHistory();
            boolean exists = false;
            for (int i = 0; i < all.length; i++) {
                if (all[i].getDistributionId().equalsIgnoreCase(candidate)) {
                    exists = true;
                    break;
                }
            }
            if (!exists) {
                return candidate;
            }
        }
    }

    private String nextUniqueSupplyId() {
        while (true) {
            String candidate = String.format("SUP-%03d", metadata.supplyCounter++);
            if (inventory.searchSupply(candidate) == null) {
                return candidate;
            }
        }
    }

    private void validateAreaFields(
            String areaName, String division, String district, String upazila,
            String localityName, String disasterType, int affectedPopulation,
            int affectedHouseholds, int damageLevel) {
        if (isBlank(areaName)) throw new IllegalArgumentException("Area name is required.");
        if (isBlank(division)) throw new IllegalArgumentException("Division is required.");
        if (isBlank(district)) throw new IllegalArgumentException("District (Zila) is required.");
        if (isBlank(upazila)) throw new IllegalArgumentException("Upazila is required.");
        if (isBlank(localityName)) throw new IllegalArgumentException("Locality name (Village/Mahalla/Char/Haor) is required.");
        if (isBlank(disasterType)) throw new IllegalArgumentException("Disaster type is required.");
        if (affectedPopulation <= 0) throw new IllegalArgumentException("Affected population must be greater than zero.");
        if (affectedHouseholds < 0) throw new IllegalArgumentException("Affected households cannot be negative.");
        if (damageLevel < 1 || damageLevel > 5) throw new IllegalArgumentException("Damage level must be between 1 and 5.");
    }

    private void validateRequestFields(
            String supplyId, int requestedQuantity, int urgencyLevel, String justification) {
        if (isBlank(supplyId)) throw new IllegalArgumentException("Supply selection is required.");
        if (requestedQuantity <= 0) throw new IllegalArgumentException("Requested quantity must be greater than zero.");
        if (urgencyLevel < 1 || urgencyLevel > 5) throw new IllegalArgumentException("Urgency level must be between 1 and 5.");
        if (isBlank(justification)) throw new IllegalArgumentException("Short urgency justification is required.");
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String safeStr(String s, String fallback) {
        return isBlank(s) ? fallback : s.trim();
    }

    public static String nowTimestamp() {
        return LocalDateTime.now().format(TS_FORMAT);
    }
}
