import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Comprehensive 30-case test suite for ReliefLink Bangladesh (zero external libraries).
 * Tests Max-Heap, Singly Linked List, Inventory Array, Linear Search, Merge Sort,
 * Persistence, Validation, Demo Data, and Server Restart Persistence.
 */
public class DsaTests {
    private static int passed = 0;
    private static int failed = 0;

    @FunctionalInterface
    interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.out.println("==========================================================");
        System.out.println("  RELIEFLINK BANGLADESH - AUTOMATED DSA & SYSTEM TESTS");
        System.out.println("==========================================================");

        runTest(1, "Max-Heap insertion", DsaTests::test01HeapInsertion);
        runTest(2, "Max-Heap peek", DsaTests::test02HeapPeek);
        runTest(3, "Max-Heap removal", DsaTests::test03HeapRemoval);
        runTest(4, "Critical vs lower-priority ordering", DsaTests::test04CriticalVsLowerOrdering);
        runTest(5, "Equal-priority arrival-order handling (FIFO)", DsaTests::test05EqualPriorityFifo);
        runTest(6, "Empty heap behavior", DsaTests::test06EmptyHeap);
        runTest(7, "Heap restoration after persistence", DsaTests::test07HeapPersistenceRestoration);
        runTest(8, "Linked List append", DsaTests::test08LinkedListAppend);
        runTest(9, "Linked List head and tail correctness", DsaTests::test09HeadAndTailCorrectness);
        runTest(10, "Linked List empty state", DsaTests::test10LinkedListEmpty);
        runTest(11, "Inventory insertion", DsaTests::test11InventoryInsertion);
        runTest(12, "Inventory capacity enforcement", DsaTests::test12InventoryCapacity);
        runTest(13, "Inventory searching", DsaTests::test13InventorySearching);
        runTest(14, "Inventory stock update", DsaTests::test14InventoryUpdate);
        runTest(15, "Negative stock prevention", DsaTests::test15NegativeStockPrevention);
        runTest(16, "Successful distribution", DsaTests::test16SuccessfulDistribution);
        runTest(17, "Insufficient inventory detection", DsaTests::test17InsufficientInventory);
        runTest(18, "No partial inventory deduction on shortage", DsaTests::test18NoPartialDeduction);
        runTest(19, "Request reinserted after shortage with original sequence", DsaTests::test19RequestReinsertedAfterShortage);
        runTest(20, "Linear Search by Area ID", DsaTests::test20LinearSearchAreaId);
        runTest(21, "Linear Search by Area Name (case-insensitive)", DsaTests::test21LinearSearchAreaName);
        runTest(22, "Linear Search by Request ID", DsaTests::test22LinearSearchRequestId);
        runTest(23, "Merge Sort ascending by affectedPopulation", DsaTests::test23MergeSortAscending);
        runTest(24, "Merge Sort descending by affectedPopulation", DsaTests::test24MergeSortDescending);
        runTest(25, "Merge Sort stable ordering for equal populations", DsaTests::test25MergeSortStability);
        runTest(26, "Duplicate Supply ID handling", DsaTests::test26DuplicateIdHandling);
        runTest(27, "Invalid form/service inputs rejection", DsaTests::test27InvalidInputs);
        runTest(28, "Malformed persistence records recovery", DsaTests::test28MalformedPersistenceRecords);
        runTest(29, "Bangladesh demo data loading without duplicates", DsaTests::test29DemoDataLoading);
        runTest(30, "Data persistence after service/server restart", DsaTests::test30PersistenceAfterRestart);

        System.out.println("==========================================================");
        System.out.println("SUMMARY: PASSED = " + passed + " / 30, FAILED = " + failed);
        System.out.println("==========================================================");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void runTest(int num, String name, TestCase tc) {
        try {
            tc.run();
            passed++;
            System.out.printf("[PASS] Test %02d: %s%n", num, name);
        } catch (Throwable ex) {
            failed++;
            System.out.printf("[FAIL] Test %02d: %s -> %s%n", num, name, ex.getMessage());
        }
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    private static void assertEquals(Object expected, Object actual, String msg) {
        if (expected == null && actual == null) return;
        if (expected != null && expected.equals(actual)) return;
        throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
    }

    private static void assertEquals(long expected, long actual, String msg) {
        if (expected != actual) {
            throw new AssertionError(msg + " (expected=" + expected + ", actual=" + actual + ")");
        }
    }

    private static AffectedArea makeArea(String id, String name, String div, String dist, String upazila, int pop) {
        return new AffectedArea(
                id, name, div, dist, upazila, "Union Parishad", "Test Union", "Ward 1",
                name + " Para", "Village", "Cyclone", "Test Event", pop, pop / 4, 4,
                "Passable", "Disrupted", "Needed", "Upazila", "", "", "", "", "", "", "2026-05-01 10:00:00"
        );
    }

    private static ReliefRequest makeReq(String reqId, AffectedArea area, String supId, int qty, int urg, long seq) {
        return new ReliefRequest(reqId, area, supId, qty, urg, "Urgent test need", seq, "2026-05-01 10:00:00", "PENDING");
    }

    private static DistributionRecord makeDist(String distId, String reqId, String areaId, String areaName, int pop) {
        return new DistributionRecord(
                distId, reqId, areaId, areaName, "Khulna", "Satkhira", "Shyamnagar", "Gabura",
                "Gabura Char", "Coastal locality", "Cyclone", pop, pop / 4, 4, 5,
                "SUP-001", "Drinking Water", 100, "Center", "2026-05-01 12:00:00", "COMPLETED"
        );
    }

    private static Path createTempDataDir(String suffix) throws IOException {
        Path p = Paths.get("data_test_" + suffix);
        deleteDir(p);
        Files.createDirectories(p);
        return p;
    }

    private static void deleteDir(Path dir) throws IOException {
        if (!Files.exists(dir)) return;
        Files.walk(dir).sorted((a, b) -> b.compareTo(a)).forEach(path -> {
            try { Files.deleteIfExists(path); } catch (IOException ignored) {}
        });
    }

    // ---- 30 Tests ----

    private static void test01HeapInsertion() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap(2); // also tests capacity growth
        AffectedArea a = makeArea("AREA-1", "Shyamnagar", "Khulna", "Satkhira", "Shyamnagar", 1000);
        heap.insert(makeReq("REQ-1", a, "SUP-001", 50, 2, 1));
        heap.insert(makeReq("REQ-2", a, "SUP-001", 50, 5, 2));
        heap.insert(makeReq("REQ-3", a, "SUP-001", 50, 3, 3));
        assertEquals(3, heap.size(), "Heap size should be 3 after 3 inserts");
        assertTrue(heap.capacity() >= 4, "Heap capacity should expand beyond initial 2");
    }

    private static void test02HeapPeek() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        AffectedArea a = makeArea("AREA-1", "Tahirpur", "Sylhet", "Sunamganj", "Tahirpur", 800);
        heap.insert(makeReq("REQ-1", a, "SUP-001", 20, 3, 1));
        heap.insert(makeReq("REQ-2", a, "SUP-001", 20, 5, 2));
        ReliefRequest top = heap.peekMax();
        assertEquals("REQ-2", top.getRequestId(), "peekMax must return Critical request");
        assertEquals(2, heap.size(), "peekMax must not remove element");
    }

    private static void test03HeapRemoval() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        AffectedArea a = makeArea("AREA-1", "Chauhali", "Rajshahi", "Sirajganj", "Chauhali", 700);
        heap.insert(makeReq("REQ-1", a, "SUP-001", 10, 2, 1));
        heap.insert(makeReq("REQ-2", a, "SUP-001", 10, 5, 2));
        heap.insert(makeReq("REQ-3", a, "SUP-001", 10, 4, 3));
        assertEquals("REQ-2", heap.removeMax().getRequestId(), "First removal should be REQ-2 (5)");
        assertEquals("REQ-3", heap.removeMax().getRequestId(), "Second removal should be REQ-3 (4)");
        assertEquals("REQ-1", heap.removeMax().getRequestId(), "Third removal should be REQ-1 (2)");
        assertTrue(heap.isEmpty(), "Heap must be empty after removing all");
    }

    private static void test04CriticalVsLowerOrdering() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        AffectedArea a = makeArea("AREA-1", "Godagari", "Rajshahi", "Rajshahi", "Godagari", 900);
        heap.insert(makeReq("REQ-MIN", a, "SUP-001", 10, 1, 1));
        heap.insert(makeReq("REQ-LOW", a, "SUP-001", 10, 2, 2));
        heap.insert(makeReq("REQ-MOD", a, "SUP-001", 10, 3, 3));
        heap.insert(makeReq("REQ-HIGH", a, "SUP-001", 10, 4, 4));
        heap.insert(makeReq("REQ-CRIT", a, "SUP-001", 10, 5, 5));
        ReliefRequest[] ordered = heap.getPriorityOrderedRequests();
        assertEquals("REQ-CRIT", ordered[0].getRequestId(), "Urgency 5 first");
        assertEquals("REQ-HIGH", ordered[1].getRequestId(), "Urgency 4 second");
        assertEquals("REQ-MOD", ordered[2].getRequestId(), "Urgency 3 third");
        assertEquals("REQ-LOW", ordered[3].getRequestId(), "Urgency 2 fourth");
        assertEquals("REQ-MIN", ordered[4].getRequestId(), "Urgency 1 fifth");
    }

    private static void test05EqualPriorityFifo() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        AffectedArea a = makeArea("AREA-1", "Shyamnagar", "Khulna", "Satkhira", "Shyamnagar", 1200);
        heap.insert(makeReq("REQ-THIRD", a, "SUP-001", 10, 5, 30));
        heap.insert(makeReq("REQ-FIRST", a, "SUP-001", 10, 5, 10));
        heap.insert(makeReq("REQ-SECOND", a, "SUP-001", 10, 5, 20));
        assertEquals("REQ-FIRST", heap.removeMax().getRequestId(), "Smallest arrivalSequence first");
        assertEquals("REQ-SECOND", heap.removeMax().getRequestId(), "Second smallest arrivalSequence second");
        assertEquals("REQ-THIRD", heap.removeMax().getRequestId(), "Largest arrivalSequence third");
    }

    private static void test06EmptyHeap() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        assertTrue(heap.isEmpty(), "New heap should be empty");
        assertEquals(0, heap.size(), "Empty heap size should be 0");
        assertEquals(null, heap.peekMax(), "peekMax on empty heap should return null");
        assertEquals(null, heap.removeMax(), "removeMax on empty heap should return null");
    }

    private static void test07HeapPersistenceRestoration() throws IOException {
        Path dir = createTempDataDir("t07");
        try {
            DataStore store = new DataStore(dir.toString());
            ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
            ReliefInventory inv = new ReliefInventory();
            DistributionHistory hist = new DistributionHistory();
            DataStore.Metadata meta = new DataStore.Metadata();
            AffectedArea a = makeArea("AREA-001", "Gabura", "Khulna", "Satkhira", "Shyamnagar", 5000);
            heap.insert(makeReq("REQ-B", a, "SUP-001", 100, 5, 25));
            heap.insert(makeReq("REQ-A", a, "SUP-001", 100, 5, 12));
            heap.insert(makeReq("REQ-C", a, "SUP-001", 100, 3, 5));
            store.saveAll(heap, inv, hist, meta);

            ReliefRequestMaxHeap restored = new ReliefRequestMaxHeap();
            DataStore.Metadata restoredMeta = new DataStore.Metadata();
            store.loadAll(restored, new ReliefInventory(), new DistributionHistory(), restoredMeta);

            assertEquals(3, restored.size(), "Restored heap size should be 3");
            assertEquals("REQ-A", restored.removeMax().getRequestId(), "Earlier seq REQ-A must be root after restore");
            assertEquals("REQ-B", restored.removeMax().getRequestId(), "Later seq REQ-B must come next");
            assertEquals("REQ-C", restored.removeMax().getRequestId(), "Lower urgency REQ-C must come last");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test08LinkedListAppend() {
        DistributionHistory list = new DistributionHistory();
        list.append(makeDist("DIST-1", "REQ-1", "AREA-1", "Shyamnagar", 1000));
        list.append(makeDist("DIST-2", "REQ-2", "AREA-2", "Tahirpur", 2000));
        assertEquals(2, list.size(), "List size should be 2");
        DistributionRecord[] arr = list.toArray();
        assertEquals("DIST-1", arr[0].getDistributionId(), "First element should be DIST-1");
        assertEquals("DIST-2", arr[1].getDistributionId(), "Second element should be DIST-2");
    }

    private static void test09HeadAndTailCorrectness() {
        DistributionHistory list = new DistributionHistory();
        DistributionRecord d1 = makeDist("DIST-1", "REQ-1", "AREA-1", "A1", 100);
        DistributionRecord d2 = makeDist("DIST-2", "REQ-2", "AREA-2", "A2", 200);
        list.append(d1);
        assertEquals(list.getHead(), list.getTail(), "Single node: head and tail must be same");
        list.append(d2);
        assertEquals("DIST-1", list.getHead().data.getDistributionId(), "Head must stay DIST-1");
        assertEquals("DIST-2", list.getTail().data.getDistributionId(), "Tail must advance to DIST-2");
        assertEquals(null, list.getTail().next, "Tail.next must be null");
    }

    private static void test10LinkedListEmpty() {
        DistributionHistory list = new DistributionHistory();
        assertTrue(list.isEmpty(), "New list should be empty");
        assertEquals(0, list.size(), "Empty list size should be 0");
        assertEquals(null, list.getHead(), "Empty list head is null");
        assertEquals(null, list.getTail(), "Empty list tail is null");
        assertEquals(0, list.toArray().length, "toArray on empty list should be length 0");
    }

    private static void test11InventoryInsertion() {
        ReliefInventory inv = new ReliefInventory();
        inv.addSupply(new SupplyItem("SUP-001", "Rice", "Food", 500, "kg", 100, "2026-05-01"));
        assertEquals(1, inv.size(), "Inventory size should be 1");
        assertEquals(100, inv.getCapacity(), "Default inventory capacity must be 100");
    }

    private static void test12InventoryCapacity() {
        ReliefInventory inv = new ReliefInventory(2);
        inv.addSupply(new SupplyItem("SUP-1", "Rice", "Food", 10, "kg", 2, "now"));
        inv.addSupply(new SupplyItem("SUP-2", "Water", "Water", 10, "litres", 2, "now"));
        assertTrue(inv.isFull(), "Inventory should report full at capacity 2");
        boolean threw = false;
        try {
            inv.addSupply(new SupplyItem("SUP-3", "ORS", "Health", 10, "sachets", 2, "now"));
        } catch (IllegalStateException ex) {
            threw = true;
        }
        assertTrue(threw, "Adding beyond capacity must throw IllegalStateException");
    }

    private static void test13InventorySearching() {
        ReliefInventory inv = new ReliefInventory();
        inv.addSupply(new SupplyItem("SUP-001", "Drinking Water", "Water", 300, "litres", 50, "now"));
        SupplyItem found = inv.searchSupply("sup-001");
        assertTrue(found != null && "Drinking Water".equals(found.getSupplyName()), "searchSupply must find item case-insensitively");
        assertEquals(null, inv.searchSupply("SUP-999"), "Missing item must return null");
    }

    private static void test14InventoryUpdate() {
        ReliefInventory inv = new ReliefInventory();
        inv.addSupply(new SupplyItem("SUP-001", "Rice", "Food", 100, "kg", 20, "t1"));
        inv.updateStock("SUP-001", 250, 40, "t2");
        assertEquals(250, inv.searchSupply("SUP-001").getAvailableQuantity(), "Stock should update to 250");
        assertEquals(40, inv.searchSupply("SUP-001").getMinimumStockLevel(), "Min threshold should update to 40");
    }

    private static void test15NegativeStockPrevention() {
        ReliefInventory inv = new ReliefInventory();
        inv.addSupply(new SupplyItem("SUP-001", "Rice", "Food", 50, "kg", 10, "t1"));
        boolean threwUpdate = false;
        try {
            inv.updateStock("SUP-001", -5, 10, "t2");
        } catch (IllegalArgumentException ex) {
            threwUpdate = true;
        }
        boolean threwDeduct = false;
        try {
            inv.deductStock("SUP-001", 60, "t2");
        } catch (IllegalStateException ex) {
            threwDeduct = true;
        }
        assertTrue(threwUpdate, "Negative stock update must be rejected");
        assertTrue(threwDeduct, "Over-deduction must be rejected");
        assertEquals(50, inv.searchSupply("SUP-001").getAvailableQuantity(), "Original quantity must remain intact");
    }

    private static void test16SuccessfulDistribution() throws IOException {
        Path dir = createTempDataDir("t16");
        try {
            ReliefManagementService svc = new ReliefManagementService(dir.toString());
            svc.addSupply("SUP-001", "Drinking Water", "Water", 500, "litres", 100);
            ReliefRequest req = svc.registerAreaAndInitialRequest(
                    "Gabura", "Khulna", "Satkhira", "Shyamnagar", "Union Parishad",
                    "Gabura", "Ward 4", "Gabura Char", "Coastal locality", "Cyclone", "Demo",
                    2000, 450, 5, "Blocked", "Disrupted", "Occupied", "Union",
                    "", "", "", "", "", "", "SUP-001", 150, 5, "Critical water need"
            );
            ReliefManagementService.ProcessOutcome out = svc.processNextRequest("Shyamnagar Hub", req.getRequestId());
            assertTrue(out.success, "Distribution should succeed");
            assertEquals(350, svc.findSupply("SUP-001").getAvailableQuantity(), "Stock should be 500 - 150 = 350");
            assertEquals(0, svc.getPendingHeap().size(), "Heap should now be empty");
            assertEquals(1, svc.getDistributionHistory().size(), "History should have 1 record");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test17InsufficientInventory() throws IOException {
        Path dir = createTempDataDir("t17");
        try {
            ReliefManagementService svc = new ReliefManagementService(dir.toString());
            svc.addSupply("SUP-008", "Tarpaulins", "Shelter", 30, "rolls", 50);
            ReliefRequest req = svc.registerAreaAndInitialRequest(
                    "Gabura", "Khulna", "Satkhira", "Shyamnagar", "Union Parishad",
                    "Gabura", "Ward 4", "Gabura Char", "Coastal locality", "Cyclone", "Demo",
                    2000, 450, 5, "Blocked", "Disrupted", "Occupied", "Union",
                    "", "", "", "", "", "", "SUP-008", 100, 5, "Need tarpaulins"
            );
            ReliefManagementService.ProcessOutcome out = svc.processNextRequest("Center", req.getRequestId());
            assertTrue(!out.success, "Process should fail due to shortage");
            assertEquals(70, out.shortageQuantity, "Shortage should be 100 - 30 = 70");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test18NoPartialDeduction() throws IOException {
        Path dir = createTempDataDir("t18");
        try {
            ReliefManagementService svc = new ReliefManagementService(dir.toString());
            svc.addSupply("SUP-008", "Tarpaulins", "Shelter", 30, "rolls", 50);
            ReliefRequest req = svc.registerAreaAndInitialRequest(
                    "Tahirpur", "Sylhet", "Sunamganj", "Tahirpur", "Union Parishad",
                    "Sreepur", "Ward 2", "Haor Para", "Haor", "Flash Flood", "Demo",
                    1500, 320, 4, "Boat Only", "Contaminated", "School", "Upazila",
                    "", "", "", "", "", "", "SUP-008", 80, 4, "Need shelter"
            );
            svc.processNextRequest("Center", req.getRequestId());
            assertEquals(30, svc.findSupply("SUP-008").getAvailableQuantity(), "Stock must remain 30 with no partial deduction");
            assertEquals(0, svc.getDistributionHistory().size(), "No history record may be added on shortage");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test19RequestReinsertedAfterShortage() throws IOException {
        Path dir = createTempDataDir("t19");
        try {
            ReliefManagementService svc = new ReliefManagementService(dir.toString());
            svc.addSupply("SUP-008", "Tarpaulins", "Shelter", 30, "rolls", 50);
            ReliefRequest r1 = svc.registerAreaAndInitialRequest(
                    "Area One", "Khulna", "Satkhira", "Shyamnagar", "Union Parishad",
                    "U1", "W1", "Char 1", "Char", "Cyclone", "Demo",
                    1000, 200, 5, "Blocked", "Disrupted", "Needed", "Union",
                    "", "", "", "", "", "", "SUP-008", 100, 5, "First critical"
            );
            ReliefRequest r2 = svc.createAdditionalRequest(r1.getAffectedArea().getAreaId(), "SUP-008", 20, 5, "Second critical");
            svc.processNextRequest("Center", r1.getRequestId());
            ReliefRequest topAfter = svc.peekNextRequest();
            assertEquals(r1.getRequestId(), topAfter.getRequestId(), "r1 must remain ahead of r2 after reinsertion");
            assertEquals(r1.getArrivalSequence(), topAfter.getArrivalSequence(), "Original arrivalSequence must be preserved");
            assertTrue(r1.getArrivalSequence() < r2.getArrivalSequence(), "r1 sequence < r2 sequence");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test20LinearSearchAreaId() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        DistributionHistory hist = new DistributionHistory();
        AffectedArea a = makeArea("AREA-007", "Chauhali Char", "Rajshahi", "Sirajganj", "Chauhali", 3000);
        heap.insert(makeReq("REQ-10", a, "SUP-001", 50, 4, 1));
        hist.append(makeDist("DIST-10", "REQ-09", "AREA-007", "Chauhali Char", 3000));
        LinearSearch.SearchResult res = LinearSearch.searchByAreaId("area-007", heap, hist);
        assertEquals(1, res.getPendingMatches().length, "Should find 1 pending match");
        assertEquals(1, res.getCompletedMatches().length, "Should find 1 completed match");
    }

    private static void test21LinearSearchAreaName() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        DistributionHistory hist = new DistributionHistory();
        AffectedArea a = makeArea("AREA-002", "Tanguar Haor Basin", "Sylhet", "Sunamganj", "Tahirpur", 4500);
        heap.insert(makeReq("REQ-20", a, "SUP-001", 50, 3, 1));
        LinearSearch.SearchResult res = LinearSearch.searchByAreaName("haor", heap, hist);
        assertEquals(1, res.getPendingMatches().length, "Case-insensitive substring 'haor' must match Tanguar Haor Basin");
    }

    private static void test22LinearSearchRequestId() {
        ReliefRequestMaxHeap heap = new ReliefRequestMaxHeap();
        DistributionHistory hist = new DistributionHistory();
        hist.append(makeDist("DIST-22", "REQ-999", "AREA-001", "Gabura", 5000));
        LinearSearch.SearchResult res = LinearSearch.searchByRequestId("req-999", heap, hist);
        assertEquals(1, res.getCompletedMatches().length, "Request ID search must also find completed distribution records");
    }

    private static void test23MergeSortAscending() {
        DistributionHistory hist = new DistributionHistory();
        hist.append(makeDist("D1", "R1", "A1", "Area1", 5000));
        hist.append(makeDist("D2", "R2", "A2", "Area2", 1200));
        hist.append(makeDist("D3", "R3", "A3", "Area3", 3400));
        DistributionRecord[] sorted = MergeSort.sortHistoryByPopulation(hist, true);
        assertEquals(1200, sorted[0].getAffectedPopulation(), "Ascending index 0");
        assertEquals(3400, sorted[1].getAffectedPopulation(), "Ascending index 1");
        assertEquals(5000, sorted[2].getAffectedPopulation(), "Ascending index 2");
    }

    private static void test24MergeSortDescending() {
        DistributionHistory hist = new DistributionHistory();
        hist.append(makeDist("D1", "R1", "A1", "Area1", 1200));
        hist.append(makeDist("D2", "R2", "A2", "Area2", 8900));
        hist.append(makeDist("D3", "R3", "A3", "Area3", 3400));
        DistributionRecord[] sorted = MergeSort.sortHistoryByPopulation(hist, false);
        assertEquals(8900, sorted[0].getAffectedPopulation(), "Descending index 0");
        assertEquals(3400, sorted[1].getAffectedPopulation(), "Descending index 1");
        assertEquals(1200, sorted[2].getAffectedPopulation(), "Descending index 2");
    }

    private static void test25MergeSortStability() {
        DistributionHistory hist = new DistributionHistory();
        hist.append(makeDist("D-FIRST", "R1", "A1", "First Equal", 3000));
        hist.append(makeDist("D-LOW", "R2", "A2", "Lower", 1000));
        hist.append(makeDist("D-SECOND", "R3", "A3", "Second Equal", 3000));
        DistributionRecord[] asc = MergeSort.sortHistoryByPopulation(hist, true);
        assertEquals("D-FIRST", asc[1].getDistributionId(), "Equal population D-FIRST must stay before D-SECOND (asc)");
        assertEquals("D-SECOND", asc[2].getDistributionId(), "Equal population D-SECOND must follow D-FIRST (asc)");
        DistributionRecord[] desc = MergeSort.sortHistoryByPopulation(hist, false);
        assertEquals("D-FIRST", desc[0].getDistributionId(), "Equal population D-FIRST must stay before D-SECOND (desc)");
        assertEquals("D-SECOND", desc[1].getDistributionId(), "Equal population D-SECOND must follow D-FIRST (desc)");
    }

    private static void test26DuplicateIdHandling() {
        ReliefInventory inv = new ReliefInventory();
        inv.addSupply(new SupplyItem("SUP-001", "Rice", "Food", 100, "kg", 20, "now"));
        boolean threw = false;
        try {
            inv.addSupply(new SupplyItem("sup-001", "Duplicate Rice", "Food", 50, "kg", 10, "now"));
        } catch (IllegalArgumentException ex) {
            threw = true;
        }
        assertTrue(threw, "Duplicate Supply ID must be rejected");
    }

    private static void test27InvalidInputs() throws IOException {
        Path dir = createTempDataDir("t27");
        try {
            ReliefManagementService svc = new ReliefManagementService(dir.toString());
            svc.addSupply("SUP-001", "Water", "Water", 100, "litres", 20);
            boolean rejectedPop = false;
            try {
                svc.registerAreaAndInitialRequest(
                        "Test", "Dhaka", "Dhaka", "Savar", "Pourashava",
                        "Savar", "1", "Center", "Mahalla", "Flood", "Demo",
                        0, 10, 3, "Passable", "OK", "OK", "Upazila",
                        "", "", "", "", "", "", "SUP-001", 10, 3, "Reason"
                );
            } catch (IllegalArgumentException ex) {
                rejectedPop = true;
            }
            boolean rejectedUrgency = false;
            try {
                svc.registerAreaAndInitialRequest(
                        "Test", "Dhaka", "Dhaka", "Savar", "Pourashava",
                        "Savar", "1", "Center", "Mahalla", "Flood", "Demo",
                        100, 10, 3, "Passable", "OK", "OK", "Upazila",
                        "", "", "", "", "", "", "SUP-001", 10, 9, "Invalid urgency"
                );
            } catch (IllegalArgumentException ex) {
                rejectedUrgency = true;
            }
            assertTrue(rejectedPop, "Zero population must be rejected");
            assertTrue(rejectedUrgency, "Urgency outside 1..5 must be rejected");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test28MalformedPersistenceRecords() throws IOException {
        Path dir = createTempDataDir("t28");
        try {
            ReliefInventory inv = new ReliefInventory();
            inv.addSupply(new SupplyItem("SUP-001", "Rice", "Food", 100, "kg", 20, "2026-05-01"));
            DataStore store = new DataStore(dir.toString());
            store.saveAll(new ReliefRequestMaxHeap(), inv, new DistributionHistory(), new DataStore.Metadata());

            // Append a corrupt record to inventory.dat without touching valid line
            Path invFile = dir.resolve("inventory.dat");
            String existing = Files.readString(invFile, StandardCharsets.UTF_8);
            Files.writeString(invFile, existing + "CORRUPT|BAD_RECORD|XYZ\n", StandardCharsets.UTF_8);

            ReliefInventory reloaded = new ReliefInventory();
            store.loadAll(new ReliefRequestMaxHeap(), reloaded, new DistributionHistory(), new DataStore.Metadata());
            assertEquals(1, reloaded.size(), "Valid supply record must still load when another line is corrupt");
            assertTrue(store.getLastCorruptRecordCount() >= 1, "Corrupt line count must be tracked");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test29DemoDataLoading() throws IOException {
        Path dir = createTempDataDir("t29");
        try {
            ReliefManagementService svc = new ReliefManagementService(dir.toString());
            int firstAdd = svc.loadBangladeshDemoData();
            int secondAdd = svc.loadBangladeshDemoData();
            assertTrue(firstAdd > 0, "First demo load must add records");
            assertEquals(0, secondAdd, "Second demo load must not duplicate records");
            assertEquals(4, svc.getUniqueAffectedAreas().length, "Must have all 4 Bangladesh demo scenarios");
            assertTrue(svc.getLowStockItems().length >= 1, "Demo must include low-stock items");
            assertTrue(svc.getDistributionHistory().size() >= 1, "Demo must include completed distribution(s)");
        } finally {
            deleteDir(dir);
        }
    }

    private static void test30PersistenceAfterRestart() throws IOException {
        Path dir = createTempDataDir("t30");
        try {
            ReliefManagementService svc1 = new ReliefManagementService(dir.toString());
            svc1.addSupply("SUP-001", "Drinking Water", "Water", 1000, "litres", 100);
            ReliefRequest r1 = svc1.registerAreaAndInitialRequest(
                    "Shyamnagar Belt", "Khulna", "Satkhira", "Shyamnagar", "Union Parishad",
                    "Gabura", "Ward 4", "Gabura Char", "Coastal locality", "Cyclone", "Restart Test",
                    8000, 1700, 5, "Blocked", "Saline", "Occupied", "Union",
                    "BMD", "REF-1", "2026-05-18 09:00", "Signal Ref", "2026-05-18", "Notes",
                    "SUP-001", 200, 5, "Urgent water"
            );
            ReliefRequest r2 = svc1.createAdditionalRequest("AREA-001", "SUP-001", 100, 4, "Secondary water");
            svc1.processNextRequest("Shyamnagar Hub", r1.getRequestId());

            // Simulate full server restart by instantiating a brand new service reading same directory
            ReliefManagementService svc2 = new ReliefManagementService(dir.toString());
            svc2.initialize();

            assertEquals(800, svc2.findSupply("SUP-001").getAvailableQuantity(), "Inventory deduction must persist across restart");
            assertEquals(1, svc2.getDistributionHistory().size(), "Completed distribution must persist across restart");
            assertEquals(1, svc2.getPendingHeap().size(), "Remaining pending request must persist across restart");
            assertEquals(r2.getRequestId(), svc2.peekNextRequest().getRequestId(), "Remaining request ID must match");
        } finally {
            deleteDir(dir);
        }
    }
}
