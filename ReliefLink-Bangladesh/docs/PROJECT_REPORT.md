# RELIEFLINK BANGLADESH
## Bangladesh Disaster Relief Request & Distribution Management System
### Technical & Academic Project Report

---

## 1. Cover Information
- **Project Title:** RELIEFLINK BANGLADESH — Bangladesh Disaster Relief Request & Distribution Management System
- **Course:** BIC2214 – Data Structures & Algorithms
- **Team Size:** 2 Students (`MD Aminur Rahman Eusha / 1702400154`, `Marwan / 1702300103`)
- **Implementation Stack:** Java 21+ Standard Library (`com.sun.net.httpserver.HttpServer`), HTML5, CSS3, Vanilla JavaScript, UTF-8 Base64 Local File Persistence
- **Academic Disclaimer:** This system is a local educational simulation built strictly for Data Structures & Algorithms coursework. It is **not** affiliated with or operated by the Government of Bangladesh, DDM, BMD, BWDB, or BDRCS, and all demonstration scenarios contain fictional values.

---

## 2. Project Abstract
Disaster relief coordination in Bangladesh involves managing urgent supply requests across diverse geographic regions—coastal cyclone belts, northeastern Haor basins, eroding riverine chars, and drought-prone Barind tracts—under strict supply constraints. **ReliefLink Bangladesh** is a full-stack, zero-dependency Java web application designed to demonstrate how foundational Data Structures and Algorithms solve real-world triage, logging, inventory tracking, searching, and reporting problems.

The backend implements **exactly three persistent application data structures** manually without `java.util` collection libraries: a **Binary Max-Heap** (`ReliefRequestMaxHeap`) with FIFO arrival-sequence tie-breaking, a **Singly Linked List** (`DistributionHistory`) with `O(1)` tail insertion, and a fixed-capacity **Inventory Array** (`ReliefInventory`). It further implements **two designated algorithms**: **Linear Search** (`LinearSearch`) across both pending requests and completed records, and stable **Merge Sort** (`MergeSort`) on distribution history sorted by affected population. A local `HttpServer` (`127.0.0.1:8080`) renders a responsive English/বাংলা operations dashboard backed by atomic transaction safety and UTF-8 Base64 file persistence.

---

## 3. Introduction
Effective humanitarian logistics depends on answering three operational questions accurately:
1. *Which affected community must be served first?*
2. *Do we have sufficient verified stock to fulfill that request without over-committing inventory?*
3. *How do we preserve an auditable record of completed deliveries for post-distribution analysis?*

In introductory programming, developers often rely on built-in libraries (`PriorityQueue`, `ArrayList`, `HashMap`, `Collections.sort`). In **BIC2214**, students build those structures from first principles to master memory layout, pointer manipulation, recursion, and asymptotic complexity. ReliefLink Bangladesh bridges classroom theory and a realistic Bangladeshi coordination workflow.

---

## 4. Bangladesh Disaster-Management Context
Bangladesh's topography—comprising the Ganges-Brahmaputra-Meghna delta, coastal polders, northeastern Haor wetlands, and northwestern Barind highlands—exposes communities to distinct seasonal hazards:
- Coastal cyclones and storm surges (e.g., Satkhira, Khulna)
- Monsoon and riverine floods
- Pre-monsoon Haor flash floods (e.g., Sunamganj)
- Riverbank erosion along major rivers (e.g., Sirajganj)
- Drought and extreme heat in the Barind region (e.g., Rajshahi)
- Landslides in hilly areas, lightning, and earthquakes

Local coordination in Bangladesh is organized across District (DDMC), Upazila (UZDMC), Union (UDMC), Pourashava (PDMC), and City Corporation (CCDMC) committees. ReliefLink Bangladesh uses these tiers strictly as administrative reporting labels and links administrators to official portals (DDM, DDM AWARE, BWDB FFWC, BDRCS CPP) for real-world reference.

---

## 5. Problem Statement
Emergency relief desks face four recurring data-management challenges:
1. **Priority Inversion:** Chronological request lists delay life-saving Critical requests behind earlier Low-priority entries.
2. **Fair Tie-Breaking:** Requests sharing the same urgency level must follow First-In, First-Out (FIFO) arrival order.
3. **Unsafe Stock Deduction:** Partial deduction or negative inventory corrupts warehouse counts when stock is short.
4. **Search & Population Analysis:** Coordinators must trace an Area ID, Area Name, or Request ID across both active and completed records, and rank completed distributions by affected population size.

---

## 6. Objectives
- Implement a manual array-backed **Binary Max-Heap** with urgency + arrival-sequence ordering.
- Implement a manual **Singly Linked List** with `head` and `tail` pointers for `O(1)` append.
- Implement a fixed-capacity **Inventory Array** (`100` items) with negative-stock and duplicate-ID guards.
- Implement manual **Linear Search** (`O(n)`) and stable recursive **Merge Sort** (`O(n log n)`).
- Avoid introducing any fourth persistent data structure or `java.util` collection classes.
- Deliver a responsive, bilingual (English / বাংলা) local Java web application with file persistence and 30 automated tests.

---

## 7. Project Scope
**In Scope:**
- Local single-node web server (`127.0.0.1:8080`) using JDK `HttpServer`.
- 10 web modules (Dashboard, Affected Areas, Disaster Events, Relief Requests, Inventory, Distribution Management, Distribution History, Search & Tracking, Reports & Analytics, Settings).
- Atomic distribution processing with shortage reinsertion.
- Idempotent fictional Bangladesh demonstration dataset (4 scenarios).
- UTF-8 Base64 `.dat` persistence and 30 automated tests in `DsaTests.java`.

**Out of Scope:**
- Multi-user authentication, external SQL databases, live government API feeds, SMS/emergency auto-dispatch, and cloud deployment.

---

## 8. Functional Requirements
See [FUNCTIONAL_REQUIREMENTS.md](FUNCTIONAL_REQUIREMENTS.md) for the complete `FR-01` through `FR-13` specification matrix covering Dashboard statistics, Area & Request registration, Manual Event logging, Max-Heap queue view, Inventory management, Atomic Distribution & Shortage recovery, Merge-Sorted History, Linear Search, Reports, Bilingual UI, and Persistence.

---

## 9. Non-Functional Requirements
- **Zero External Dependencies:** Pure Java 21+ JDK and vanilla HTML5/CSS3/JS.
- **Data Integrity & Concurrency:** `synchronized` service methods, `expectedRequestId` conflict check, atomic `.tmp` file replacement, and negative-stock prevention.
- **Security Hygiene:** Loopback-only binding (`127.0.0.1`), 256 KB POST body limit, HTML escaping (`escapeHtml`), canonical path checks for static assets, and `POST/Redirect/GET` (`303`).
- **Accessibility & Localization:** Full English and বাংলা UI rendering via UTF-8 without external font CDNs.

---

## 10. System Architecture
The application uses a layered server-rendered architecture (`Main` -> `ReliefManagementServer` -> `HtmlRenderer` / `ReliefManagementService` -> 3 DSA structures + `LinearSearch` + `MergeSort` -> `DataStore`). Full architectural diagram and concurrency notes are documented in [SYSTEM_ARCHITECTURE.md](SYSTEM_ARCHITECTURE.md).

---

## 11. Administrative-Location Design
`AffectedArea.java` models Bangladesh's multi-tier hierarchy:
- `division` (8 Bangladesh divisions)
- `district` (Zila)
- `upazila`
- `localGovernmentType` (`Union Parishad`, `Pourashava`, `City Corporation`)
- `unionName` and `wardNumber`
- `localityName` and `localityType` (`Village`, `Mahalla`, `Char`, `Haor`, `Hill locality`, `Coastal locality`, `Other`)
- `coordinationLevel` (`District` -> `DDMC`, `Upazila` -> `UZDMC`, `Union` -> `UDMC`, `Pourashava` -> `PDMC`, `City Corporation Ward` -> `CCDMC`)

---

## 12. Disaster Categories and Local Relief Supply Design
- **12 Supported Disaster Categories:** Cyclone, Storm Surge, Monsoon Flood, Riverine Flood, Flash Flood, Riverbank Erosion, Landslide, Drought, Extreme Heat, Lightning, Earthquake, Other Severe Weather Event.
- **Urgency & Damage Separation:** `damageLevel` (`1 = Minor` to `5 = Extreme`) measures physical impact, whereas `urgencyLevel` (`1 = Minimal` to `5 = Critical`) governs heap priority with mandatory administrator justification.
- **Bangladeshi Supply Units & Suggestions:** `kg`, `litres`, `packets`, `pieces`, `sachets`, `kits`, `rolls`, `cartons` across 24 quick-fill presets (Food, Water, Health & Hygiene, Shelter, Emergency Equipment).

---

## 13. Data Structure Design & Diagrams
Only three persistent application structures exist:
1. `ReliefRequestMaxHeap` — pending requests
2. `DistributionHistory` — completed distributions
3. `ReliefInventory` — relief supply stock

**Intelligent Area Continuity (No Fourth Persistent Structure):** Each `ReliefRequest` stores an `AffectedArea` instance, and each `DistributionRecord` copies all administrative, hazard, warning, and population fields upon completion. Additional requests for an existing Area ID locate the area via `LinearSearch.findAreaById()` across the heap first and the linked list second.

### Visual Data Structure Diagrams

#### 13.1 Binary Max-Heap (`ReliefRequestMaxHeap`)
```mermaid
flowchart TD
    R0["Index 0 (Root): REQ-0004 | Urgency 5 | Seq #4"] --> R1["Index 1: REQ-0005 | Urgency 5 | Seq #5"]
    R0 --> R2["Index 2: REQ-0006 | Urgency 4 | Seq #6"]
    R1 --> R3["Index 3: REQ-0007 | Urgency 4 | Seq #7"]
    R1 --> R4["Index 4: REQ-0008 | Urgency 4 | Seq #8"]
    R2 --> R5["Index 5: REQ-0009 | Urgency 3 | Seq #9"]
```

```text
Backing Array:  [ heap[0] | heap[1] | heap[2] | heap[3] | heap[4] | heap[5] | ... ]
Index Formula:  parent(i) = (i - 1) / 2   |   left(i) = 2*i + 1   |   right(i) = 2*i + 2
```

#### 13.2 Singly Linked List (`DistributionHistory`)
```mermaid
flowchart LR
    HEAD["head"] --> N1["DIST-0001 (Chauhali, Pop 6200)"]
    N1 -->|next| N2["DIST-0002 (Tahirpur, Pop 9400)"]
    N2 -->|next| N3["DIST-0003 (Shyamnagar, Pop 14800)"]
    N3 -->|next| NULL["null"]
    TAIL["tail"] --> N3
```

#### 13.3 Fixed-Capacity Inventory Array (`ReliefInventory`)
```text
SupplyItem[100]:
+----------+----------+----------+-----+-----------+------+-----+------+
| SUP-001  | SUP-002  | SUP-003  | ... | SUP-012   | null | ... | null |
| Water    | Rice     | Dry Food |     | SolarLamp |      |     |      |
+----------+----------+----------+-----+-----------+------+-----+------+
   idx 0      idx 1      idx 2           idx (size-1)            idx 99
```

---

## 14. Why the Three Data Structures Were Selected
1. **Binary Max-Heap** provides `O(log n)` priority insertion/removal and `O(1)` root peek—ideal for dynamic triage.
2. **Singly Linked List (`head` + `tail`)** provides `O(1)` chronological tail append without pre-allocating fixed capacity for unbounded historical logs.
3. **Fixed-Capacity Array (`SupplyItem[100]`)** cleanly enforces warehouse catalog limits without `ArrayList` or `HashMap`.

---

## 15. Binary Max-Heap Explanation (`ReliefRequestMaxHeap`)
Uses zero-based array indexing where for node `i`: `parent = (i - 1) / 2`, `left = 2*i + 1`, `right = 2*i + 2`. `insert()` appends at `heap[size]` and runs `heapifyUp()`. `removeMax()` replaces `heap[0]` with `heap[size - 1]` and runs `heapifyDown()`. `hasHigherPriority(a, b)` ranks larger `urgencyLevel` first and breaks ties using smaller `arrivalSequence`.

---

## 16. Singly Linked List Explanation (`DistributionHistory`)
Each completed `DistributionRecord` is wrapped in a `Node(data, next)`. When empty, `head = tail = newNode`. Otherwise `tail.next = newNode; tail = newNode;`. `toArray()` traverses `head` to `tail` in `O(n)` to supply records for history tables and `MergeSort`.

---

## 17. Inventory Array Explanation (`ReliefInventory`)
Maintains `SupplyItem[] items = new SupplyItem[capacity]` (`capacity = 100` by default) and `int size`. `addSupply()` checks non-null fields, non-negative quantities, capacity bounds, and duplicate IDs via `searchSupply()`. `deductStock()` verifies sufficiency before decrementing `availableQuantity`.

---

## 18. Linear Search Explanation (`LinearSearch`)
Scans `ReliefRequestMaxHeap.toArray()` and `DistributionHistory.toArray()` sequentially in `O(n)` time. Supports exact case-insensitive `AREA_ID` and `REQUEST_ID` matching, plus case-insensitive substring `AREA_NAME` matching. Uses a two-pass count-and-allocate pattern to return exact-sized arrays without `ArrayList`.

---

## 19. Merge Sort Explanation (`MergeSort`)
Extracts `DistributionRecord[]` from `DistributionHistory` and recursively divides the range `[left, right]` at `mid = left + (right - left) / 2` until `left >= right`. During `merge()`, a temporary working array `temp[]` compares `affectedPopulation` using `<=` (ascending) or `>=` (descending), guaranteeing stability for equal populations.

---

## 20. Pseudocode
Complete step-by-step pseudocode for Heap operations, Linked List append, Linear Search, Merge Sort, and Atomic Distribution Processing is provided in [ALGORITHM_PSEUDOCODE.md](ALGORITHM_PSEUDOCODE.md).

---

## 21. Class Design & Class Diagram

```mermaid
classDiagram
    class Main {
        +main(String[] args)
    }
    class ReliefManagementServer {
        -ReliefManagementService service
        -HtmlRenderer renderer
        -HttpServer server
        +start(int port)
        +stop()
    }
    class ReliefManagementService {
        -ReliefRequestMaxHeap pendingHeap
        -DistributionHistory distributionHistory
        -ReliefInventory inventory
        -DataStore dataStore
        +registerAreaAndInitialRequest(...)
        +createAdditionalRequest(...)
        +processNextRequest(...)
        +loadBangladeshDemoData()
        +resetAllData()
    }
    class ReliefRequestMaxHeap {
        -ReliefRequest[] heap
        -int size
        +insert(ReliefRequest)
        +peekMax() ReliefRequest
        +removeMax() ReliefRequest
        +heapifyUp(int)
        +heapifyDown(int)
        +getPriorityOrderedRequests() ReliefRequest[]
    }
    class DistributionHistory {
        -Node head
        -Node tail
        -int size
        +append(DistributionRecord)
        +toArray() DistributionRecord[]
    }
    class ReliefInventory {
        -SupplyItem[] items
        -int size
        -int capacity
        +addSupply(SupplyItem)
        +searchSupply(String) SupplyItem
        +updateStock(...)
        +deductStock(...)
        +lowStockCheck() SupplyItem[]
    }
    class LinearSearch {
        +findAreaById(...) AffectedArea
        +executeSearch(...) SearchResult
    }
    class MergeSort {
        +sortHistoryByPopulation(DistributionHistory, boolean) DistributionRecord[]
    }
    class DataStore {
        +saveAll(...)
        +loadAll(...)
    }
    class HtmlRenderer {
        +renderDashboard(...)
        +renderAreasPage(...)
        +renderEventsPage(...)
        +renderRequestsPage(...)
        +renderInventoryPage(...)
        +renderDistributionsPage(...)
        +renderHistoryPage(...)
        +renderSearchPage(...)
        +renderReportsPage(...)
        +renderSettingsPage(...)
        +renderNotFoundPage(...)
    }
    class ReliefRequest {
        -String requestId
        -AffectedArea affectedArea
        -String supplyId
        -int requestedQuantity
        -int urgencyLevel
        -long arrivalSequence
    }
    class AffectedArea {
        -String areaId
        -String division
        -String district
        -String upazila
        -String disasterType
        -int affectedPopulation
    }
    class SupplyItem {
        -String supplyId
        -String supplyName
        -String category
        -int availableQuantity
        -String unit
        -int minimumStockLevel
    }
    class DistributionRecord {
        -String distributionId
        -String requestId
        -String areaId
        -int affectedPopulation
        -int distributedQuantity
    }

    Main --> ReliefManagementServer
    Main --> ReliefManagementService
    ReliefManagementServer --> ReliefManagementService
    ReliefManagementServer --> HtmlRenderer
    ReliefManagementService --> ReliefRequestMaxHeap
    ReliefManagementService --> DistributionHistory
    ReliefManagementService --> ReliefInventory
    ReliefManagementService --> DataStore
    ReliefManagementService ..> LinearSearch
    ReliefManagementService ..> MergeSort
    ReliefRequestMaxHeap o-- ReliefRequest
    ReliefRequest *-- AffectedArea
    DistributionHistory o-- DistributionRecord
    ReliefInventory o-- SupplyItem
```

| Class | Role |
|---|---|
| `Main` | Application bootstrap (`data/` & `public/` resolution, port startup) |
| `ReliefManagementServer` | Embedded `HttpServer` (`127.0.0.1:8080`), routing, `ParamMap`, `POST/Redirect/GET`, safe URL decoding |
| `ReliefManagementService` | Synchronized business logic, validation, demo loader, atomic processing |
| `HtmlRenderer` | Escaped UTF-8 bilingual HTML5 views & native CSS charts |
| `DataStore` | UTF-8 Base64 `.dat` persistence and corrupt-line recovery |
| `AffectedArea`, `ReliefRequest`, `SupplyItem`, `DistributionRecord` | Core Bangladesh domain models |
| `ReliefRequestMaxHeap`, `DistributionHistory`, `ReliefInventory` | 3 mandatory custom data structures |
| `LinearSearch`, `MergeSort` | 2 mandatory algorithms |
| `DsaTests` | 30-case standalone test runner |

---

## 22. Complexity Analysis
- Heap `insert` / `removeMax`: `O(log n)` | `peekMax`: `O(1)` | `getPriorityOrderedRequests`: `O(n log n)`
- Linked List `append`: `O(1)` | `toArray` traversal: `O(n)`
- Inventory `addSupply` array write: `O(1)` (with `O(n)` duplicate scan) | `searchSupply` / `updateStock` / `deductStock` / `lowStockCheck`: `O(n)`
- `LinearSearch`: `O(n)` time, `O(n)` space
- `MergeSort`: `O(n log n)` worst-case time, `O(n)` space

Detailed proofs and tables appear in [COMPLEXITY_ANALYSIS.md](COMPLEXITY_ANALYSIS.md).

---

## 23. Complete Workflow
1. Add relief supplies in **Inventory** (`/inventory`, via the **+ Add Supply** modal) or click **Load Bangladesh Demo Data** on the Dashboard/Settings.
2. Register an **Affected Area & Initial Request** (`/areas`, via the 5-section **+ Register Area** modal) or submit an **+ Additional Request** for an existing `AREA-XXX`.
3. Inspect priority order and select any row in **Relief Requests** (`/requests`) to view full administrative and justification details in the sticky Request Detail panel.
4. Review the heap root in **Distribution Management** (`/distributions`), verify available vs. requested stock, click **Process Next Request**, confirm the destination in the **Confirm Distribution Dispatch** modal, and execute.
   - If sufficient: stock deducts, `DistributionRecord` appends to `DistributionHistory`, `.dat` files save.
   - If insufficient: no deduction occurs, request returns to heap with original `arrivalSequence`, and an inline replenishment control appears.
5. Analyze records via **Search & Tracking** (`/search`), **Distribution History** (`/history`) and **Reports & Analytics** (`/reports`) with Java **Merge Sort**, and switch languages using the **EN | বাংলা** toggle in the header.

---

## 24. Testing Strategy
Verification combines:
- **30 Automated Unit & Integration Tests (`DsaTests.java`)** covering normal, empty, boundary, duplicate, invalid input, shortage reinsertion, corrupt persistence recovery, demo idempotency, and restart restoration.
- **Live Browser & End-to-End HTTP Verification** testing every route, form submission, bilingual toggle, mobile responsiveness, and persistence across server restart.

---

## 25. Actual Test Outcomes
- **Automated Suite (`run-tests.bat` / `DsaTests.java`):** **30 / 30 PASSED, 0 FAILED** (compiled cleanly under JDK `javac 27.0.1.1` after the final source edit). See [TEST_CASES.md](TEST_CASES.md) for the full 30-row unit/integration matrix and live QA matrix.
- **Live HTTP End-to-End Verification (`127.0.0.1:8080`):**
  - Verified all 10 GET routes (`/`, `/areas`, `/events`, `/requests`, `/inventory`, `/distributions`, `/history`, `/search`, `/reports`, `/settings`) and static assets (`/public/styles.css`, `/public/app.js`) returned `HTTP 200` after the UI redesign and visual quality audit.
  - Verified empty-state handling (`0` pending requests; safe rejection on `process-next` when heap is empty).
  - Loaded Bangladesh demo data idempotently (`4` scenarios, `12` supplies, `3` completed distributions, `12` pending requests `REQ-0004`–`REQ-0015`).
  - Registered `AREA-005` (`Lama Hill Cluster`, `Bandarban`, `Chattogram`, `Landslide`), added `REQ-0016`–`REQ-0019`, and verified exact Binary Max-Heap priority + FIFO arrival ordering.
  - Added 4 supplies (`SUP-013`–`SUP-016`), executed `LinearSearch` by Area ID (`AREA-005`) and case-insensitive Area Name (`lama hill`), processed `REQ-0004` (`DIST-0004`, exact deduction `2500 -> 2100 litres`), verified insufficient-stock handling on `REQ-0006` (`Exact shortage: 85 rolls`, `0` partial deduction, `REQ-0006` preserved at `1 (ROOT)`), replenished `+100` rolls, retried to `DIST-0007` (`15 rolls` remaining), and verified `MergeSort` ascending (`4100 < 6200 < 9400 < 14800`) and descending (`14800 > 9400 > 6200 > 4100`).
  - Verified English / বাংলা switching (including localized Bangla validation errors), negative/duplicate/zero/malformed-integer/malformed-query (`%ZZ`) rejections, and distinct-PID server stop & restart restoration (`PID 16984` stopped -> port `8080` unreserved -> `PID 16808` restored state).
- **Verification Limitation:** Automated headless browser inspection (`chrome_devtools` MCP tools) was unavailable in the build environment; interactive desktop rendering was verified manually by capturing the 6 local browser screenshots listed in Section 26, while mobile drawer interaction and Disaster Events / Inventory / Reports screenshot captures remain for manual visual check if desired.

---

## 26. Screenshots of the Running Application
Genuine browser screenshots of the redesigned application running on `http://localhost:8080` with fictional Bangladesh demo data loaded are archived in `deliverables/assets/screenshots/` (copied from `docs/1.png`–`docs/6.png`):
- **Dashboard (`/`):** [01-dashboard.png](../deliverables/assets/screenshots/01-dashboard.png) (`docs/1.png`)
- **Affected Areas (`/areas`):** [02-affected-areas.png](../deliverables/assets/screenshots/02-affected-areas.png) (`docs/2.png`)
- **Relief Request Management (`/requests`):** [03-relief-requests.png](../deliverables/assets/screenshots/03-relief-requests.png) (`docs/3.png`)
- **Distribution Management (`/distributions`):** [04-distribution-management.png](../deliverables/assets/screenshots/04-distribution-management.png) (`docs/4.png`)
- **Distribution History — Merge Sort Descending (`/history` / `/distributions`):** [05-distribution-history-mergesort.png](../deliverables/assets/screenshots/05-distribution-history-mergesort.png) (`docs/5.png`)
- **Search & Tracking — Linear Search (`/search?q=AREA-004`):** [06-search-tracking.png](../deliverables/assets/screenshots/06-search-tracking.png) (`docs/6.png`)

---

## 27. Limitations
1. Single-user local simulation without login roles or multi-node concurrency across separate servers.
2. Flat-file persistence (`data/*.dat`) reloads entire structures into memory on startup.
3. Fixed inventory array ceiling of `100` distinct supply items (configurable only in code).
4. `O(n)` inventory and area searching without hash indexing (by academic constraint).
5. Manual warning entries only; no automated external API polling of BMD/FFWC/DDM.

---

## 28. Future Improvements
- Role-based authentication for DDMC/UZDMC/UDMC operators.
- Configurable multi-depot inventory transfers.
- Printable PDF/CSV relief dispatch vouchers.
- Authorized read-only integration with official disaster alert feeds where publicly licensed.

---

## 29. Conclusion
ReliefLink Bangladesh demonstrates that core Data Structures and Algorithms—Binary Max-Heap, Singly Linked List, Fixed-Capacity Array, Linear Search, and Merge Sort—can power a complete, reliable, bilingual web application without external frameworks or built-in collection libraries.

---

## 30. References
1. Department of Disaster Management (DDM), Government of Bangladesh: https://ddm.gov.bd/
2. DDM AWARE Disaster Information Platform: https://aware.ddm.gov.bd/
3. Flood Forecasting and Warning Centre (FFWC), BWDB: https://ffwc.gov.bd/
4. Bangladesh Red Crescent Society — Cyclone Preparedness Programme (CPP): https://bdrcs.org/cyclone-preparedness-programm-cpp/
5. Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. *Introduction to Algorithms* (4th ed.). MIT Press.
6. Oracle Java 21+ Standard Library Documentation (`com.sun.net.httpserver.HttpServer`).
