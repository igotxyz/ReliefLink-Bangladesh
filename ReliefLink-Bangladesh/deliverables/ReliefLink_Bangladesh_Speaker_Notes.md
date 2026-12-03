# ReliefLink Bangladesh — Presentation Speaker Notes
**Course:** BIC2214 – Data Structures & Algorithms  
**Target Duration:** ~11 minutes (10–12 minute university defense window across 16 slides)  
**Presenters:**  
- **Student 1:** MD Aminur Rahman Eusha (ID: `1702400154`)  
- **Student 2:** Marwan (ID: `1702300103`)  

> **Placeholder Note:** During Slide 1 introduction, state your actual institution, department, instructor name, and presentation date matching what you enter into `[INSTITUTION NAME]`, `[DEPARTMENT NAME]`, `[INSTRUCTOR NAME]`, and `[DATE]` on the cover page and Slide 1.

---

## Pacing Overview

| Slides | Section | Presenter | Target Time |
|---|---|---|---:|
| 1 | Title & Team Introduction | Joint (Eusha opens, Marwan co-introduces) | 0:30 |
| 2–3 | Bangladesh Context & Problem Statement | Student 1 (MD Aminur Rahman Eusha) | 1:20 |
| 4 | Objectives & Scope | Joint (Eusha: Objectives/In-Scope, Marwan: Boundaries) | 0:40 |
| 5 | Domain Design (Bangladesh Administrative Hierarchy) | Student 1 (MD Aminur Rahman Eusha) | 0:45 |
| 6–7 | System Architecture & Three Data Structures Overview | Joint (Marwan: Architecture, Eusha: Structure Overview) | 1:15 |
| 8 | Data Structure 1 — Binary Max-Heap Priority Queue | Student 1 (MD Aminur Rahman Eusha) | 1:00 |
| 9 | Data Structures 2 & 3 — Linked List & Inventory Array | Student 2 (Marwan) | 1:00 |
| 10 | Algorithms — Linear Search & Stable Merge Sort | Joint (Eusha: Linear Search, Marwan: Merge Sort) | 1:00 |
| 11 | Operations Workflow — Atomic Dispatch & Rollback | Student 1 (MD Aminur Rahman Eusha) | 0:45 |
| 12–13 | Live Interface Screenshots & QA Verification | Joint (Eusha: UI Walkthrough, Marwan: QA & Tests) | 1:15 |
| 14–15 | Complexity Analysis, Limitations & Future Scope | Student 2 (Marwan) | 1:00 |
| 16 | Team Contribution & Conclusion | Joint (Marwan: Team Summary, Eusha: Closing) | 0:40 |
| **Total** | **16 Slides** | **Balanced ~5.5 min / student** | **11:00** |

---

## Slide 1 — ReliefLink Bangladesh (Title Slide)
- **Slide Title:** ReliefLink Bangladesh — Bangladesh Disaster Relief Request & Distribution Management System
- **Presenter:** Joint — MD Aminur Rahman Eusha (`1702400154`) & Marwan (`1702300103`)
- **Timing:** `0:00 – 0:30` (30 sec)

### Suggested Speaking Script
> **Eusha:** "Assalamu Alaikum and good morning to our respected lecturer. Today, my teammate Marwan and I are presenting **ReliefLink Bangladesh**, our BIC2214 Data Structures and Algorithms project. It is a disaster relief request, priority dispatch, and supply inventory system tailored specifically for Bangladesh's hazard profile and administrative structure."
>
> **Marwan:** "Everything runs in pure Java 21+ using zero external libraries or collection shortcuts. We implemented our core Max-Heap, Singly Linked List, Inventory Array, Linear Search, and Merge Sort manually from scratch."

### Important Technical Explanation
- Clarify up front that the application is a **pure academic simulation** written solely with Java SE classes (`com.sun.net.httpserver.HttpServer`, standard arrays, `java.io`), using fictional demonstration data labeled clearly throughout the UI.
- Highlight the strict rule followed across the codebase: no `ArrayList`, `LinkedList`, `PriorityQueue`, `HashMap`, `Arrays.sort()`, or `Collections.sort()`.

### Possible Lecturer Follow-Up Question
- **Q:** *Why build a full web server instead of a console menu for a second-year DSA course?*
- **A:** Using Java's built-in `HttpServer` let us demonstrate how core data structures drive real multi-screen workflows—registering areas, queueing urgent requests, inspecting heap order, preventing stock shortages, and sorting history tables—while keeping 100% manual DSA logic on the backend.

---

## Slide 2 — Multi-Hazard Disaster Response Across Distinct Regions
- **Slide Title:** Bangladesh Context — Multi-Hazard Disaster Response Across Distinct Regions
- **Presenter:** Student 1 — MD Aminur Rahman Eusha (`1702400154`)
- **Timing:** `0:30 – 1:10` (40 sec)

### Suggested Speaking Script
> "To make this domain-authentic rather than a generic app with Bangladeshi labels, we grounded the model in six distinct regional hazard realities across Bangladesh. In the coastal southwest—like Shyamnagar in Satkhira—cyclones and storm surges contaminate freshwater, creating immediate demand for drinking water, tarpaulins, and hygiene kits. In northeastern haor basins such as Sunamganj, flash floods isolate villages suddenly and cut off road access. Along major river chars in Sirajganj, rapid riverbank erosion destroys homes, while northwestern Rajshahi faces severe drought and heatwaves requiring ORS. Our system models 12 explicit Bangladesh hazard categories instead of generic events."

### Important Technical Explanation
- **Demo locations reflected in seed data:** `Shyamnagar (Satkhira)`, `Tahirpur (Sunamganj)`, `Chauhali (Sirajganj)`, and `Godagari (Rajshahi)`.
- **12 Bangladesh disaster categories (`HtmlRenderer.java`):** Cyclone, Storm Surge, Monsoon Flood, Riverine Flood, Flash Flood, Riverbank Erosion, Landslide, Drought, Extreme Heat, Lightning, Earthquake, and Other Severe Weather Event.
- **Emergency helplines included in reference panel:** `999`, `1090`, `16163`, and `16263`, alongside references to DDM, AWARE, FFWC, and the Bangladesh Red Crescent Society.

### Possible Lecturer Follow-Up Question
- **Q:** *Are the disaster events or population figures pulled from live BMD or FFWC feeds?*
- **A:** No, sir/ma'am. All sample incidents (`AREA-001` through `AREA-004`) are clearly marked fictional demonstration data for offline classroom and viva testing; no external network calls are made.

---

## Slide 3 — Core Coordination & Data-Structure Challenges
- **Slide Title:** Problem Statement — Core Coordination & Data-Structure Challenges
- **Presenter:** Student 1 — MD Aminur Rahman Eusha (`1702400154`)
- **Timing:** `1:10 – 1:50` (40 sec)

### Suggested Speaking Script
> "Disaster relief operations break down quickly when tracked on flat spreadsheets or ordinary first-come-first-served lists. Specifically, our software addresses four concrete problems shown here. First, **Priority Inversion**: a standard queue lets an earlier Low-urgency request delay a life-saving Critical request. Second, **Tie-Breaking Fairness**: when two areas both submit Critical requests, the earlier submission must still go first so no community starves. Third, **Unsafe Stock Deduction**: dispatching without an atomic stock check causes partial or negative balances. And fourth, **Fragmented Reporting**: coordinators need reliable search by Area ID or Name and stable sorting by affected population."

### Important Technical Explanation
- Notice how each operational problem maps directly to a formal DSA requirement:
  1. Priority Inversion -> **Binary Max-Heap** (`Urgency 5 -> 1`).
  2. Tie-Breaking Fairness -> Monotonic `arrivalSequence` (`long`) comparator tie-breaker.
  3. Unsafe Stock Deduction -> Single `synchronized` `processNextRequest()` check-before-mutate pattern.
  4. Fragmented Reporting -> **Linear Search** + **Stable Merge Sort**.

### Possible Lecturer Follow-Up Question
- **Q:** *Why not just sort the array every time a new request arrives?*
- **A:** Re-sorting an array on every insertion or dispatch costs $O(n \log n)$ per operation, whereas maintaining a Binary Max-Heap supports insertion and root extraction in $O(\log n)$ time and $O(1)$ peek of the next dispatch target.

---

## Slide 4 — Zero-Dependency Java Architecture with Strict DSA Constraints
- **Slide Title:** Objectives & Scope — Zero-Dependency Java Architecture with Strict DSA Constraints
- **Presenter:** Joint — Eusha (Objectives & In-Scope) & Marwan (Out-of-Scope Boundary)
- **Timing:** `1:50 – 2:30` (40 sec)

### Suggested Speaking Script
> **Eusha:** "Our objectives were clear: build every required data structure and algorithm manually from Java primitives and arrays, support full administrative registration and EN/বাংলা bilingual display, and guarantee atomic dispatch with safe shortage recovery on a zero-dependency local web server."
>
> **Marwan:** "We also set honest academic boundaries. This application does not include user authentication, external SQL databases, live meteorological feeds, or GIS routing. Keeping that scope tight allowed us to verify every single heap swap, linked-list pointer, and file write deterministically."

### Important Technical Explanation
- **In-scope deliverables verified in code:** `ReliefManagementServer` (`HttpServer`) on `127.0.0.1:8080` (`10` GET routes + `10` POST handlers), `synchronized` service methods, UTF-8 Base64 `.dat` persistence via `.tmp` atomic replacement, and `30` JUnit-free pure Java automated tests in `DsaTests.java`.
- **Constraint compliance:** Zero third-party JARs, zero Maven/Gradle dependencies, zero prohibited `java.util` collections.

### Possible Lecturer Follow-Up Question
- **Q:** *Why use Base64 `.dat` flat-file storage instead of SQLite or MySQL?*
- **A:** External JDBC drivers would violate our zero-dependency pure-Java build constraint and shift data persistence away from reconstructing our three custom DSA structures directly in memory.

---

## Slide 5 — Bangladesh Administrative Hierarchy & Incident Modelling
- **Slide Title:** Domain Design — Bangladesh Administrative Hierarchy & Incident Modelling
- **Presenter:** Student 1 — MD Aminur Rahman Eusha (`1702400154`)
- **Timing:** `2:30 – 3:15` (45 sec)

### Suggested Speaking Script
> "This slide shows how we modeled Bangladesh's disaster governance hierarchy in `AffectedArea.java`. Every registered location captures Division, District (`DDMC`), Upazila (`UZDMC`), then the local tier—Union Parishad, Pourashava, or City Corporation Ward (`UDMC`, `PDMC`, `CCDMC`)—down to the specific locality type such as village, char, haor, hill, or coastal belt. Notice that disaster category, damage level 1 to 5, and urgency level 1 to 5 are chosen manually by the coordinator; the software never guesses urgency automatically."

### Important Technical Explanation
- **Why embedded `AffectedArea` instead of a 4th registry array:** To stay strictly within the **three permitted application-level data structures**, `AffectedArea` objects are stored directly inside each `ReliefRequest` and snapshotted inside each `DistributionRecord` rather than maintaining a separate global area list or map.
- Active affected areas displayed in the UI are reconstructed across pending requests and completed distributions inside `ReliefManagementService`.

### Possible Lecturer Follow-Up Question
- **Q:** *How is an affected area tracked if there is no fourth `AreaRegistry` or `Area[]` data structure?*
- **A:** Because of the strict three-structure rule, an area is always registered alongside its initial relief request inside `ReliefManagementService.registerAreaAndInitialRequest()`, embedding the `AffectedArea` inside that `ReliefRequest` in `ReliefRequestMaxHeap`. When a request is dispatched, `DistributionRecord` preserves a copy of all area fields in `DistributionHistory`, and `LinearSearch.findAreaById()` scans both structures to locate existing areas for follow-up requests.

---

## Slide 6 — Server-Rendered Java Architecture (Zero External Dependencies)
- **Slide Title:** Architecture — Server-Rendered Java Architecture (Zero External Dependencies)
- **Presenter:** Joint — Marwan (Server & Layers) & Eusha (PRG, Escaping & Persistence)
- **Timing:** `3:15 – 3:55` (40 sec)

### Suggested Speaking Script
> **Marwan:** "Architecturally, ReliefLink Bangladesh follows a clean four-layer design inside pure Java. Browser requests from HTML5, CSS3, and vanilla JavaScript arrive at `ReliefManagementServer` on `127.0.0.1:8080`, which dispatches `10` GET routes and `10` POST actions into `ReliefManagementService`, protected by `synchronized` concurrency locks."
>
> **Eusha:** "All form submissions use the **Post/Redirect/Get** (`303 See Other`) pattern so browser refreshes never accidentally resubmit a dispatch, and `HtmlRenderer` escapes all dynamic strings against XSS. Underneath, `DataStore` serializes our exact three data structures into Base64 UTF-8 files using an atomic `.tmp` swap on every mutation."

### Important Technical Explanation
- **Core classes:** `Main.java` (bootstrap), `ReliefManagementServer.java` (routing, static `/public/*` serving & query parsing), `HtmlRenderer.java` (server-side HTML assembly & escaping), `ReliefManagementService.java` (synchronized state mutations), `DataStore.java` (Base64 serialization + atomic `.tmp` move).
- **Concurrency safety:** Every state mutation or consistent snapshot read is `synchronized` on the service instance.

### Possible Lecturer Follow-Up Question
- **Q:** *What happens if the user presses browser Refresh right after dispatching a relief request?*
- **A:** Because every `POST` action responds with HTTP `303 See Other` redirecting to a `GET` route, refreshing only reloads the `GET` view rather than calling `processNextRequest()` a second time.

---

## Slide 7 — Three Custom Persistent Structures & Design Justifications
- **Slide Title:** Data Structures — Three Custom Persistent Structures & Design Justifications
- **Presenter:** Student 1 — MD Aminur Rahman Eusha (`1702400154`)
- **Timing:** `3:55 – 4:30` (35 sec)

### Suggested Speaking Script
> "At the heart of the project are our three mandatory application-level data structures—no more, no less. First, `ReliefRequestMaxHeap`, backed by a manually resized `ReliefRequest[]` array, manages pending dispatch urgency. Second, `DistributionHistory`, a manual singly linked list with `head` and `tail` pointers, acts as our append-only ledger of completed distributions. Third, `ReliefInventory`, backed by a fixed-size `SupplyItem[100]` array, tracks Bangladeshi relief units like kilograms of rice, liters of drinking water, ORS sachets, and tarpaulins."

### Important Technical Explanation
- **Explicit compliance audit summary:**
  - `ReliefRequestMaxHeap`: manual `ReliefRequest[]` backing (initial capacity 16, doubles via manual copy on overflow—never `Arrays.copyOf` or `ArrayList`).
  - `DistributionHistory`: manual `Node(data, next)` with `head`, `tail`, `size`.
  - `ReliefInventory`: fixed `SupplyItem[100]` array preventing duplicates and negative quantities.
- Notice why three distinct structures are used instead of forcing everything into arrays: each structure matches the dominant access pattern of its lifecycle phase (priority extraction -> chronological append -> bounded item lookup).

### Possible Lecturer Follow-Up Question
- **Q:** *Wait—you mentioned temporary working arrays in the service layer. Don't those count as a fourth data structure?*
- **A:** No, those are short-lived local method buffers used strictly to build HTML tables or pass snapshots to `MergeSort` and `LinearSearch` without mutating the persistent Max-Heap or Linked List. Only the three required structures persist application state.

---

## Slide 8 — Binary Max-Heap Priority Queue (`ReliefRequestMaxHeap`)
- **Slide Title:** Data Structure 1 — Binary Max-Heap Priority Queue (`ReliefRequestMaxHeap`)
- **Presenter:** Student 1 — MD Aminur Rahman Eusha (`1702400154`)
- **Timing:** `4:30 – 5:30` (60 sec)

### Suggested Speaking Script
> "Let's look closely at our Binary Max-Heap implementation in `ReliefRequestMaxHeap.java`. We store the complete binary tree inside a 0-indexed `ReliefRequest[]` array. As shown in the tree diagram, parent and child positions use pure index arithmetic: `left = 2i + 1`, `right = 2i + 2`, and `parent = (i - 1) / 2`."
>
> "Whenever a new request arrives, `insert()` places it at index `size` and runs `heapifyUp()`, swapping upward whenever `hasHigherPriority(child, parent)` returns true. Crucially, notice our two-level comparator rule: first, higher `urgencyLevel` (`5` down to `1`) wins; if two requests have equal urgency—for example both `REQ-0001` and `REQ-0002` at Urgency `4`—the smaller `arrivalSequence` wins, guaranteeing strict FIFO fairness among equals. During dispatch, `removeMax()` pops index `0` in $O(1)$ peek + $O(\log n)$ `heapifyDown()`. And if the array fills up, it resizes manually via a `for` loop doubling capacity."

### Important Technical Explanation
- **Exact array formulas (0-based):**
  - `parent(i) = (i - 1) / 2`
  - `left(i) = 2 * i + 1`
  - `right(i) = 2 * i + 2`
- **Priority inversion check:** Why a Max-Heap array (`REQ-0004` at index `[0]`) isn't sorted linearly at indices `[1..n-1]`: a binary heap only guarantees the **heap-order property** (`parent >= children`), not full sorted order across siblings. That's why displaying the full ordered queue in the UI clones the heap into a temporary copy and repeatedly calls `removeMax()`.

### Possible Lecturer Follow-Up Question
- **Q:** *If two requests both have Urgency 5 and one fails due to low stock and gets re-inserted, why doesn't it lose its place behind a newer Urgency 5 request?*
- **A:** Because `ReliefManagementService.processNextRequest()` reinserts the exact `ReliefRequest` object via `pendingHeap.insert(req)`, preserving its original `urgencyLevel` and monotonic `arrivalSequence` (`long`). Since `hasHigherPriority()` breaks ties by smaller `arrivalSequence`, the restored request keeps its exact FIFO priority ahead of later requests of the same urgency!

---

## Slide 9 — Singly Linked List History & Fixed-Capacity Inventory Array
- **Slide Title:** Data Structures 2 & 3 — Singly Linked List History & Fixed-Capacity Inventory Array
- **Presenter:** Student 2 — Marwan (`1702300103`)
- **Timing:** `5:30 – 6:30` (60 sec)

### Suggested Speaking Script
> "Next, let's examine the second and third core data structures. For completed distributions, `DistributionHistory` implements a manual Singly Linked List containing `Node` objects linked via `next` pointers. Unlike a textbook tail-less list that takes $O(n)$ just to walk to the end before inserting, we maintain both `head` and `tail` pointers explicitly. When a relief batch completes, `append()` allocates a single node and attaches it via `tail.next` in strictly constant $O(1)$ time, keeping every distribution in chronological order (`DIST-0001` -> `DIST-0002` -> `DIST-0003` -> `null`)."
>
> "On the right is `ReliefInventory`, backed by a fixed `SupplyItem[100]` array. We chose a fixed-capacity array because disaster warehouses manage a bounded set of essential item SKUs—around 10 to 20 active categories like clean water, rice, dry food, purification tablets, and tarpaulins. It enforces strict capacity limits, blocks duplicate Item IDs or Supply Types, flags low stock when quantity drops below the configured threshold, and safely guards against negative stock."

### Important Technical Explanation
- **Head + Tail Edge Case:** When the list is empty (`head == null`), `append()` sets both `head = newNode` and `tail = newNode`; for non-empty lists, `tail.next = newNode; tail = newNode`.
- **Non-destructive Reads:** `DistributionHistory.toArray()` traverses from `head` to `null`, copying `DistributionRecord` references into a freshly allocated `DistributionRecord[size]` array so downstream sorting (`MergeSort`) never corrupts linked-list pointers.
- **Inventory Guardrails:** `searchSupply()` scans `0..size - 1`; `deductStock()` verifies `item.getAvailableQuantity() >= quantity` before changing any number.

### Possible Lecturer Follow-Up Question
- **Q:** *Why use a Singly Linked List for distribution history instead of another dynamic array?*
- **A:** Distribution history behaves as an unbounded append-only audit ledger where records are only added at the end and never popped from the middle. A Singly Linked List with a `tail` pointer gives guaranteed $O(1)$ worst-case append without ever needing periodic $O(n)$ array resizing copies.

---

## Slide 10 — Linear Search ($O(n)$) & Stable Merge Sort ($O(n \log n)$)
- **Slide Title:** Algorithms — Linear Search ($O(n)$) & Stable Merge Sort ($O(n \log n)$)
- **Presenter:** Joint — Eusha (Linear Search) & Marwan (Merge Sort)
- **Timing:** `6:30 – 7:30` (60 sec)

### Suggested Speaking Script
> **Eusha:** "Our first required algorithm is manual **Linear Search** in `LinearSearch.java`. Because coordinators search across both pending heap requests and completed linked-list records by Area ID, Area Name substring, or Request ID—and those structures are organized by urgency and time rather than alphabetical area keys—Linear Search sequentially inspects `heap.toArray()` and `history.toArray()`. To stay clear of dynamic `ArrayList` collections, we use a clean **two-pass allocation**: Pass 1 counts matches, allocates exact-sized result arrays, and Pass 2 fills them."
>
> **Marwan:** "Our second required algorithm is manual **Merge Sort** in `MergeSort.java`, used on the Distribution History page to sort completed records by affected population—ascending or descending. We recursively split the extracted `DistributionRecord[]` snapshot around `mid = left + (right - left) / 2`, sort both halves, and merge using a `temp[]` buffer. Notice the tie-breaking operator: `<=` for ascending and `>=` for descending picks the left element first on ties, making our Merge Sort mathematically **stable**, so communities with equal populations keep their original chronological dispatch order."

### Important Technical Explanation
- **Linear Search modes:** Case-insensitive exact match for `Area ID` (`AREA-001`) and `Request ID` (`REQ-0004`); case-insensitive substring containment for `Area Name` (`Shyamnagar`, `Gabura`, etc.).
- **Why Merge Sort over QuickSort:**
  - Guaranteed $O(n \log n)$ worst-case time (never degrades to $O(n^2)$ on already-sorted chronological populations).
  - Natural stability via left-preference (`<=` / `>=`), which in-place QuickSort lacks without extra keys.

### Possible Lecturer Follow-Up Question
- **Q:** *Why didn't you implement Binary Search for Area ID lookup?*
- **A:** BIC2214 required manual **Linear Search** specifically so searches work directly across unsorted heap snapshots and chronological linked-list snapshots without sorting the underlying data on every write. If sorted indices were maintained separately, Binary Search would reduce search to $O(\log n)$, which we note as a future improvement.

---

## Slide 11 — Atomic Distribution Processing & Shortage Recovery
- **Slide Title:** Operations Workflow — Atomic Distribution Processing & Shortage Recovery
- **Presenter:** Student 1 — MD Aminur Rahman Eusha (`1702400154`)
- **Timing:** `7:30 – 8:15` (45 sec)

### Suggested Speaking Script
> "Slide 11 ties all three data structures together into one safety-critical workflow: processing the next relief dispatch. After registering an area and inserting requests via `heapifyUp()`, the Distribution Desk calls `peekMax()` to preview the exact root request (`REQ-0004` here) and calculate `expectedRemaining` before clicking Dispatch."
>
> "Inside `synchronized processNextRequest()`, two strict paths exist. Under **Path A (Sufficient Stock)**, `deductStock()` subtracts the exact requested quantity, increments the next `DIST-XXXX` ID, appends the record to `DistributionHistory` in $O(1)$, removes the root from the heap in $O(\log n)$, and persists to disk. Under **Path B (Insufficient Stock)**, **zero stock is deducted**, **zero history records are written**, and the popped request is reinserted via `pendingHeap.insert(req)`—preserving both its original `urgencyLevel` and `arrivalSequence`—until warehouse stock is replenished."

### Important Technical Explanation
- Walk briefly through how atomicity works in Java without database transactions: locking the service via `synchronized`, peeking/removing safely, validating `inventory.checkAvailability(req.getSupplyId(), req.getRequestedQuantity())` **before** mutating stock or appending history, and reinserting `req` cleanly on shortage.
- Reference actual live test flow: attempting to dispatch a large Tarpaulin or Water request when stock is short displays an inline shortage warning while leaving inventory unchanged and keeping the request at the heap root.

### Possible Lecturer Follow-Up Question
- **Q:** *If `removeMax()` removes the item first and then fails the stock check, could a crash between removal and restoration lose the request?*
- **A:** Great observation—because `processNextRequest()` checks stock availability and executes validation before calling `save()` to `.dat`, or restores immediately in memory inside the same `synchronized` block before writing disk state, partial state never reaches `DataStore`. Even better, peeking before `removeMax()` (or restoring before persist) prevents partial `.dat` states entirely.

---

## Slide 12 — Application Demonstration (Genuine Screenshots with Demo Data)
- **Slide Title:** Live Interface — Application Demonstration (Genuine Screenshots with Demo Data)
- **Presenter:** Joint — Eusha (Top Row: Dashboard, Areas, Requests) & Marwan (Bottom Row: Dispatch, History, Search)
- **Timing:** `8:15 – 8:55` (40 sec)

### Suggested Speaking Script
> **Eusha:** "Here are six genuine screenshots captured directly from our running Java application loaded with Bangladesh demo data. Top-left shows the Dashboard with 4 active areas, 12 pending heap requests, 3 completed distributions, and low-stock alerts. Next is the Affected Areas hierarchy view showing Shyamnagar, Tahirpur, Chauhali, and Godagari, followed by the Relief Requests view where the table extracts the Max-Heap in exact priority order alongside the detail inspector."
>
> **Marwan:** "Bottom-left shows the Distribution Desk highlighting the root request `REQ-0004` (`Urgency 5`) ready for atomic dispatch. In the center is Distribution History sorted descending by affected population using our manual Merge Sort (`14,800 -> 9,400 -> 6,200`). And bottom-right shows Search & Tracking running two-pass Linear Search for `AREA-004`, returning matching pending and completed records."

### Important Technical Explanation
- Emphasize that every screenshot is **authentic output from `http://127.0.0.1:8080`**, not a Figma mockup or static template, complete with the enterprise minimalist UI (`#F7F8FA` / `#FFFFFF` / `#477C78`) and bilingual EN / বাংলা support.

### Possible Lecturer Follow-Up Question
- **Q:** *Can we see this running live right now and watch `URGENCY 5` jump ahead of `URGENCY 2`?*
- **A:** "Yes! During Q&A we can run `run.bat` and demonstrate inserting a Critical request, triggering an insufficient-stock block, replenishing stock, dispatching, and sorting the updated linked-list history live in the browser."

---

## Slide 13 — Testing & Quality Assurance (`30 / 30` Automated Tests Passed)
- **Slide Title:** Verification — Testing & Quality Assurance (`30 / 30` Automated Tests Passed)
- **Presenter:** Student 2 — Marwan (`1702300103`)
- **Timing:** `8:55 – 9:30` (35 sec)

### Suggested Speaking Script
> "We verified correctness both programmatically and interactively. On the left, our pure-Java automated test suite `DsaTests.java`—compiled with `javac`—executes `30` targeted unit and integration assertions and achieves `30 / 30` passes with zero failures. It covers edge cases like empty-heap removal, heap array resizing, equal-urgency FIFO tie-breaking, linked-list `tail` tracking, `SupplyItem[100]` capacity overflow, Merge Sort tie stability, insufficient-stock rollback, and full Base64 `.dat` reload across server restarts. On the right, all `10` HTTP routes returned HTTP `200` in live browser QA, and a full kill-and-restart verification confirmed complete state recovery from disk."

### Important Technical Explanation
- Verified facts from `docs/TEST_CASES.md`:
  - `DsaTests.java`: `30 / 30 PASS`, zero external JUnit dependency.
  - `10 / 10` GET routes returned `HTTP 200`, POST redirects validated (`303 See Other`).
  - Process restart test (`PID 16984 -> stopped -> PID 16808`) confirmed zero data loss across `.dat` reload.

### Possible Lecturer Follow-Up Question
- **Q:** *How did you verify that Merge Sort actually preserves relative order when two communities have identical affected populations?*
- **A:** We wrote dedicated unit tests in `DsaTests.java` inserting `DistributionRecord` nodes with equal `affectedPopulation` values (distinct IDs like `DIST-A` before `DIST-B`), running both `ASC` and `DESC` `MergeSort`, and asserting `DIST-A` always stays before `DIST-B` in both directions.

---

## Slide 14 — Actual Time and Space Complexity of Implemented Structures
- **Slide Title:** Complexity Analysis — Actual Time and Space Complexity of Implemented Structures
- **Presenter:** Student 2 — Marwan (`1702300103`)
- **Timing:** `9:30 – 10:05` (35 sec)

### Suggested Speaking Script
> "Slide 14 summarizes the exact asymptotic time and space complexity verified against our actual Java methods. Max-Heap `insert()` and `removeMax()` run in $O(\log n)$ time (`heapifyUp` / `heapifyDown`), while `peekMax()` is $O(1)$. Our `tail`-backed Singly Linked List achieves $O(1)$ chronological `append()`, and `SupplyItem[100]` scans at worst $O(100)$—constant bounded $O(1)$ capacity. Both `LinearSearch` and `toArray()` snapshot conversions run in $O(n)$, and `MergeSort` guarantees $O(n \log n)$ time with $O(n)$ auxiliary space."
>
> "One nuance we intentionally highlight: rendering the sorted queue table on `/requests` clones the heap and pops `n` items, which takes $O(n \log n)$ purely for UI display without disturbing the $O(\log n)$ heap operations."

### Important Technical Explanation
- Highlight the distinction between **structure operations** ($O(\log n)$ / $O(1)$) and **view-layer snapshot rendering** ($O(n \log n)$ display copy for `/requests` or `MergeSort`).
- Emphasize worst-case vs. amortized (`insert()` is $O(\log n)$ amortized due to occasional $O(n)$ capacity doubling).

### Possible Lecturer Follow-Up Question
- **Q:** *Why is `LinearSearch` listed as $O(n)$ instead of $O(m + h)$?*
- **A:** Because $n = n_{\text{heap}} + n_{\text{history}}$ represents the total count of active + historical records scanned sequentially across both snapshots; whether expressed as $O(p + h)$ or $O(n)$, growth is strictly linear in total record count.

---

## Slide 15 — Current Limitations & Potential Future Improvements
- **Slide Title:** Outlook — Current Limitations & Potential Future Improvements
- **Presenter:** Student 2 — Marwan (`1702300103`)
- **Timing:** `10:05 – 10:30` (25 sec)

### Suggested Speaking Script
> "Every honest engineering submission documents its current limits clearly. Today, ReliefLink Bangladesh is a single-node simulation without authentication roles, relies on flat `.dat` file serialization rather than an ACID relational database, uses $O(n)$ Linear Search rather than indexed lookup, and models a fixed 100-SKU inventory array with local demo data only. In future versions beyond BIC2214, those cleanly translate into role-based access for DDM/UZDMC officials, SQL persistence, binary search or hash-indexed area directories, and authorized read-only connections to official BMD and FFWC warning feeds."

### Important Technical Explanation
- Clearly distinguish **implemented today** vs. **future roadmap items** (never present future improvements as existing features).
- Note how each limitation ties directly back to keeping the BIC2214 pure-Java DSA rules intact.

### Possible Lecturer Follow-Up Question
- **Q:** *If `SupplyItem[100]` fills up in real nationwide operations, how could the codebase adapt without breaking?*
- **A:** `ReliefInventory.DEFAULT_CAPACITY = 100` is defined cleanly in `ReliefInventory.java` as a named constant, or `ReliefInventory` could adopt the exact same manual array-doubling loop already implemented in `ReliefRequestMaxHeap`.

---

## Slide 16 — Two-Student Contribution & Project Outcome
- **Slide Title:** Team & Conclusion — Two-Student Contribution & Project Outcome
- **Presenter:** Joint — Marwan (Contributions) & Eusha (Closing Statement)
- **Timing:** `10:30 – 11:00` (30 sec)

### Suggested Speaking Script
> **Marwan:** "To wrap up, this slide reflects our exact workload division. Eusha implemented `ReliefRequestMaxHeap`, priority tie-breaking, `LinearSearch`, the `ReliefManagementService` dispatch logic, Bangladesh hazard and hierarchy domain models, and co-developed the UI/dispatch flows. I implemented `DistributionHistory` with `head` and `tail` pointers, `ReliefInventory` on `SupplyItem[100]`, stable `MergeSort`, shortage-handling workflows, and the history/tracking views. Together, we integrated `ReliefManagementServer`, Base64 `.dat` persistence, and all `30` `DsaTests` assertions."
>
> **Eusha:** "In conclusion, ReliefLink Bangladesh proves that foundational data structures—a Binary Max-Heap, a Singly Linked List, a bounded Inventory Array, Linear Search, and Merge Sort—can power an authentic, responsive, and reliable Bangladesh disaster relief simulation with zero external libraries. Thank you, and we are ready for your questions and a live demonstration."

### Important Technical Explanation
- Verify both students can answer questions on *any* part of the joint codebase (`ReliefManagementServer`, `DataStore`, `DsaTests`) as well as their own primary modules (`TEAM_CONTRIBUTION.md`).

### Possible Lecturer Follow-Up Question
- **Q:** *If one member was absent today, could the other explain how `DataStore.java` reconstructs the Max-Heap and Linked List on startup?*
- **A:** Yes—`DataStore` reads Base64-encoded UTF-8 lines, reconstructs inventory items, inserts pending `ReliefRequest` entries via `heap.insert()` (restoring their saved `arrivalSequence`), and appends completed `DistributionRecord` nodes sequentially onto `DistributionHistory`, rebuilding `head` and `tail` cleanly.
