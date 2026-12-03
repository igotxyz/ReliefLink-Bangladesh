"""
Generates both:
1) deliverables/ReliefLink_Bangladesh_Technical_Report.pdf (A4 portrait via Edge headless + PyMuPDF TOC/headers/footers)
2) deliverables/ReliefLink_Bangladesh_Technical_Report.docx (Editable companion via python-docx)

Every technical claim, class name, method, complexity, and test result is grounded
strictly in the compiled Java codebase and observed test execution.
"""

from pathlib import Path
import html
import subprocess
import tempfile
import pymupdf  # PyMuPDF
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

ROOT = Path(__file__).resolve().parents[2]
DELIV = ROOT / "deliverables"
SOURCE_DIR = DELIV / "source"
DIAGRAMS_DIR = DELIV / "assets" / "diagrams"
FIGURES_DIR = DELIV / "assets" / "figures"
SHOTS_DIR = DELIV / "assets" / "screenshots"

EDGE_EXE = Path(r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe")

# =============================================================================
# VERIFIED REPORT CONTENT DATA MODEL (SHARED BY PDF AND DOCX GENERATORS)
# =============================================================================

METADATA = [
    ("Project Title", "RELIEFLINK BANGLADESH — Bangladesh Disaster Relief Request & Distribution Management System"),
    ("Course", "BIC2214 – Data Structures & Algorithms"),
    ("Project", "Project 10"),
    ("Academic Institution", "[INSTITUTION NAME]"),
    ("Department", "[DEPARTMENT NAME]"),
    ("Submitted To", "[INSTRUCTOR NAME]"),
    ("Student 1", "MD Aminur Rahman Eusha (ID: 1702400154)"),
    ("Student 2", "Marwan (ID: 1702300103)"),
    ("Submission Date", "[DATE]"),
]

FR_ROWS = [
    ("FR-01", "Dashboard", "Compute and display live counts of unique affected areas, pending requests, critical/high requests, completed distributions, inventory capacity, low-stock items, distributed quantities, recent history, disaster chart, and division overview."),
    ("FR-02", "Affected Areas", "Register affected communities with Bangladesh administrative fields (Division, District, Upazila, Union Parishad / Pourashava / City Corporation Ward, locality type, coordination tier) together with an initial relief request."),
    ("FR-03", "Additional Requests", "Submit additional relief requests for an existing Area ID by locating the area via LinearSearch across the pending heap first and then the distribution history linked list."),
    ("FR-04", "Disaster Events", "Allow manual entry of incident names, hazard types, source authorities, bulletin references, warning dates, optional BMD cyclone signal references, verification dates, and remarks alongside official reference links."),
    ("FR-05", "Relief Requests", "Display pending requests in true Binary Max-Heap priority order (Urgency 5 down to 1; equal urgency ordered by ascending arrivalSequence) without mutating the live heap."),
    ("FR-06", "Inventory", "Manage supplies in a fixed-capacity SupplyItem[] array (default 100), rejecting duplicate IDs and negative quantities, supporting sequential search, threshold updates, low-stock checks, and 24 Bangladeshi supply presets."),
    ("FR-07", "Distribution Management", "Peek the highest-priority request, show requested vs. available stock and expected remaining quantity, require modal confirmation, deduct exact stock on sufficiency, append DistributionRecord in O(1), and persist atomically."),
    ("FR-08", "Shortage Recovery", "On insufficient stock, perform zero stock deduction, add no history record, reinsert the original request into the Max-Heap with its original arrivalSequence, report exact shortage, and allow inline replenishment."),
    ("FR-09", "Distribution History", "Display completed records chronologically on /history (and /distributions) and provide ascending and descending sorting by affectedPopulation via manual Java MergeSort."),
    ("FR-10", "Search & Tracking", "Search pending requests and completed history using manual LinearSearch by Area ID, case-insensitive Area Name, or Request ID."),
    ("FR-11", "Reports & Analytics", "Generate charts and tables for disaster categories, urgency tiers, division distributions, inventory/low-stock status, and Merge-Sorted distribution records."),
    ("FR-12", "Settings & Bilingual UI", "Provide EN / বাংলা switching, non-official academic disclaimer, Bangladesh emergency numbers (999, 1090, 16163, 16263), idempotent demo loader, and modal-confirmed data reset."),
    ("FR-13", "Persistence", "Persist pending requests, inventory, distribution history, and ID/sequence counters in UTF-8 Base64 .dat files and recover gracefully if individual lines are malformed."),
]

NFR_ROWS = [
    ("NFR-01", "Zero External Dependencies", "Built exclusively on Java 21+ Standard Library (com.sun.net.httpserver.HttpServer) and vanilla HTML5/CSS3/JS; zero Maven/Gradle/npm packages or CDNs."),
    ("NFR-02", "DSA Constraint Compliance", "Uses strictly three persistent structures (ReliefRequestMaxHeap, DistributionHistory, ReliefInventory) and zero prohibited java.util collections."),
    ("NFR-03", "Concurrency & Atomicity", "All service mutations and reads in ReliefManagementService are synchronized; DataStore writes .tmp files and replaces targets atomically."),
    ("NFR-04", "Security & Input Hygiene", "Loopback-only binding (127.0.0.1:8080), 256 KB POST body limit, HTML escaping (escapeHtml), canonical static path checks, safe URLDecoder fallback, and POST/Redirect/GET."),
    ("NFR-05", "Bilingual UTF-8 Accessibility", "Full UTF-8 support for English and বাংলা (Bangla) labels, validation errors, and persistence fields without external font CDNs."),
]

CLASS_ROWS = [
    ("Main", "Entry point resolving data/ and public/ directories, loading persisted state, and launching the server on 127.0.0.1:8080."),
    ("ReliefManagementServer", "Embedded HttpServer handling 10 GET routes, 10 POST actions, static /public/* serving, 256 KB body limits, ParamMap parsing, safe urlDec(), and Bangla error localization."),
    ("ReliefManagementService", "Synchronized business coordinator managing pendingHeap, distributionHistory, inventory, input validation, atomic processNextRequest(), demo loading, and live report aggregations."),
    ("ReliefRequestMaxHeap", "Array-backed Binary Max-Heap storing ReliefRequest objects ordered by urgencyLevel descending and arrivalSequence ascending."),
    ("DistributionHistory", "Singly Linked List with explicit head, tail, and size tracking completed DistributionRecord entries with O(1) tail append."),
    ("ReliefInventory", "Fixed-capacity SupplyItem[100] array enforcing capacity limits, duplicate ID rejection, negative-stock prevention, and low-stock detection."),
    ("LinearSearch", "Sequential O(n) search across ReliefRequestMaxHeap and DistributionHistory by Area ID, case-insensitive Area Name, and Request ID, plus findAreaById()."),
    ("MergeSort", "Recursive stable O(n log n) Merge Sort ordering DistributionHistory snapshots by affectedPopulation ascending or descending."),
    ("DataStore", "UTF-8 pipe-delimited Base64 file persistence across pending-requests.dat, inventory.dat, distribution-history.dat, and metadata.dat with corrupt-line skipping."),
    ("HtmlRenderer", "Server-side HTML5 renderer producing all 10 bilingual enterprise UI pages, modals, and native CSS/SVG charts strictly from Java state."),
    ("AffectedArea, ReliefRequest, SupplyItem, DistributionRecord", "Domain model classes capturing Bangladesh administrative hierarchy, 12 disaster categories, manual warning logs, supply stock, and completed dispatches."),
    ("DsaTests", "Standalone 30-case automated unit and integration test suite written in pure Java without third-party test libraries."),
]

TEST_ROWS = [
    ("01", "Max-Heap insertion", "Insert 3 items into capacity-2 heap; triggers resize, size == 3", "PASS"),
    ("02", "Max-Heap peek", "peekMax() returns Critical item without decrementing size", "PASS"),
    ("03", "Max-Heap removal", "removeMax() extracts priorities 5, 4, 2 in descending order", "PASS"),
    ("04", "Critical vs lower-priority ordering", "getPriorityOrderedRequests() orders 5 > 4 > 3 > 2 > 1", "PASS"),
    ("05", "Equal-priority arrival-order (FIFO)", "Equal urgency (5) extracts smallest arrivalSequence (10, 20, 30)", "PASS"),
    ("06", "Empty heap behavior", "isEmpty() == true, peekMax() == null, removeMax() == null", "PASS"),
    ("07", "Heap restoration after persistence", "Saving and reloading .dat restores arrivalSequence & root priority", "PASS"),
    ("08", "Linked List append", "Appending 2 records preserves chronological insertion order", "PASS"),
    ("09", "Linked List head and tail correctness", "Single node sets head == tail; second node advances tail only", "PASS"),
    ("10", "Linked List empty state", "Empty list has head == null, tail == null, size == 0", "PASS"),
    ("11", "Inventory insertion", "Adds SUP-001 into default capacity-100 SupplyItem[]", "PASS"),
    ("12", "Inventory capacity enforcement", "Adding 3rd item into capacity-2 inventory throws IllegalStateException", "PASS"),
    ("13", "Inventory searching", "searchSupply('sup-001') matches case-insensitively; missing returns null", "PASS"),
    ("14", "Inventory stock update", "updateStock() updates available quantity and minimum threshold", "PASS"),
    ("15", "Negative stock prevention", "Negative update and over-deduction throw exceptions; stock stays 50", "PASS"),
    ("16", "Successful distribution", "Deducts exact stock, removes from heap, appends 1 history node", "PASS"),
    ("17", "Insufficient inventory detection", "Returns success == false with exact shortage (100 - 30 = 70)", "PASS"),
    ("18", "No partial deduction on shortage", "Stock remains 30; history count stays 0", "PASS"),
    ("19", "Request reinserted after shortage", "Original request restored to heap root with original arrivalSequence", "PASS"),
    ("20", "Linear Search by Area ID", "Finds matching records in both pending heap and history list", "PASS"),
    ("21", "Linear Search by Area Name", "Case-insensitive substring 'haor' matches 'Tanguar Haor Basin'", "PASS"),
    ("22", "Linear Search by Request ID", "Finds completed distribution record by Request ID", "PASS"),
    ("23", "Merge Sort ascending", "Sorts [5000, 1200, 3400] to [1200, 3400, 5000]", "PASS"),
    ("24", "Merge Sort descending", "Sorts [1200, 8900, 3400] to [8900, 3400, 1200]", "PASS"),
    ("25", "Merge Sort stability", "Equal populations (3000) preserve original relative order in asc & desc", "PASS"),
    ("26", "Duplicate Supply ID handling", "Case-insensitive duplicate 'sup-001' throws IllegalArgumentException", "PASS"),
    ("27", "Invalid form/service inputs", "Rejects 0 population and urgency 9 outside 1..5", "PASS"),
    ("28", "Malformed persistence recovery", "Corrupt line in inventory.dat skipped; valid item still loads", "PASS"),
    ("29", "Bangladesh demo data idempotency", "Loads 4 scenarios once; second call adds 0 duplicates", "PASS"),
    ("30", "Persistence after restart", "New service instance restores exact stock, history, and heap", "PASS"),
]

QA_ROWS = [
    ("Empty structures baseline", "Empty Dashboard & safe rejection on process-next when heap is empty", "PASS"),
    ("Demo load + Register AREA-005", "4 demo scenarios loaded; AREA-005 (Lama, Bandarban, Landslide) + REQ-0016..REQ-0019 created", "PASS"),
    ("Max-Heap + FIFO ordering", "REQ-0004 < REQ-0005 < REQ-0019 (Critical) < REQ-0006 < REQ-0017 < REQ-0018 (High) < REQ-0016 (Mod)", "PASS"),
    ("Inventory add & Linear Search", "SUP-013..SUP-016 added; AREA-005 & 'lama hill' matched across heap and history", "PASS"),
    ("Exact deduction & shortage retry", "REQ-0004 -> DIST-0004 (2500->2100L); REQ-0006 shortage 85 rolls -> +100 replenish -> DIST-0007 (15 left)", "PASS"),
    ("Merge Sort Asc & Desc", "History populations sorted 4,100..14,800 ascending and 14,800..4,100 descending", "PASS"),
    ("EN / বাংলা + error localization", "Bangla UI & localized duplicate-ID / shortage error messages rendered cleanly", "PASS"),
    ("Malformed query & distinct-PID restart", "GET /search?q=%ZZ returns 200; PID 16984 stopped -> port freed -> PID 16808 restored state", "PASS"),
    ("Post-redesign 10-route verification", "All 10 GET routes + styles.css + app.js returned HTTP 200 with demo data loaded", "PASS"),
]

COMPLEXITY_ROWS = [
    ("ReliefRequestMaxHeap", "insert(request)", "O(log n) amortized (O(n) resize)", "O(n) heap array", "Places new item at heap[size] and sifts up along tree height floor(log2 n)."),
    ("ReliefRequestMaxHeap", "peekMax()", "O(1)", "O(1)", "Reads heap[0] directly without mutating the heap."),
    ("ReliefRequestMaxHeap", "removeMax()", "O(log n)", "O(1) auxiliary", "Moves heap[size - 1] to root and runs heapifyDown()."),
    ("ReliefRequestMaxHeap", "getPriorityOrderedRequests()", "O(n log n)", "O(n)", "Clones elements into a temporary heap and extracts n times; live heap stays unchanged."),
    ("DistributionHistory", "append(record)", "O(1)", "O(1) per node", "Appends via tail pointer without traversing from head."),
    ("DistributionHistory", "toArray() / displayHistory()", "O(n)", "O(n)", "Single traversal from head to tail allocating exact-sized array."),
    ("ReliefInventory", "addSupply(item)", "O(1) write (O(n) w/ dup check)", "O(C), C = 100", "Duplicate check scans 0..size-1 in O(n), then assigns items[size++] in O(1)."),
    ("ReliefInventory", "searchSupply() / updateStock() / deductStock()", "O(n)", "O(1) auxiliary", "Sequential scan of SupplyItem[] array; search is linear, never O(1)."),
    ("ReliefInventory", "lowStockCheck()", "O(n)", "O(k), k <= n", "Two linear passes: count items with availableQuantity <= minimumStockLevel, then fill array."),
    ("LinearSearch", "executeSearch() / findAreaById()", "O(n), n = p + h", "O(n)", "Scans p pending heap items and h completed history nodes sequentially."),
    ("MergeSort", "sortHistoryByPopulation()", "O(n log n) best/avg/worst", "O(n)", "Divides recursively (log2 n depth) and merges stably using temp[n]."),
    ("DataStore", "saveAll() / loadAll()", "O(n) save / O(n log n) load", "O(n)", "Rebuilds Max-Heap via n insertions on startup and appends history linearly."),
]

PSEUDOCODE_TEXT = """1. ReliefRequestMaxHeap.insert(request) & heapifyUp(index):
   IF size == heap.length THEN expand capacity to 2 * heap.length
   heap[size] <- request
   heapifyUp(size)
   size <- size + 1

   PROCEDURE heapifyUp(index):
     current <- index
     WHILE current > 0 DO
       parent <- (current - 1) / 2
       IF hasHigherPriority(heap[current], heap[parent]) THEN
         swap(heap[current], heap[parent]); current <- parent
       ELSE BREAK

2. ReliefRequestMaxHeap.removeMax() & heapifyDown(index):
   IF size == 0 THEN RETURN NULL
   max <- heap[0]; size <- size - 1
   IF size > 0 THEN heap[0] <- heap[size]; heap[size] <- NULL; heapifyDown(0)
   ELSE heap[0] <- NULL
   RETURN max

3. DistributionHistory.append(record):
   newNode <- Node(record, next=NULL)
   IF head == NULL THEN head <- newNode; tail <- newNode
   ELSE tail.next <- newNode; tail <- newNode
   size <- size + 1

4. MergeSort.merge(arr, temp, left, mid, right, ascending):
   Copy arr[left..right] into temp[left..right]
   i <- left; j <- mid + 1; k <- left
   WHILE i <= mid AND j <= right DO
     takeLeft <- ascending ? (temp[i].affectedPopulation <= temp[j].affectedPopulation)
                           : (temp[i].affectedPopulation >= temp[j].affectedPopulation)
     IF takeLeft THEN arr[k++] <- temp[i++] ELSE arr[k++] <- temp[j++]
   Copy remaining left or right elements

5. ReliefManagementService.processNextRequest(distributionPoint, expectedRequestId) [synchronized]:
   IF pendingHeap.isEmpty() THEN RETURN Failure("No pending requests")
   IF expectedRequestId != NULL AND expectedRequestId != pendingHeap.peekMax().requestId THEN
     RETURN Failure("Conflict")
   req <- pendingHeap.removeMax()
   item <- inventory.searchSupply(req.supplyId)
   IF item == NULL OR NOT inventory.checkAvailability(req.supplyId, req.requestedQuantity) THEN
     pendingHeap.insert(req)   // Preserves original urgencyLevel and arrivalSequence
     RETURN Failure(shortageDetails)
   inventory.deductStock(req.supplyId, req.requestedQuantity, now)
   record <- createDistributionRecord(req, item, distributionPoint, now)
   distributionHistory.append(record)
   dataStore.saveAll(...)
   RETURN Success(record)"""

CHAPTERS_TOC = [
    ("ch-1", "Chapter 1 – Introduction"),
    ("ch-2", "Chapter 2 – Problem Statement and Objectives"),
    ("ch-3", "Chapter 3 – Functional and Non-Functional Requirements"),
    ("ch-4", "Chapter 4 – System Architecture"),
    ("ch-5", "Chapter 5 – Bangladesh-Specific Application Design"),
    ("ch-6", "Chapter 6 – Data Structure Design"),
    ("ch-7", "Chapter 7 – Algorithm Design"),
    ("ch-8", "Chapter 8 – Java Implementation"),
    ("ch-9", "Chapter 9 – Application Features"),
    ("ch-10", "Chapter 10 – Testing and Results"),
    ("ch-11", "Chapter 11 – Complexity Analysis"),
    ("ch-12", "Chapter 12 – Limitations and Future Improvements"),
    ("ch-13", "Chapter 13 – Conclusion"),
    ("ch-ref", "References and Appendices"),
]


def load_svg_inline(name: str) -> str:
    return (DIAGRAMS_DIR / f"{name}.svg").read_text(encoding="utf-8")


def img_uri(path: Path) -> str:
    return path.resolve().as_uri()


def html_table(headers, rows, caption=None):
    nowrap_cols = {idx for idx, h in enumerate(headers) if h in ("ID", "#", "Result", "Status")}
    out = []
    if caption:
        out.append(f'<div class="table-caption">{html.escape(caption)}</div>')
    out.append('<table class="data-table"><thead><tr>')
    for idx, h in enumerate(headers):
        cls = ' class="nowrap-cell"' if idx in nowrap_cols else ""
        out.append(f"<th{cls}>{html.escape(h)}</th>")
    out.append("</tr></thead><tbody>")
    for r in rows:
        out.append("<tr>")
        for idx, cell in enumerate(r):
            val = html.escape(str(cell))
            if val == "PASS":
                out.append('<td class="status-pass">PASS</td>')
            elif idx in nowrap_cols:
                out.append(f'<td class="nowrap-cell">{val}</td>')
            else:
                out.append(f"<td>{val}</td>")
        out.append("</tr>")
    out.append("</tbody></table>")
    return "".join(out)


def figure_svg(fig_num: int, svg_name: str, caption: str) -> str:
    svg_code = load_svg_inline(svg_name)
    return (
        f'<figure class="report-figure">{svg_code}'
        f"<figcaption>Figure {fig_num}: {html.escape(caption)}</figcaption></figure>"
    )


def figure_shot(fig_label: str, filename: str, caption: str) -> str:
    uri = img_uri(SHOTS_DIR / filename)
    return (
        f'<figure class="report-figure"><img class="screenshot" src="{uri}" alt="{html.escape(caption)}"/>'
        f"<figcaption>Figure {fig_label}: {html.escape(caption)}</figcaption></figure>"
    )


def build_report_html(toc_pages: dict[str, int] | None = None) -> str:
    css = (SOURCE_DIR / "report_styles.css").read_text(encoding="utf-8")

    # Cover Page
    meta_rows = "".join(
        f'<tr><td class="meta-key">{html.escape(k)}</td><td class="meta-val">{html.escape(v)}</td></tr>'
        for k, v in METADATA
    )
    cover = f"""
    <section class="cover-page">
      <div>
        <div class="cover-kicker">BIC2214 – Data Structures &amp; Algorithms · Technical Project Report</div>
        <h1 class="cover-title">RELIEFLINK BANGLADESH</h1>
        <p class="cover-subtitle">Bangladesh Disaster Relief Request &amp; Distribution Management System</p>
        <div class="cover-rule"></div>
        <div class="cover-meta-card">
          <table class="meta-table">{meta_rows}</table>
        </div>
      </div>
      <div class="cover-disclaimer">
        <strong>Academic Simulation Disclaimer:</strong> ReliefLink Bangladesh is an educational university project developed for BIC2214 coursework. It is <strong>not</strong> affiliated with or operated by the Government of Bangladesh, DDM, BMD, BWDB, or BDRCS. All demonstration scenarios and quantities are fictional, and warning references are manually entered.
      </div>
    </section>"""

    # Table of Contents
    toc_items = []
    for cid, title in CHAPTERS_TOC:
        pg = str(toc_pages.get(cid, "")) if toc_pages else ""
        toc_items.append(
            f'<li class="toc-item"><a href="#{cid}">{html.escape(title)}</a>'
            f'<span class="toc-pg">{html.escape(pg)}</span></li>'
        )
    toc_html = f"""
    <section class="toc-page">
      <h1 class="toc-heading">Table of Contents</h1>
      <ul class="toc-list">{"".join(toc_items)}</ul>
      <div class="callout" style="margin-top:18px;">
        <strong>Note on Source Verification:</strong> All Java class names, method signatures, data structure capacities, complexity figures, and test results in this report were verified directly against the compiled source files in <code>src/</code> and executed via <code>run-tests.bat</code>.
      </div>
    </section>"""

    # Chapters 1-13 + References/Appendices
    ch1 = """
    <section class="chapter chapter-first" id="ch-1">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 1</span>Introduction</h1>
      <h2>1.1 Project Overview</h2>
      <p><strong>ReliefLink Bangladesh</strong> is a full-stack, zero-dependency Java web application designed to simulate disaster relief request intake, urgency triage, supply inventory control, and distribution record tracking tailored to Bangladesh's administrative and hazard environment. Built solely with the Java 21+ Standard Library (<code>com.sun.net.httpserver.HttpServer</code>) and vanilla HTML5, CSS3, and JavaScript, the platform demonstrates how custom-implemented Data Structures and Algorithms (DSA) govern real-world humanitarian coordination without relying on built-in collection frameworks.</p>
      <h2>1.2 Bangladesh Disaster-Management Context</h2>
      <p>Bangladesh's geography—spanning the Ganges–Brahmaputra–Meghna delta, low-lying coastal polders, northeastern Haor wetlands, eroding riverine chars, and the semi-arid northwestern Barind tract—creates recurring multi-hazard response demands. Coastal districts such as Satkhira and Khulna confront tropical cyclones and storm surges; northeastern basins such as Sunamganj experience pre-monsoon Haor flash floods; riverine corridors such as Sirajganj face Jamuna riverbank erosion; and northwestern districts such as Rajshahi endure seasonal drought and extreme heat.</p>
      <p>Local disaster coordination in Bangladesh operates across hierarchical tiers: District (DDMC), Upazila (UZDMC), Union (UDMC), Pourashava (PDMC), and City Corporation (CCDMC) committees. ReliefLink Bangladesh models these tiers strictly as administrative reporting classifications while linking coordinators to official portals (DDM, DDM AWARE, BWDB FFWC, and BDRCS CPP) for manual verification.</p>
      <h2>1.3 Background and Motivation</h2>
      <p>In introductory software development, programmers commonly depend on high-level abstractions such as <code>PriorityQueue</code>, <code>ArrayList</code>, <code>HashMap</code>, and <code>Collections.sort()</code>. For <strong>BIC2214 – Data Structures &amp; Algorithms</strong>, implementing these structures from scratch exposes exact index arithmetic, pointer maintenance, recursion trees, stability guarantees, and failure recovery under realistic domain constraints.</p>
    </section>"""

    ch2 = """
    <section class="chapter" id="ch-2">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 2</span>Problem Statement and Objectives</h1>
      <h2>2.1 Problem Statement</h2>
      <p>Emergency relief coordinators face four coupled operational challenges when matching limited warehouse inventory to incoming community requests:</p>
      <ul>
        <li><strong>Priority Inversion:</strong> First-in, first-out queues delay Critical (urgency 5) life-saving water or shelter requests behind earlier Low-priority (urgency 2) requests.</li>
        <li><strong>Fair Tie-Breaking:</strong> Requests sharing identical urgency tiers must still be dispatched in strict arrival order so earlier communities do not starve.</li>
        <li><strong>Stock Over-Allocation:</strong> Unsynchronized or non-atomic deductions risk partial inventory depletion or negative balances during supply shortages.</li>
        <li><strong>Fragmented History &amp; Reporting:</strong> Once a request leaves the active queue, administrative, hazard, and population metadata must remain searchable by Area ID, Area Name, or Request ID and sortable by affected population.</li>
      </ul>
      <h2>2.2 Main Objectives</h2>
      <ul>
        <li>Implement a manual array-backed <strong>Binary Max-Heap</strong> (<code>ReliefRequestMaxHeap</code>) supporting <code>O(log n)</code> priority triage with monotonic <code>arrivalSequence</code> FIFO tie-breaking.</li>
        <li>Implement a manual <strong>Singly Linked List</strong> (<code>DistributionHistory</code>) with explicit <code>head</code> and <code>tail</code> pointers for <code>O(1)</code> chronological append.</li>
        <li>Implement a fixed-capacity <strong>Inventory Array</strong> (<code>ReliefInventory</code>, <code>SupplyItem[100]</code>) enforcing capacity limits, unique IDs, and non-negative stock.</li>
        <li>Implement manual <strong>Linear Search</strong> (<code>O(n)</code>) and stable recursive <strong>Merge Sort</strong> (<code>O(n log n)</code>) without built-in sorting or map structures.</li>
        <li>Deliver a bilingual (English / বাংলা), persistent local web application verified by 30 automated tests and live HTTP workflow checks.</li>
      </ul>
      <h2>2.3 Project Scope and Expected Outcomes</h2>
      <p>The system operates as a single-node local web application bound to <code>127.0.0.1:8080</code> with 10 web modules, atomic transaction handling, UTF-8 Base64 file persistence, and an idempotent four-scenario Bangladesh educational dataset. Multi-user authentication, external databases, and live government API polling remain intentionally out of scope.</p>
    </section>"""

    ch3 = f"""
    <section class="chapter" id="ch-3">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 3</span>Functional and Non-Functional Requirements</h1>
      <h2>3.1 Functional Requirements</h2>
      <p>Table 1 summarizes the 13 functional requirements realized across the Java backend and server-rendered interface.</p>
      {html_table(["ID", "Module", "Verified Capability"], FR_ROWS, "Table 1: Functional Requirements Specification (FR-01 to FR-13)")}
      <h2>3.2 Non-Functional Requirements and Constraints</h2>
      <p>Table 2 records the architectural, concurrency, security, and localization constraints enforced throughout implementation.</p>
      {html_table(["ID", "Attribute", "Enforcement in Codebase"], NFR_ROWS, "Table 2: Non-Functional Requirements and Constraints")}
      <h2>3.3 Operator Model, Inputs, and Outputs</h2>
      <p>The simulation assumes a single local relief coordinator desk (no multi-role login). Inputs arrive as UTF-8 <code>application/x-www-form-urlencoded</code> POST forms or GET query strings; outputs consist of escaped UTF-8 HTML5 pages, PRG <code>303</code> redirects with localized flash notifications, and atomic <code>data/*.dat</code> persistence files.</p>
    </section>"""

    ch4 = f"""
    <section class="chapter" id="ch-4">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 4</span>System Architecture</h1>
      <h2>4.1 Layered Server-Rendered Architecture</h2>
      <p>ReliefLink Bangladesh follows a clean layered architecture built exclusively on JDK 21+ packages. The browser renders semantic HTML5, CSS3 (<code>public/styles.css</code>), and presentation-only JavaScript (<code>public/app.js</code>), while all business rules, validation, DSA execution, and persistence run inside Java.</p>
      {figure_svg(1, "fig01_system_architecture", "Overall Layered System Architecture of ReliefLink Bangladesh")}
      <h2>4.2 HTTP Communication and Routing</h2>
      <p><code>ReliefManagementServer</code> binds strictly to loopback <code>127.0.0.1:8080</code> using an 8-thread executor. It exposes 10 GET routes (<code>/</code>, <code>/areas</code>, <code>/events</code>, <code>/requests</code>, <code>/inventory</code>, <code>/distributions</code>, <code>/history</code>, <code>/search</code>, <code>/reports</code>, <code>/settings</code>), canonical path-checked static serving under <code>/public/*</code>, and 10 POST action endpoints using <code>303 See Other</code> redirects (POST/Redirect/GET) with a 256 KB body size limit.</p>
      <h2>4.3 File-Based Persistence</h2>
      <p><code>DataStore</code> serializes state into four pipe-delimited UTF-8 files (<code>pending-requests.dat</code>, <code>inventory.dat</code>, <code>distribution-history.dat</code>, and <code>metadata.dat</code>) with Base64-encoded string fields. Writes target temporary <code>.tmp</code> files followed by atomic <code>Files.move(..., REPLACE_EXISTING)</code>, and corrupt lines during load are counted and skipped without losing valid records.</p>
    </section>"""

    ch5 = f"""
    <section class="chapter" id="ch-5">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 5</span>Bangladesh-Specific Application Design</h1>
      <h2>5.1 Administrative Hierarchy and Locality Modelling</h2>
      <p><code>AffectedArea</code> captures Bangladesh's administrative structure from Division down to community locality, together with reporting committee codes (<code>DDMC</code>, <code>UZDMC</code>, <code>UDMC</code>, <code>PDMC</code>, <code>CCDMC</code>). Figure 2 illustrates the hierarchy modeled in every area profile.</p>
      {figure_svg(2, "fig02_bd_admin_hierarchy", "Bangladesh Administrative Location Hierarchy and Reporting Committees")}
      <h2>5.2 Disaster Categories and Manual Warning References</h2>
      <p>Administrators manually select from 12 supported disaster categories: <em>Cyclone, Storm Surge, Monsoon Flood, Riverine Flood, Flash Flood, Riverbank Erosion, Landslide, Drought, Extreme Heat, Lightning, Earthquake,</em> and <em>Other Severe Weather Event</em>. Hazards are never inferred automatically from geographic location. Damage severity (1–5) is recorded separately from request urgency (1–5), which requires an explicit administrator justification.</p>
      <h2>5.3 Relief Inventory Presets and Official References</h2>
      <p><code>ReliefInventory</code> supports eight Bangladeshi relief units (<code>kg</code>, <code>litres</code>, <code>packets</code>, <code>pieces</code>, <code>sachets</code>, <code>kits</code>, <code>rolls</code>, <code>cartons</code>) and 24 quick-fill presets across Food, Water, Health and Hygiene, Shelter, and Emergency Equipment. Informational references display national emergency helplines (<code>999</code>, <code>1090</code>, <code>16163</code>, <code>16263</code>) and official links to DDM, DDM AWARE, BWDB FFWC, and BDRCS CPP.</p>
      <h2>5.4 Area Continuity Without a Fourth Persistent Structure</h2>
      <p>To respect the strict three-structure limit, no separate <code>AreaRegistry</code> or <code>Area[]</code> exists. Each <code>ReliefRequest</code> embeds an <code>AffectedArea</code> object, and each <code>DistributionRecord</code> copies full area, hazard, warning, and population fields upon completion. Additional requests for an existing Area ID invoke <code>LinearSearch.findAreaById()</code> across the heap first and the linked list second.</p>
    </section>"""

    ch6 = f"""
    <section class="chapter" id="ch-6">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 6</span>Data Structure Design</h1>
      <h2>6.1 Custom Binary Max-Heap (<code>ReliefRequestMaxHeap</code>)</h2>
      <p><code>ReliefRequestMaxHeap</code> manages pending requests inside a dynamically doubled <code>ReliefRequest[]</code> array (initial capacity 16). Zero-based index formulas compute <code>parent = (i - 1) / 2</code>, <code>left = 2*i + 1</code>, and <code>right = 2*i + 2</code>. Priority comparison (<code>hasHigherPriority</code>) ranks higher <code>urgencyLevel</code> first and breaks ties using smaller monotonic <code>arrivalSequence</code> (FIFO). For queue visualization, <code>getPriorityOrderedRequests()</code> clones elements into a temporary heap and extracts all items in <code>O(n log n)</code> without mutating the live heap.</p>
      {figure_svg(4, "fig04_max_heap_example", "Binary Max-Heap Tree and Backing Array Mapping with FIFO Tie-Breaking")}
      <h2>6.2 Custom Singly Linked List (<code>DistributionHistory</code>)</h2>
      <p>Successfully completed distributions are appended chronologically to <code>DistributionHistory</code>. Maintaining explicit <code>head</code>, <code>tail</code>, and <code>size</code> fields allows <code>append()</code> to link a new <code>Node</code> at the tail in <code>O(1)</code> constant time without traversing existing nodes, while <code>toArray()</code> walks <code>head</code> to <code>tail</code> in <code>O(n)</code> for display and Merge Sort input.</p>
      {figure_svg(5, "fig05_singly_linked_list", "Singly Linked List Structure with O(1) Tail Append")}
      <h2>6.3 Fixed-Capacity Inventory Array (<code>ReliefInventory</code>)</h2>
      <p><code>ReliefInventory</code> stores supplies in a fixed-capacity <code>SupplyItem[100]</code> array (<code>DEFAULT_CAPACITY = 100</code>). It enforces capacity bounds, case-insensitive duplicate ID rejection, non-negative stock and threshold invariants, sequential <code>searchSupply()</code>, exact <code>deductStock()</code>, and two-pass <code>lowStockCheck()</code>.</p>
      {figure_svg(6, "fig06_inventory_array", "Fixed-Capacity SupplyItem[100] Inventory Array with Low-Stock Indicators")}
    </section>"""

    ch7 = f"""
    <section class="chapter" id="ch-7">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 7</span>Algorithm Design</h1>
      <h2>7.1 Linear Search (<code>LinearSearch</code>)</h2>
      <p><code>LinearSearch</code> traverses snapshots of both <code>ReliefRequestMaxHeap</code> and <code>DistributionHistory</code> sequentially in <code>O(n)</code> time (where <code>n = p + h</code>). It supports exact case-insensitive matching on <code>AREA_ID</code> and <code>REQUEST_ID</code>, case-insensitive substring matching on <code>AREA_NAME</code>, and unified <code>ALL</code> mode. A two-pass count-and-allocate pattern returns exact-sized result arrays without using <code>ArrayList</code>.</p>
      {figure_svg(7, "fig07_linear_search_flow", "Two-Structure Linear Search Flow Across Pending Heap and Completed History")}
      <h2>7.2 Stable Merge Sort (<code>MergeSort</code>)</h2>
      <p><code>MergeSort.sortHistoryByPopulation()</code> extracts a snapshot array from <code>DistributionHistory</code> and recursively divides index ranges at <code>mid = left + (right - left) / 2</code> until subarrays reach size 1 (<code>left >= right</code>). During <code>merge()</code>, a temporary working array <code>temp[]</code> compares <code>affectedPopulation</code> using <code>&lt;=</code> (ascending) or <code>&gt;=</code> (descending), ensuring equal-population records retain their original chronological order.</p>
      {figure_svg(8, "fig08_merge_sort_tree", "Recursive Divide-and-Conquer Stable Merge Sort on Affected Population")}
    </section>"""

    ch8 = f"""
    <section class="chapter" id="ch-8">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 8</span>Java Implementation</h1>
      <h2>8.1 Class Responsibilities</h2>
      <p>Table 3 summarizes every Java class compiled in <code>src/</code> and its verified architectural responsibility.</p>
      {html_table(["Java Class(es)", "Verified Responsibility"], CLASS_ROWS, "Table 3: Java Source Classes and Responsibilities")}
      <h2>8.2 Request Lifecycle and Atomic Distribution Workflow</h2>
      <p>Every state-changing operation in <code>ReliefManagementService</code> is marked <code>synchronized</code> to protect shared arrays and linked lists across HTTP worker threads. Figure 3 traces the complete relief request lifecycle from area registration to completion or shortage recovery, and Figure 9 details the synchronized dispatch gate inside <code>processNextRequest()</code>.</p>
      {figure_svg(3, "fig03_request_lifecycle", "End-to-End Relief Request Lifecycle Across Heap, Inventory, and Linked List")}
      {figure_svg(9, "fig09_distribution_workflow", "Synchronized Atomic Distribution Execution and Shortage Reinsertion Flow")}
      <h2>8.3 Error Handling and Recovery</h2>
      <ul>
        <li><strong>Validation &amp; Negative-Stock Prevention:</strong> Rejects blank required fields, non-positive populations/quantities, urgency/damage outside <code>1..5</code>, duplicate Supply IDs, negative stock updates, and capacity overflow.</li>
        <li><strong>Shortage Rollback:</strong> On insufficient stock, deducts zero inventory, writes zero history nodes, and reinserts the exact <code>ReliefRequest</code> preserving its original <code>arrivalSequence</code>.</li>
        <li><strong>Malformed Query &amp; Persistence Recovery:</strong> <code>ReliefManagementServer.urlDec()</code> handles invalid percent-encoding safely, while <code>DataStore</code> counts and skips corrupt <code>.dat</code> lines without discarding valid records.</li>
      </ul>
    </section>"""

    ch9 = f"""
    <section class="chapter" id="ch-9">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 9</span>Application Features</h1>
      <p>The web interface comprises 10 server-rendered pages styled with a minimalist light-theme enterprise design system (<code>#F7F8FA</code> canvas, <code>#FFFFFF</code> surfaces, <code>#477C78</code> muted teal accents) and bilingual <strong>EN | বাংলা</strong> switching:</p>
      <ul>
        <li><strong>Dashboard (<code>/</code>):</strong> Live Java-calculated metric grid, top priority queue preview, recent activity, vertical disaster chart, division overview, shortage alerts, and emergency numbers.</li>
        <li><strong>Affected Areas (<code>/areas</code>) &amp; Disaster Events (<code>/events</code>):</strong> Paginated 10-column table, 5-section registration modal with cascading Bangladesh Division/District/Upazila hints, manual incident logs, and official links.</li>
        <li><strong>Relief Requests (<code>/requests</code>) &amp; Inventory (<code>/inventory</code>):</strong> Heap-ordered queue with urgency filter pills, sticky Request Detail inspector, supply array capacity monitor, 24 preset chips, and stock update modals.</li>
        <li><strong>Distribution Management (<code>/distributions</code>) &amp; History (<code>/history</code>):</strong> Peak request dispatch confirmation modal, inline shortage replenishment, and chronological or Merge-Sorted history tables.</li>
        <li><strong>Search (<code>/search</code>), Reports (<code>/reports</code>), &amp; Settings (<code>/settings</code>):</strong> Linear Search results, analytical charts, Merge Sort reports, bilingual toggle, demo loader, and reset modal.</li>
      </ul>
      {figure_shot("10", "01-dashboard.png", "Disaster Response Overview Dashboard with Fictional Bangladesh Demo Data")}
      {figure_shot("11", "02-affected-areas.png", "Affected Areas Management Table Showing Bangladesh Administrative Hierarchy")}
      {figure_shot("12", "03-relief-requests.png", "Relief Request Management (Max-Heap Queue and Sticky Request Detail Panel)")}
      {figure_shot("13", "04-distribution-management.png", "Distribution Management Console Inspecting Max-Heap Root (REQ-0004)")}
      {figure_shot("14", "05-distribution-history-mergesort.png", "Distribution History Sorted Descending by Affected Population via Merge Sort")}
      {figure_shot("15", "06-search-tracking.png", "Search and Tracking Page Executing Linear Search for AREA-004")}
    </section>"""

    ch10 = f"""
    <section class="chapter" id="ch-10">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 10</span>Testing and Results</h1>
      <h2>10.1 Automated Unit and Integration Suite (<code>DsaTests.java</code>)</h2>
      <p>All 30 pure-Java tests compiled cleanly under JDK <code>javac 27.0.1.1</code> and executed via <code>run-tests.bat</code>, yielding <strong>30 / 30 PASSED, 0 FAILED</strong>. Table 4 lists every executed test case and observed outcome.</p>
      {html_table(["#", "Test Case", "Verified Outcome", "Result"], TEST_ROWS, "Table 4: Executed Automated DSA and Persistence Tests (DsaTests.java)")}
      <h2>10.2 Live HTTP End-to-End QA Results</h2>
      <p>Live HTTP verification against <code>127.0.0.1:8080</code> confirmed all 10 GET routes, modal-driven POST actions, shortage recovery, Merge Sort ordering, Bangla localization, malformed query handling, and distinct-PID server restart restoration (Table 5).</p>
      {html_table(["QA Scenario", "Observed Result", "Status"], QA_ROWS, "Table 5: Observed Live HTTP QA Verification Summary")}
    </section>"""

    ch11 = f"""
    <section class="chapter" id="ch-11">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 11</span>Complexity Analysis</h1>
      <p>Table 6 presents the exact asymptotic time and space complexity derived from the implemented Java methods, highlighting key engineering trade-offs.</p>
      {html_table(["Component", "Operation", "Time Complexity", "Space Complexity", "Implementation Basis"], COMPLEXITY_ROWS, "Table 6: Verified Time and Space Complexity Analysis")}
      <h2>Design Trade-Offs</h2>
      <p>Keeping <code>ReliefInventory</code> as an unsorted <code>SupplyItem[100]</code> array avoids <code>HashMap</code> while maintaining negligible scan cost for a bounded depot catalog. Similarly, extracting a temporary heap copy for <code>/requests</code> (<code>O(n log n)</code>) preserves the internal heap invariant during display, and using <code>MergeSort</code> over <code>DistributionHistory</code> snapshots guarantees <code>O(n log n)</code> worst-case bounds plus stability for equal populations.</p>
    </section>"""

    ch12 = """
    <section class="chapter" id="ch-12">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 12</span>Limitations and Future Improvements</h1>
      <h2>12.1 Current Limitations</h2>
      <ul>
        <li><strong>Single-Node Local Simulation:</strong> No multi-user authentication, role-based access control, or distributed multi-depot synchronization.</li>
        <li><strong>In-Memory Reloading:</strong> Startup reloads entire <code>.dat</code> files into memory structures rather than querying an indexed relational database.</li>
        <li><strong>Bounded Inventory Capacity:</strong> <code>ReliefInventory</code> defaults to a 100-item array ceiling and linear <code>O(n)</code> lookup by course constraint.</li>
        <li><strong>Manual Warning Inputs:</strong> No live API integration exists with BMD, BWDB FFWC, or DDM alert feeds.</li>
      </ul>
      <h2>12.2 Future Improvements</h2>
      <ul>
        <li>Authorized read-only integration with official Bangladesh warning bulletins (BMD/FFWC/DDM) where publicly licensed.</li>
        <li>Role-based operator accounts aligned with DDMC, UZDMC, UDMC, PDMC, and CCDMC desks.</li>
        <li>Inter-warehouse transfer tracking and printable PDF/CSV dispatch manifests.</li>
      </ul>
    </section>"""

    ch13 = """
    <section class="chapter" id="ch-13">
      <h1 class="chapter-title"><span class="chapter-num">Chapter 13</span>Conclusion</h1>
      <p>ReliefLink Bangladesh demonstrates that foundational Data Structures and Algorithms—specifically a manual Binary Max-Heap, a tail-indexed Singly Linked List, a fixed-capacity Inventory Array, Linear Search, and stable Merge Sort—can power a responsive, persistent, bilingual web application using only the Java Standard Library. Every algorithmic invariant, safety check, and Bangladesh domain requirement was verified through 30 passing automated tests and live HTTP workflow testing.</p>
    </section>"""

    ch_ref = f"""
    <section class="chapter" id="ch-ref">
      <h1 class="chapter-title"><span class="chapter-num">References &amp; Appendices</span>References and Technical Appendices</h1>
      <h2>Official Bangladesh Disaster Management References</h2>
      <ol>
        <li>Department of Disaster Management (DDM), Government of Bangladesh: https://ddm.gov.bd/</li>
        <li>DDM AWARE Disaster Information Platform: https://aware.ddm.gov.bd/</li>
        <li>Flood Forecasting and Warning Centre (FFWC), BWDB: https://ffwc.gov.bd/</li>
        <li>Bangladesh Red Crescent Society — Cyclone Preparedness Programme (CPP): https://bdrcs.org/cyclone-preparedness-programm-cpp/</li>
      </ol>
      <h2>Technical References</h2>
      <ol>
        <li>Cormen, T. H., Leiserson, C. E., Rivest, R. L., &amp; Stein, C. <em>Introduction to Algorithms</em> (4th ed.). MIT Press.</li>
        <li>Oracle Java 21+ Standard Library Documentation (<code>com.sun.net.httpserver.HttpServer</code>).</li>
      </ol>
      <h2>Appendix A: Two-Student Team Contribution</h2>
      {html_table(
          ["Contributor", "Assigned Modules and Responsibilities"],
          [
              ("MD Aminur Rahman Eusha (1702400154)", "ReliefRequestMaxHeap, urgency + FIFO arrivalSequence tie-breaking, AffectedArea & ReliefRequest models, LinearSearch, and atomic processNextRequest() co-development."),
              ("Marwan (1702300103)", "DistributionHistory singly linked list, DistributionRecord, ReliefInventory array, SupplyItem, stable MergeSort, and enterprise HTML/CSS/JS bilingual frontend."),
              ("Joint", "ReliefManagementServer, Main, DataStore Base64 persistence, 30-case DsaTests suite, live HTTP QA verification, and academic documentation."),
          ],
          "Table 7: Team Contribution Summary"
      )}
      <div style="page-break-before: always;"></div>
      <h2>Appendix B: Core Algorithm Pseudocode</h2>
      <pre class="code-block">{html.escape(PSEUDOCODE_TEXT)}</pre>
    </section>"""

    body_html = "\n".join([cover, toc_html, ch1, ch2, ch3, ch4, ch5, ch6, ch7, ch8, ch9, ch10, ch11, ch12, ch13, ch_ref])
    return f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<title>ReliefLink Bangladesh — Technical Project Report</title>
<style>{css}</style>
</head>
<body>
{body_html}
</body>
</html>"""


def render_pdf_with_edge(html_path: Path, raw_pdf_path: Path):
    cmd = [
        str(EDGE_EXE),
        "--headless=new",
        "--disable-gpu",
        "--no-sandbox",
        "--no-pdf-header-footer",
        f"--print-to-pdf={raw_pdf_path}",
        html_path.resolve().as_uri(),
    ]
    res = subprocess.run(cmd, capture_output=True, text=True, check=True)
    if not raw_pdf_path.exists():
        raise RuntimeError(f"Edge failed to generate PDF: {res.stderr}")


def find_chapter_pages(doc: pymupdf.Document) -> dict[str, int]:
    """Finds the 1-based page number where each chapter heading appears."""
    import re
    found = {}
    search_targets = [
        ("ch-1", "Introduction"),
        ("ch-2", "Problem Statement and Objectives"),
        ("ch-3", "Functional and Non-Functional Requirements"),
        ("ch-4", "System Architecture"),
        ("ch-5", "Bangladesh-Specific Application Design"),
        ("ch-6", "Data Structure Design"),
        ("ch-7", "Algorithm Design"),
        ("ch-8", "Java Implementation"),
        ("ch-9", "Application Features"),
        ("ch-10", "Testing and Results"),
        ("ch-11", "Complexity Analysis"),
        ("ch-12", "Limitations and Future Improvements"),
        ("ch-13", "Conclusion"),
        ("ch-ref", "References and Technical Appendices"),
    ]
    for cid, heading in search_targets:
        for pno in range(2, len(doc)):  # skip cover (0) and TOC (1)
            txt = doc[pno].get_text("text")
            if cid == "ch-ref":
                if heading.lower() in txt.lower():
                    found[cid] = pno + 1
                    break
            else:
                num = cid.split("-")[1]
                if re.search(rf"chapter\s+{num}\s+{re.escape(heading)}", txt, re.I):
                    found[cid] = pno + 1
                    break
    return found


def stamp_headers_footers_and_outline(pdf_in: Path, pdf_out: Path, toc_pages: dict[str, int]):
    doc = pymupdf.open(str(pdf_in))
    total = len(doc)

    # Set PDF Sidebar Outline (Bookmarks)
    outline = [[1, "Cover Page", 1], [1, "Table of Contents", 2]]
    for cid, title in CHAPTERS_TOC:
        if cid in toc_pages:
            outline.append([1, title, toc_pages[cid]])
    doc.set_toc(outline)

    # Stamp clean running header and Page X of Y footer on pages 2..N (skip cover page index 0)
    for idx in range(1, total):
        page = doc[idx]
        rect = page.rect
        # Top subtle header rule + text
        page.draw_line(pymupdf.Point(51, 34), pymupdf.Point(rect.width - 51, 34), color=(0.88, 0.90, 0.92), width=0.6)
        page.insert_text(
            pymupdf.Point(51, 28),
            "RELIEFLINK BANGLADESH — BIC2214 Technical Project Report",
            fontsize=8,
            color=(0.45, 0.50, 0.55),
        )
        # Bottom subtle footer rule + page numbering
        y_line = rect.height - 34
        page.draw_line(pymupdf.Point(51, y_line), pymupdf.Point(rect.width - 51, y_line), color=(0.88, 0.90, 0.92), width=0.6)
        page.insert_text(
            pymupdf.Point(51, rect.height - 22),
            "Academic Simulation (Not an Official Government Portal)",
            fontsize=8,
            color=(0.45, 0.50, 0.55),
        )
        pg_label = f"Page {idx + 1} of {total}"
        page.insert_text(
            pymupdf.Point(rect.width - 102, rect.height - 22),
            pg_label,
            fontsize=8,
            color=(0.28, 0.49, 0.47),
        )

    doc.save(str(pdf_out), deflate=True)
    doc.close()


def generate_pdf():
    out_pdf = DELIV / "ReliefLink_Bangladesh_Technical_Report.pdf"
    with tempfile.TemporaryDirectory() as tmp:
        tmp_dir = Path(tmp)
        html_p1 = tmp_dir / "report_p1.html"
        pdf_p1 = tmp_dir / "report_p1.pdf"
        html_p1.write_text(build_report_html(None), encoding="utf-8")
        render_pdf_with_edge(html_p1, pdf_p1)

        doc1 = pymupdf.open(str(pdf_p1))
        toc_pages = find_chapter_pages(doc1)
        doc1.close()

        html_p2 = tmp_dir / "report_p2.html"
        pdf_p2 = tmp_dir / "report_p2.pdf"
        html_p2.write_text(build_report_html(toc_pages), encoding="utf-8")
        render_pdf_with_edge(html_p2, pdf_p2)

        stamp_headers_footers_and_outline(pdf_p2, out_pdf, toc_pages)
    print(f"Generated PDF: {out_pdf} (TOC pages: {toc_pages})")


# =============================================================================
# EDITABLE DOCX COMPANION GENERATOR
# =============================================================================

def set_cell_shading(cell, hex_color: str):
    shading = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{hex_color}"/>')
    cell._tc.get_or_add_tcPr().append(shading)


def add_docx_table(doc: Document, headers, rows, caption=None):
    if caption:
        cp = doc.add_paragraph()
        cp.paragraph_format.space_before = Pt(8)
        cp.paragraph_format.space_after = Pt(3)
        cp.paragraph_format.keep_with_next = True
        r = cp.add_run(caption)
        r.bold = True
        r.font.size = Pt(9.5)
        r.font.color.rgb = RGBColor(0x4F, 0x5B, 0x67)

    tbl = doc.add_table(rows=1 + len(rows), cols=len(headers))
    tbl.style = "Table Grid"
    tbl.alignment = WD_TABLE_ALIGNMENT.CENTER
    tbl.autofit = False

    col_widths_map = {
        2: [1.85, 4.85],
        3: [0.75 if headers[0] in ("ID", "#") else 1.65, 1.35 if headers[0] in ("ID", "#") else 4.25, 4.60 if headers[0] in ("ID", "#") else 0.80],
        4: [0.48, 1.75, 3.77, 0.70],
        5: [1.25, 1.35, 1.15, 0.95, 2.00],
    }
    widths = col_widths_map.get(len(headers))
    if widths:
        for row_obj in tbl.rows:
            for j, w_in in enumerate(widths):
                row_obj.cells[j].width = Inches(w_in)

    for j, h in enumerate(headers):
        cell = tbl.rows[0].cells[j]
        set_cell_shading(cell, "EDF4F2")
        p = cell.paragraphs[0]
        p.paragraph_format.space_before = Pt(2)
        p.paragraph_format.space_after = Pt(2)
        run = p.add_run(h)
        run.bold = True
        run.font.size = Pt(9)
        run.font.color.rgb = RGBColor(0x20, 0x2A, 0x35)

    for i, row in enumerate(rows):
        for j, val in enumerate(row):
            cell = tbl.rows[i + 1].cells[j]
            if i % 2 == 1:
                set_cell_shading(cell, "FAFBFD")
            p = cell.paragraphs[0]
            p.paragraph_format.space_before = Pt(2)
            p.paragraph_format.space_after = Pt(2)
            run = p.add_run(str(val))
            run.font.size = Pt(8.8)
            if str(val) == "PASS":
                run.bold = True
                run.font.color.rgb = RGBColor(0x2D, 0x6A, 0x4F)
            else:
                run.font.color.rgb = RGBColor(0x20, 0x2A, 0x35)


def add_docx_figure(doc: Document, img_path: Path, caption: str, width_in: float = 6.2):
    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.keep_with_next = True
    p.add_run().add_picture(str(img_path), width=Inches(width_in))

    cp = doc.add_paragraph()
    cp.alignment = WD_ALIGN_PARAGRAPH.CENTER
    cp.paragraph_format.space_after = Pt(10)
    r = cp.add_run(caption)
    r.italic = True
    r.font.size = Pt(9)
    r.font.color.rgb = RGBColor(0x4F, 0x5B, 0x67)


def add_page_number_field(run):
    fldChar1 = parse_xml(r'<w:fldChar %s w:fldCharType="begin"/>' % nsdecls("w"))
    instrText = parse_xml(r'<w:instrText %s xml:space="preserve"> PAGE </w:instrText>' % nsdecls("w"))
    fldChar2 = parse_xml(r'<w:fldChar %s w:fldCharType="separate"/>' % nsdecls("w"))
    fldChar3 = parse_xml(r'<w:fldChar %s w:fldCharType="end"/>' % nsdecls("w"))
    run._r.append(fldChar1)
    run._r.append(instrText)
    run._r.append(fldChar2)
    run._r.append(fldChar3)


def generate_docx():
    doc = Document()
    section = doc.sections[0]
    section.page_width = Inches(8.27)   # A4
    section.page_height = Inches(11.69)
    section.top_margin = Inches(0.85)
    section.bottom_margin = Inches(0.85)
    section.left_margin = Inches(0.78)
    section.right_margin = Inches(0.78)
    section.different_first_page_header_footer = True

    normal = doc.styles["Normal"]
    normal.font.name = "Calibri"
    normal.font.size = Pt(10.5)
    normal.font.color.rgb = RGBColor(0x20, 0x2A, 0x35)

    # Header & Footer on content pages
    hdr = section.header.paragraphs[0]
    hdr.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    hr = hdr.add_run("RELIEFLINK BANGLADESH — BIC2214 Technical Project Report")
    hr.font.size = Pt(8.5)
    hr.font.color.rgb = RGBColor(0x77, 0x81, 0x8D)

    ftr = section.footer.paragraphs[0]
    ftr.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    fr1 = ftr.add_run("Academic Simulation (Not an Official Government Portal)   |   Page ")
    fr1.font.size = Pt(8.5)
    fr1.font.color.rgb = RGBColor(0x77, 0x81, 0x8D)
    fr_pg = ftr.add_run()
    fr_pg.font.size = Pt(8.5)
    fr_pg.font.color.rgb = RGBColor(0x47, 0x7C, 0x78)
    add_page_number_field(fr_pg)

    # Cover Page
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(36)
    rk = p.add_run("BIC2214 – DATA STRUCTURES & ALGORITHMS · PROJECT 10")
    rk.bold = True
    rk.font.size = Pt(10)
    rk.font.color.rgb = RGBColor(0x47, 0x7C, 0x78)

    tp = doc.add_paragraph()
    tp.paragraph_format.space_after = Pt(4)
    rt = tp.add_run("RELIEFLINK BANGLADESH")
    rt.bold = True
    rt.font.size = Pt(26)
    rt.font.color.rgb = RGBColor(0x20, 0x2A, 0x35)

    sp = doc.add_paragraph()
    sp.paragraph_format.space_after = Pt(18)
    rs = sp.add_run("Bangladesh Disaster Relief Request & Distribution Management System")
    rs.font.size = Pt(14)
    rs.font.color.rgb = RGBColor(0x4F, 0x5B, 0x67)

    add_docx_table(doc, ["Field", "Details"], METADATA)

    dp = doc.add_paragraph()
    dp.paragraph_format.space_before = Pt(18)
    dr = dp.add_run(
        "Academic Simulation Disclaimer: ReliefLink Bangladesh is an educational university project developed for BIC2214 coursework. "
        "It is not affiliated with or operated by the Government of Bangladesh, DDM, BMD, BWDB, or BDRCS. "
        "All demonstration data is fictional and warning references are manually entered."
    )
    dr.font.size = Pt(9.5)
    dr.font.color.rgb = RGBColor(0x4F, 0x5B, 0x67)

    doc.add_page_break()

    # TOC overview page
    th = doc.add_heading("Table of Contents", level=1)
    th.runs[0].font.color.rgb = RGBColor(0x20, 0x2A, 0x35)
    note_p = doc.add_paragraph("Right-click and choose 'Update Field' in Word to insert live page numbers, or browse the chapter list below:")
    note_p.runs[0].font.size = Pt(9.5)
    note_p.runs[0].font.color.rgb = RGBColor(0x77, 0x81, 0x8D)
    for _, title in CHAPTERS_TOC:
        doc.add_paragraph(title, style="List Bullet")

    doc.add_page_break()

    def add_ch(title_text: str):
        h = doc.add_heading(title_text, level=1)
        h.runs[0].font.color.rgb = RGBColor(0x47, 0x7C, 0x78)

    # Chapters 1-13
    add_ch("Chapter 1 – Introduction")
    doc.add_paragraph(
        "ReliefLink Bangladesh is a full-stack, zero-dependency Java web application designed to simulate disaster relief request intake, "
        "urgency triage, supply inventory control, and distribution tracking tailored to Bangladesh's administrative hierarchy and hazard profile. "
        "Built exclusively with Java 21+ Standard Library (com.sun.net.httpserver.HttpServer), HTML5, CSS3, and Vanilla JavaScript, it demonstrates "
        "manual Data Structures and Algorithms without built-in Java collections."
    )
    doc.add_paragraph(
        "Bangladesh's deltaic geography exposes coastal polders (Satkhira, Khulna) to cyclones and storm surges, northeastern Haor basins (Sunamganj) "
        "to flash floods, riverine chars (Sirajganj) to riverbank erosion, and the Barind tract (Rajshahi) to drought and extreme heat. Local coordination "
        "categories (DDMC, UZDMC, UDMC, PDMC, CCDMC) are modeled strictly as administrative reporting labels."
    )

    doc.add_page_break()
    add_ch("Chapter 2 – Problem Statement and Objectives")
    doc.add_paragraph(
        "Emergency relief coordination requires solving priority inversion, preserving FIFO fairness within identical urgency tiers, preventing "
        "partial stock deduction or negative inventory on shortages, and maintaining searchable historical logs across both pending and completed dispatches."
    )
    for obj in [
        "Implement a manual Binary Max-Heap (ReliefRequestMaxHeap) with urgency and arrivalSequence ordering.",
        "Implement a manual Singly Linked List (DistributionHistory) with head and tail pointers for O(1) append.",
        "Implement a fixed-capacity Inventory Array (ReliefInventory, SupplyItem[100]) with negative-stock and duplicate-ID guards.",
        "Implement manual Linear Search (O(n)) and stable recursive Merge Sort (O(n log n)).",
        "Deliver a bilingual (EN / বাংলা), file-persistent local web application verified by 30 automated tests and live HTTP QA.",
    ]:
        doc.add_paragraph(obj, style="List Bullet")

    doc.add_page_break()
    add_ch("Chapter 3 – Functional and Non-Functional Requirements")
    add_docx_table(doc, ["ID", "Module", "Verified Capability"], FR_ROWS, "Table 1: Functional Requirements Specification")
    add_docx_table(doc, ["ID", "Attribute", "Enforcement"], NFR_ROWS, "Table 2: Non-Functional Requirements")

    doc.add_page_break()
    add_ch("Chapter 4 – System Architecture")
    doc.add_paragraph(
        "ReliefManagementServer binds strictly to 127.0.0.1:8080 and routes 10 GET pages, 10 POST actions (POST/Redirect/GET 303), "
        "and static /public/* assets. ReliefManagementService coordinates synchronized access to the three mandatory structures, while DataStore "
        "writes UTF-8 Base64 records atomically into data/*.dat."
    )
    add_docx_figure(doc, FIGURES_DIR / "fig01_system_architecture.png", "Figure 1: Overall Layered System Architecture of ReliefLink Bangladesh")

    doc.add_page_break()
    add_ch("Chapter 5 – Bangladesh-Specific Application Design")
    doc.add_paragraph(
        "AffectedArea models Division, District (Zila), Upazila, Local Government Type (Union Parishad / Pourashava / City Corporation), "
        "Union/Ward, and Locality Type (Village, Mahalla, Char, Haor, Hill, Coastal, Other). Twelve disaster categories are selectable manually, "
        "never auto-assigned by geography. No fourth persistent structure exists: AffectedArea is embedded inside ReliefRequest and preserved inside DistributionRecord."
    )
    add_docx_figure(doc, FIGURES_DIR / "fig02_bd_admin_hierarchy.png", "Figure 2: Bangladesh Administrative Location Hierarchy")

    doc.add_page_break()
    add_ch("Chapter 6 – Data Structure Design")
    doc.add_paragraph("ReliefRequestMaxHeap orders pending requests by urgencyLevel descending and arrivalSequence ascending.")
    add_docx_figure(doc, FIGURES_DIR / "fig04_max_heap_example.png", "Figure 4: Binary Max-Heap Priority Example")
    doc.add_paragraph("DistributionHistory tracks completed records using head and tail pointers for O(1) chronological append().")
    add_docx_figure(doc, FIGURES_DIR / "fig05_singly_linked_list.png", "Figure 5: Singly Linked List Distribution History", width_in=6.2)
    doc.add_paragraph("ReliefInventory manages up to 100 SupplyItem objects inside a fixed-capacity array with sequential search and negative-stock prevention.")
    add_docx_figure(doc, FIGURES_DIR / "fig06_inventory_array.png", "Figure 6: Fixed-Capacity SupplyItem[100] Inventory Array", width_in=6.2)

    doc.add_page_break()
    add_ch("Chapter 7 – Algorithm Design")
    doc.add_paragraph("LinearSearch scans snapshots of ReliefRequestMaxHeap and DistributionHistory in O(n) time across Area ID, case-insensitive Area Name, and Request ID.")
    add_docx_figure(doc, FIGURES_DIR / "fig07_linear_search_flow.png", "Figure 7: Linear Search Flow Across Pending and Completed Structures")
    doc.add_paragraph("MergeSort sorts DistributionHistory snapshots by affectedPopulation (ascending or descending) in O(n log n) time using a temp[] array and stable <= / >= comparisons.")
    add_docx_figure(doc, FIGURES_DIR / "fig08_merge_sort_tree.png", "Figure 8: Merge Sort Divide-and-Merge Process")

    doc.add_page_break()
    add_ch("Chapter 8 – Java Implementation")
    add_docx_table(doc, ["Java Class(es)", "Verified Responsibility"], CLASS_ROWS, "Table 3: Java Source Classes and Responsibilities")
    add_docx_figure(doc, FIGURES_DIR / "fig03_request_lifecycle.png", "Figure 3: Relief Request Lifecycle")
    add_docx_figure(doc, FIGURES_DIR / "fig09_distribution_workflow.png", "Figure 9: Synchronized Atomic Distribution Workflow")

    doc.add_page_break()
    add_ch("Chapter 9 – Application Features")
    doc.add_paragraph("All 10 web views render strictly from Java state with EN | বাংলা language switching and accessible modals.")
    for lbl, fn, cap in [
        ("10", "01-dashboard.png", "Dashboard Overview with Fictional Bangladesh Demo Data"),
        ("11", "02-affected-areas.png", "Affected Areas Table Showing Bangladesh Administrative Hierarchy"),
        ("12", "03-relief-requests.png", "Relief Request Management (Max-Heap Queue and Sticky Detail Panel)"),
        ("13", "04-distribution-management.png", "Distribution Management Console Inspecting Max-Heap Root"),
        ("14", "05-distribution-history-mergesort.png", "Distribution History Sorted Descending via Java Merge Sort"),
        ("15", "06-search-tracking.png", "Search and Tracking Page Executing Linear Search for AREA-004"),
    ]:
        add_docx_figure(doc, SHOTS_DIR / fn, f"Figure {lbl}: {cap}", width_in=6.0)

    doc.add_page_break()
    add_ch("Chapter 10 – Testing and Results")
    doc.add_paragraph("DsaTests.java executed 30 tests under javac 27.0.1.1 with 30 / 30 PASS, alongside live HTTP end-to-end verification on 127.0.0.1:8080.")
    add_docx_table(doc, ["#", "Test Case", "Verified Outcome", "Result"], TEST_ROWS, "Table 4: Automated DSA and Persistence Tests (DsaTests.java)")
    add_docx_table(doc, ["QA Scenario", "Observed Result", "Status"], QA_ROWS, "Table 5: Live HTTP QA Verification Summary")

    doc.add_page_break()
    add_ch("Chapter 11 – Complexity Analysis")
    add_docx_table(doc, ["Component", "Operation", "Time Complexity", "Space Complexity", "Implementation Basis"], COMPLEXITY_ROWS, "Table 6: Verified Time and Space Complexity")

    doc.add_page_break()
    add_ch("Chapter 12 – Limitations and Future Improvements")
    doc.add_paragraph("Current limitations include single-node local simulation without user authentication, full in-memory reload from flat .dat files, a 100-item inventory ceiling, and manual warning entries without live government API feeds. Future enhancements include role-based access for DDMC/UZDMC/UDMC operators, multi-depot transfers, and authorized read-only official alert integrations.")

    add_ch("Chapter 13 – Conclusion")
    doc.add_paragraph("ReliefLink Bangladesh demonstrates that custom Binary Max-Heap, Singly Linked List, Inventory Array, Linear Search, and Merge Sort implementations can power a polished, persistent, bilingual disaster-relief web application without third-party frameworks.")

    doc.add_page_break()
    add_ch("References and Appendices")
    for ref in [
        "Department of Disaster Management (DDM): https://ddm.gov.bd/",
        "DDM AWARE Disaster Information Platform: https://aware.ddm.gov.bd/",
        "Flood Forecasting and Warning Centre (FFWC), BWDB: https://ffwc.gov.bd/",
        "Bangladesh Red Crescent Society — CPP: https://bdrcs.org/cyclone-preparedness-programm-cpp/",
        "Cormen, T. H., Leiserson, C. E., Rivest, R. L., & Stein, C. Introduction to Algorithms (4th ed.). MIT Press.",
        "Oracle Java 21+ Standard Library Documentation (com.sun.net.httpserver.HttpServer).",
    ]:
        doc.add_paragraph(ref, style="List Bullet")

    doc.add_heading("Appendix A: Team Contribution Summary", level=2)
    add_docx_table(
        doc,
        ["Contributor", "Assigned Modules and Responsibilities"],
        [
            ("MD Aminur Rahman Eusha (1702400154)", "ReliefRequestMaxHeap, urgency + FIFO arrivalSequence tie-breaking, AffectedArea & ReliefRequest models, LinearSearch, and processNextRequest() co-development."),
            ("Marwan (1702300103)", "DistributionHistory linked list, DistributionRecord, ReliefInventory array, SupplyItem, stable MergeSort, and enterprise HTML/CSS/JS bilingual UI."),
            ("Joint", "ReliefManagementServer, Main, DataStore persistence, 30-case DsaTests suite, live HTTP QA verification, and academic documentation."),
        ],
        "Table 7: Team Contribution Summary",
    )

    doc.add_heading("Appendix B: Core Algorithm Pseudocode", level=2)
    cp = doc.add_paragraph()
    cr = cp.add_run(PSEUDOCODE_TEXT)
    cr.font.name = "Consolas"
    cr.font.size = Pt(8.5)

    out_docx = DELIV / "ReliefLink_Bangladesh_Technical_Report.docx"
    doc.save(str(out_docx))
    print(f"Generated DOCX: {out_docx}")


if __name__ == "__main__":
    generate_pdf()
    generate_docx()
