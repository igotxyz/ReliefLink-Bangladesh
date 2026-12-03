# RELIEFLINK BANGLADESH
### Bangladesh Disaster Relief Request & Distribution Management System

**Course:** BIC2214 – Data Structures & Algorithms  
**Team Size:** 2 Students  
**Technology Stack:** Java 21+ Standard Library (`com.sun.net.httpserver.HttpServer`), HTML5, CSS3, Vanilla JavaScript, UTF-8 File Persistence  

> **Academic Simulation Disclaimer:** ReliefLink Bangladesh is an educational university project built to demonstrate Data Structures and Algorithms in a Bangladesh-focused humanitarian logistics context. It is **not** an official Government of Bangladesh, DDM, BMD, BWDB, or BDRCS system, does not receive live alerts, and does not contact emergency services.

---

## Mandatory Data Structures & Algorithms

### 3 Persistent Application Data Structures
1. **`ReliefRequestMaxHeap` (`src/ReliefRequestMaxHeap.java`)**: Manual array-backed Binary Max-Heap storing pending relief requests ordered by urgency (`5 = Critical` down to `1 = Minimal`) with FIFO tie-breaking via a monotonically increasing `arrivalSequence`.
2. **`DistributionHistory` (`src/DistributionHistory.java`)**: Manual Singly Linked List with explicit `head` and `tail` pointers providing `O(1)` tail `append()` for successfully completed distributions.
3. **`ReliefInventory` (`src/ReliefInventory.java`)**: Fixed-capacity `SupplyItem[]` array (default capacity: `100`) supporting `O(1)` append when capacity is available and `O(n)` search/stock updates with negative-stock prevention.

*(No fourth persistent structure or `java.util` collection such as `ArrayList`, `LinkedList`, `HashMap`, `HashSet`, `TreeMap`, `PriorityQueue`, or `Stack` is used.)*

### 2 Designated Algorithms
1. **`LinearSearch` (`src/LinearSearch.java`)**: Manual `O(n)` sequential traversal across both `ReliefRequestMaxHeap` and `DistributionHistory` by Area ID, Area Name (case-insensitive), or Request ID.
2. **`MergeSort` (`src/MergeSort.java`)**: Manual recursive `O(n log n)` stable Merge Sort on snapshots of `DistributionHistory` ordered by `affectedPopulation` (ascending or descending).

---

## Project Structure

```text
ReliefLink-Bangladesh/
├── src/
│   ├── Main.java
│   ├── ReliefManagementServer.java
│   ├── ReliefManagementService.java
│   ├── AffectedArea.java
│   ├── ReliefRequest.java
│   ├── SupplyItem.java
│   ├── DistributionRecord.java
│   ├── ReliefRequestMaxHeap.java
│   ├── DistributionHistory.java
│   ├── ReliefInventory.java
│   ├── LinearSearch.java
│   ├── MergeSort.java
│   ├── DataStore.java
│   ├── HtmlRenderer.java
│   └── DsaTests.java
├── public/
│   ├── styles.css
│   └── app.js
├── data/
│   ├── pending-requests.dat
│   ├── inventory.dat
│   ├── distribution-history.dat
│   └── metadata.dat
├── docs/
│   ├── PROJECT_REPORT.md
│   ├── PROBLEM_STATEMENT.md
│   ├── FUNCTIONAL_REQUIREMENTS.md
│   ├── SYSTEM_ARCHITECTURE.md
│   ├── DATA_STRUCTURE_DESIGN.md
│   ├── ALGORITHM_PSEUDOCODE.md
│   ├── COMPLEXITY_ANALYSIS.md
│   ├── TEST_CASES.md
│   ├── TEAM_CONTRIBUTION.md
│   └── VIVA_QUESTIONS.md
├── run.bat
├── run-tests.bat
├── README.md
└── .gitignore
```

---

## Prerequisites & Execution (Windows)

### Prerequisites
- **Java Development Kit (JDK) 21 or newer** installed and available in `PATH` (`java` and `javac`).

### 1. Run Automated Tests (30 Cases)
Double-click `run-tests.bat` or run from PowerShell/CMD:
```bat
cd ReliefLink-Bangladesh
run-tests.bat
```
This compiles all source files with `--add-modules jdk.httpserver -encoding UTF-8` and executes `DsaTests`.

### 2. Start the Web Application
Double-click `run.bat` or run from PowerShell/CMD:
```bat
cd ReliefLink-Bangladesh
run.bat
```
Open your browser and visit:
- **http://localhost:8080** (bound to `127.0.0.1:8080`)

### 3. Quick Demo Walkthrough
1. Click **Load Bangladesh Demo Data** on the Dashboard (or `/settings`) to load four fictional educational scenarios:
   - **Cyclone / Storm Surge** — Shyamnagar, Satkhira (Khulna Division)
   - **Haor Flash Flood** — Tahirpur, Sunamganj (Sylhet Division)
   - **Riverbank Erosion** — Chauhali, Sirajganj (Rajshahi Division)
   - **Drought / Extreme Heat** — Godagari, Rajshahi (Rajshahi Division)
2. Visit **Pending Requests** (`/requests`) to inspect the true Binary Max-Heap priority order and FIFO tie-breaking.
3. Visit **Distributions** (`/distributions`) to confirm and process the highest-priority request, test insufficient-stock recovery, and sort history with **Merge Sort**.
4. Visit **Search & Track** (`/search`) to run **Linear Search** across pending and completed records.
5. Toggle **English / বাংলা** in the top bar.
6. Stop and restart `run.bat` to verify UTF-8 Base64 file persistence in `data/*.dat`.

---

## Official Bangladesh Reference Portals
- Department of Disaster Management (DDM): https://ddm.gov.bd/
- DDM AWARE Disaster Information Platform: https://aware.ddm.gov.bd/
- Flood Forecasting and Warning Centre (FFWC), BWDB: https://ffwc.gov.bd/
- Bangladesh Red Crescent Society Cyclone Preparedness Programme (CPP): https://bdrcs.org/cyclone-preparedness-programm-cpp/
