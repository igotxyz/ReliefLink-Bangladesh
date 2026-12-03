"""
Generates 9 crisp academic vector SVG diagrams in deliverables/assets/diagrams/
and renders 300-DPI PNG equivalents in deliverables/assets/figures/ via PyMuPDF.
Palette matches ReliefLink Bangladesh: Graphite #202A35, Muted Teal #477C78,
Soft Teal #EDF4F2, Muted Grey #77818D, Hairline #D6DBE2, Canvas #FFFFFF/#F7F8FA.
"""

from pathlib import Path
import html
import fitz  # PyMuPDF

ROOT = Path(__file__).resolve().parents[2]
DIAGRAMS_DIR = ROOT / "deliverables" / "assets" / "diagrams"
FIGURES_DIR = ROOT / "deliverables" / "assets" / "figures"

FONT = "Inter, Segoe UI, Arial, sans-serif"
MONO = "Consolas, Courier New, monospace"

C_TEXT = "#202A35"
C_MUTED = "#5A6572"
C_TEAL = "#477C78"
C_TEAL_BG = "#EDF4F2"
C_TEAL_BD = "#B8D4CE"
C_BORDER = "#CBD3DC"
C_SURFACE = "#FFFFFF"
C_SUBTLE = "#F7F8FA"
C_WARN_BG = "#FEF6F0"
C_WARN_BD = "#D88956"
C_CRIT_BG = "#FDF4F4"
C_CRIT_BD = "#C85D5D"
C_OK_BG = "#F1F7F4"
C_OK_BD = "#54866D"


def svg_wrap(width: int, height: int, inner: str) -> str:
    return f"""<svg xmlns="http://www.w3.org/2000/svg" width="{width}" height="{height}" viewBox="0 0 {width} {height}">
  <defs>
    <marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="{C_TEAL}"/>
    </marker>
    <marker id="arrow-muted" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="{C_MUTED}"/>
    </marker>
    <marker id="arrow-crit" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse">
      <path d="M 0 1 L 10 5 L 0 9 z" fill="{C_CRIT_BD}"/>
    </marker>
  </defs>
  <rect x="0" y="0" width="{width}" height="{height}" fill="{C_SURFACE}"/>
  {inner}
</svg>"""


def box(x, y, w, h, title, subtitle="", fill=C_SURFACE, stroke=C_BORDER, title_color=C_TEXT, rx=8, title_size=13):
    t_esc = html.escape(title)
    s_esc = html.escape(subtitle)
    cx = x + w / 2
    if subtitle:
        ty = y + h / 2 - 5
        sy = y + h / 2 + 13
        sub_el = f'<text x="{cx}" y="{sy}" text-anchor="middle" font-family="{FONT}" font-size="10.8" fill="{C_MUTED}">{s_esc}</text>'
    else:
        ty = y + h / 2 + 4
        sub_el = ""
    return (
        f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="{rx}" fill="{fill}" stroke="{stroke}" stroke-width="1.4"/>'
        f'<text x="{cx}" y="{ty}" text-anchor="middle" font-family="{FONT}" font-size="{title_size}" font-weight="600" fill="{title_color}">{t_esc}</text>'
        f'{sub_el}'
    )


def arrowhead(x1, y1, x2, y2, color=C_TEAL):
    import math
    ang = math.atan2(y2 - y1, x2 - x1)
    size = 7.5
    p1x = x2 - size * math.cos(ang - 0.45)
    p1y = y2 - size * math.sin(ang - 0.45)
    p2x = x2 - size * math.cos(ang + 0.45)
    p2y = y2 - size * math.sin(ang + 0.45)
    return f'<polygon points="{x2:.1f},{y2:.1f} {p1x:.1f},{p1y:.1f} {p2x:.1f},{p2y:.1f}" fill="{color}"/>'


def line_arrow(x1, y1, x2, y2, color=C_TEAL, marker="arrow", dashed=False):
    dash = ' stroke-dasharray="5,4"' if dashed else ""
    return (
        f'<line x1="{x1}" y1="{y1}" x2="{x2}" y2="{y2}" stroke="{color}" stroke-width="1.6"{dash}/>'
        + arrowhead(x1, y1, x2, y2, color)
    )


def poly_arrow(points, color=C_TEAL, marker="arrow", dashed=False):
    pts = " ".join(f"{x},{y}" for x, y in points)
    dash = ' stroke-dasharray="5,4"' if dashed else ""
    x1, y1 = points[-2]
    x2, y2 = points[-1]
    return (
        f'<polyline points="{pts}" fill="none" stroke="{color}" stroke-width="1.6"{dash}/>'
        + arrowhead(x1, y1, x2, y2, color)
    )


def build_fig01_architecture() -> str:
    parts = [
        box(240, 20, 420, 56, "Web Browser Client", "HTML5 + CSS3 (styles.css) + Vanilla JS (app.js)", C_SUBTLE, C_BORDER),
        line_arrow(450, 76, 450, 108),
        f'<text x="462" y="96" font-family="{FONT}" font-size="10.5" fill="{C_MUTED}">HTTP (127.0.0.1:8080, UTF-8, POST/Redirect/GET)</text>',
        box(150, 110, 600, 62, "ReliefManagementServer (com.sun.net.httpserver.HttpServer)", "10 GET Routes  |  10 POST Actions  |  256 KB Body Guard  |  Static /public/*", C_TEAL_BG, C_TEAL_BD, C_TEAL),
        line_arrow(310, 172, 220, 208),
        line_arrow(590, 172, 680, 208),
        box(70, 210, 290, 60, "HtmlRenderer", "Escaped UTF-8 Bilingual HTML (EN / বাংলা)", C_SURFACE, C_BORDER),
        box(460, 210, 360, 60, "ReliefManagementService (synchronized)", "Validation, Atomic Dispatch, Demo Loader", C_TEAL_BG, C_TEAL_BD, C_TEAL),
        line_arrow(460, 240, 362, 240, C_MUTED, "arrow-muted"),
        # 3 DSA structures
        line_arrow(540, 270, 170, 314),
        line_arrow(640, 270, 450, 314),
        line_arrow(740, 270, 730, 314),
        box(40, 316, 250, 64, "ReliefRequestMaxHeap", "Binary Max-Heap (Urgency + FIFO Seq)", C_SURFACE, C_TEAL),
        box(325, 316, 250, 64, "DistributionHistory", "Singly Linked List (head, tail, O(1) append)", C_SURFACE, C_TEAL),
        box(610, 316, 250, 64, "ReliefInventory", "Fixed SupplyItem[100] Array", C_SURFACE, C_TEAL),
        # 2 Algorithms + DataStore
        line_arrow(165, 380, 260, 418, C_MUTED, "arrow-muted"),
        line_arrow(450, 380, 310, 418, C_MUTED, "arrow-muted"),
        line_arrow(450, 380, 620, 418, C_MUTED, "arrow-muted"),
        box(120, 420, 320, 56, "LinearSearch (O(n))", "Pending Heap + History Linked List Scan", C_SUBTLE, C_BORDER),
        box(480, 420, 320, 56, "MergeSort (O(n log n))", "Stable Sort on Affected Population", C_SUBTLE, C_BORDER),
        # Persistence (routed cleanly outside algorithm boxes)
        poly_arrow([(40, 348), (22, 348), (22, 532), (58, 532)], C_TEAL, "arrow", dashed=True),
        line_arrow(450, 380, 450, 504, C_TEAL, "arrow", dashed=True),
        poly_arrow([(860, 348), (878, 348), (878, 532), (842, 532)], C_TEAL, "arrow", dashed=True),
        box(60, 506, 780, 54, "DataStore (UTF-8 Base64 Atomic File Persistence)", "pending-requests.dat  |  inventory.dat  |  distribution-history.dat  |  metadata.dat", C_OK_BG, C_OK_BD, C_TEXT),
    ]
    return svg_wrap(900, 580, "\n  ".join(parts))


def build_fig02_bd_hierarchy() -> str:
    parts = [
        box(280, 20, 340, 52, "Division (8 Divisions of Bangladesh)", "Dhaka, Chattogram, Rajshahi, Khulna, Barishal, Sylhet, Rangpur, Mymensingh", C_TEAL_BG, C_TEAL_BD, C_TEAL),
        line_arrow(450, 72, 450, 102),
        box(280, 104, 340, 50, "District (Zila)", "e.g., Satkhira, Sunamganj, Sirajganj, Rajshahi  [DDMC]", C_SURFACE, C_BORDER),
        line_arrow(450, 154, 450, 184),
        box(280, 186, 340, 50, "Upazila", "e.g., Shyamnagar, Tahirpur, Chauhali, Godagari  [UZDMC]", C_SURFACE, C_BORDER),
        line_arrow(360, 236, 170, 276),
        line_arrow(450, 236, 450, 276),
        line_arrow(540, 236, 730, 276),
        box(50, 278, 240, 54, "Union Parishad", "Rural Union + Ward  [UDMC]", C_SURFACE, C_TEAL),
        box(330, 278, 240, 54, "Pourashava", "Municipal Ward  [PDMC]", C_SURFACE, C_TEAL),
        box(610, 278, 240, 54, "City Corporation", "City Corporation Ward  [CCDMC]", C_SURFACE, C_TEAL),
        line_arrow(170, 332, 400, 370),
        line_arrow(450, 332, 450, 370),
        line_arrow(730, 332, 500, 370),
        box(120, 372, 660, 58, "Community Locality (Village / Mahalla / Char / Haor / Hill / Coastal)", "Stored inside AffectedArea embedded in ReliefRequest and preserved in DistributionRecord", C_SUBTLE, C_BORDER),
    ]
    return svg_wrap(900, 455, "\n  ".join(parts))


def build_fig03_lifecycle() -> str:
    parts = [
        box(30, 30, 185, 56, "1. Register Area", "New AREA-XXX or Existing ID", C_SUBTLE, C_BORDER),
        line_arrow(215, 58, 252, 58),
        box(254, 30, 195, 56, "2. Create Request", "Assign Urgency (1-5) + Seq", C_SURFACE, C_BORDER),
        line_arrow(449, 58, 486, 58),
        box(488, 30, 195, 56, "3. Max-Heap Insert", "heapifyUp() -> O(log n)", C_TEAL_BG, C_TEAL_BD, C_TEAL),
        line_arrow(683, 58, 720, 58),
        box(722, 30, 150, 56, "4. Peek Root", "peekMax() -> O(1)", C_SURFACE, C_TEAL),
        line_arrow(797, 86, 797, 134),
        box(675, 136, 197, 56, "5. Stock Check", "available >= requested ?", C_WARN_BG, C_WARN_BD),
        # Sufficient branch
        line_arrow(675, 164, 515, 164, C_OK_BD, "arrow"),
        f'<text x="595" y="155" text-anchor="middle" font-family="{FONT}" font-size="11" font-weight="600" fill="{C_OK_BD}">Sufficient</text>',
        box(280, 136, 233, 56, "6a. Deduct & Append", "deductStock() + O(1) append()", C_OK_BG, C_OK_BD),
        line_arrow(280, 164, 215, 164, C_OK_BD, "arrow"),
        box(30, 136, 183, 56, "7a. Completed", "Persisted in .dat files", C_OK_BG, C_OK_BD),
        # Insufficient branch
        line_arrow(797, 192, 797, 240, C_CRIT_BD, "arrow-crit"),
        f'<text x="842" y="220" text-anchor="middle" font-family="{FONT}" font-size="11" font-weight="600" fill="{C_CRIT_BD}">Shortage</text>',
        box(520, 242, 352, 56, "6b. Zero Deduction & Reinsert Request", "Restored to Max-Heap with original arrivalSequence", C_CRIT_BG, C_CRIT_BD),
        line_arrow(520, 270, 462, 270, C_TEAL, "arrow", dashed=True),
        box(220, 242, 240, 56, "Replenish Stock & Retry", "replenishStock() -> Re-check", C_SURFACE, C_BORDER),
        poly_arrow([(340, 242), (340, 214), (740, 214), (740, 194)], C_TEAL, "arrow", dashed=True),
    ]
    return svg_wrap(900, 320, "\n  ".join(parts))


def build_fig04_max_heap() -> str:
    # Tree nodes
    parts = [
        # edges
        f'<line x1="450" y1="74" x2="250" y2="128" stroke="{C_BORDER}" stroke-width="1.8"/>',
        f'<line x1="450" y1="74" x2="650" y2="128" stroke="{C_BORDER}" stroke-width="1.8"/>',
        f'<line x1="250" y1="184" x2="140" y2="238" stroke="{C_BORDER}" stroke-width="1.8"/>',
        f'<line x1="250" y1="184" x2="360" y2="238" stroke="{C_BORDER}" stroke-width="1.8"/>',
        f'<line x1="650" y1="184" x2="560" y2="238" stroke="{C_BORDER}" stroke-width="1.8"/>',
        # nodes
        box(325, 20, 250, 56, "heap[0] · REQ-0004 (Root)", "Urgency: 5 (Critical)  |  Seq: #4", C_CRIT_BG, C_CRIT_BD, C_TEXT),
        box(130, 128, 240, 56, "heap[1] · REQ-0005", "Urgency: 5 (Critical)  |  Seq: #5", C_CRIT_BG, C_CRIT_BD, C_TEXT),
        box(530, 128, 240, 56, "heap[2] · REQ-0006", "Urgency: 4 (High)  |  Seq: #6", C_WARN_BG, C_WARN_BD, C_TEXT),
        box(35, 238, 210, 54, "heap[3] · REQ-0007", "Urgency: 4  |  Seq: #7", C_WARN_BG, C_WARN_BD, C_TEXT),
        box(260, 238, 210, 54, "heap[4] · REQ-0008", "Urgency: 4  |  Seq: #8", C_WARN_BG, C_WARN_BD, C_TEXT),
        box(485, 238, 210, 54, "heap[5] · REQ-0009", "Urgency: 3  |  Seq: #9", C_TEAL_BG, C_TEAL_BD, C_TEXT),
        # Backing array bar
        f'<text x="40" y="330" font-family="{FONT}" font-size="12" font-weight="600" fill="{C_TEXT}">Backing Array Representation (heap[]):</text>',
    ]
    labels = ["[0] REQ-0004 (5,#4)", "[1] REQ-0005 (5,#5)", "[2] REQ-0006 (4,#6)", "[3] REQ-0007 (4,#7)", "[4] REQ-0008 (4,#8)", "[5] REQ-0009 (3,#9)"]
    x0 = 40
    cw = 136
    for i, lbl in enumerate(labels):
        cx = x0 + i * cw
        bg = C_TEAL_BG if i == 0 else C_SUBTLE
        bd = C_TEAL if i == 0 else C_BORDER
        parts.append(f'<rect x="{cx}" y="342" width="{cw}" height="34" fill="{bg}" stroke="{bd}" stroke-width="1.2"/>')
        parts.append(f'<text x="{cx + cw/2}" y="363" text-anchor="middle" font-family="{MONO}" font-size="10.2" fill="{C_TEXT}">{html.escape(lbl)}</text>')
    parts.append(f'<text x="40" y="398" font-family="{FONT}" font-size="11" fill="{C_MUTED}">Comparator Rule: Higher urgencyLevel wins; equal urgency breaks ties by smaller arrivalSequence (FIFO).</text>')
    return svg_wrap(900, 420, "\n  ".join(parts))


def build_fig05_linked_list() -> str:
    parts = [
        box(30, 35, 86, 38, "head", "", C_TEAL_BG, C_TEAL_BD, C_TEAL, rx=6, title_size=12.5),
        line_arrow(116, 54, 152, 54),
        # Node 1
        f'<rect x="154" y="25" width="185" height="62" rx="8" fill="{C_SURFACE}" stroke="{C_TEAL}" stroke-width="1.4"/>',
        f'<line x1="304" y1="25" x2="304" y2="87" stroke="{C_BORDER}" stroke-width="1.2"/>',
        f'<text x="229" y="49" text-anchor="middle" font-family="{FONT}" font-size="12" font-weight="600" fill="{C_TEXT}">DIST-0001 (Chauhali)</text>',
        f'<text x="229" y="68" text-anchor="middle" font-family="{FONT}" font-size="10.5" fill="{C_MUTED}">Pop: 6,200 | Dry Food</text>',
        f'<text x="321" y="60" text-anchor="middle" font-family="{MONO}" font-size="10.5" fill="{C_TEAL}">next</text>',
        line_arrow(339, 54, 376, 54),
        # Node 2
        f'<rect x="378" y="25" width="185" height="62" rx="8" fill="{C_SURFACE}" stroke="{C_TEAL}" stroke-width="1.4"/>',
        f'<line x1="528" y1="25" x2="528" y2="87" stroke="{C_BORDER}" stroke-width="1.2"/>',
        f'<text x="453" y="49" text-anchor="middle" font-family="{FONT}" font-size="12" font-weight="600" fill="{C_TEXT}">DIST-0002 (Tahirpur)</text>',
        f'<text x="453" y="68" text-anchor="middle" font-family="{FONT}" font-size="10.5" fill="{C_MUTED}">Pop: 9,400 | Rice</text>',
        f'<text x="545" y="60" text-anchor="middle" font-family="{MONO}" font-size="10.5" fill="{C_TEAL}">next</text>',
        line_arrow(563, 54, 600, 54),
        # Node 3
        f'<rect x="602" y="25" width="195" height="62" rx="8" fill="{C_SURFACE}" stroke="{C_TEAL}" stroke-width="1.4"/>',
        f'<line x1="762" y1="25" x2="762" y2="87" stroke="{C_BORDER}" stroke-width="1.2"/>',
        f'<text x="682" y="49" text-anchor="middle" font-family="{FONT}" font-size="12" font-weight="600" fill="{C_TEXT}">DIST-0003 (Shyamnagar)</text>',
        f'<text x="682" y="68" text-anchor="middle" font-family="{FONT}" font-size="10.5" fill="{C_MUTED}">Pop: 14,800 | Hygiene</text>',
        f'<text x="779" y="60" text-anchor="middle" font-family="{MONO}" font-size="10.5" fill="{C_TEAL}">next</text>',
        line_arrow(797, 54, 832, 54, C_MUTED, "arrow-muted"),
        f'<text x="860" y="59" text-anchor="middle" font-family="{MONO}" font-size="12" font-weight="600" fill="{C_MUTED}">null</text>',
        # Tail pointer
        box(646, 128, 108, 38, "tail (O(1))", "", C_TEAL_BG, C_TEAL_BD, C_TEAL, rx=6, title_size=12),
        line_arrow(700, 128, 700, 89),
        f'<text x="40" y="152" font-family="{FONT}" font-size="11" fill="{C_MUTED}">size = 3  |  append() updates tail.next and tail in O(1)  |  toArray() traverses head -> tail in O(n)</text>',
    ]
    return svg_wrap(900, 185, "\n  ".join(parts))


def build_fig06_inventory_array() -> str:
    cells = [
        ("0", "SUP-001", "Water 2,500L", False),
        ("1", "SUP-002", "Rice 1,800kg", False),
        ("2", "SUP-003", "DryFood 650", False),
        ("3", "SUP-005", "PurifTab 85", True),
        ("4", "SUP-008", "Tarpaulin 35", True),
        ("5", "SUP-010", "ShelterKit 18", True),
        ("6..11", "...", "6 more items", False),
        ("12..99", "null", "Free slots (88)", None),
    ]
    parts = [f'<text x="30" y="30" font-family="{FONT}" font-size="12.5" font-weight="600" fill="{C_TEXT}">ReliefInventory: SupplyItem[100] Fixed-Capacity Array (Demo state: size = 12, capacity = 100)</text>']
    x0 = 30
    cw = 105
    for idx, (slot, sid, desc, is_low) in enumerate(cells):
        cx = x0 + idx * cw
        if is_low is True:
            bg, bd, sc = C_CRIT_BG, C_CRIT_BD, C_CRIT_BD
        elif is_low is False:
            bg, bd, sc = C_OK_BG, C_OK_BD, C_TEXT
        else:
            bg, bd, sc = C_SUBTLE, C_BORDER, C_MUTED
        parts.append(f'<rect x="{cx}" y="48" width="{cw}" height="74" fill="{bg}" stroke="{bd}" stroke-width="1.2"/>')
        parts.append(f'<text x="{cx + cw/2}" y="66" text-anchor="middle" font-family="{MONO}" font-size="10.5" fill="{C_MUTED}">idx [{slot}]</text>')
        parts.append(f'<text x="{cx + cw/2}" y="86" text-anchor="middle" font-family="{MONO}" font-size="11" font-weight="600" fill="{sc}">{html.escape(sid)}</text>')
        parts.append(f'<text x="{cx + cw/2}" y="106" text-anchor="middle" font-family="{FONT}" font-size="10" fill="{C_MUTED}">{html.escape(desc)}</text>')
    parts.append(f'<text x="30" y="148" font-family="{FONT}" font-size="11" fill="{C_MUTED}">Red slots indicate lowStockCheck() alerts (availableQuantity &lt;= minimumStockLevel). Negative stock and duplicate IDs are rejected.</text>')
    return svg_wrap(900, 170, "\n  ".join(parts))


def build_fig07_linear_search() -> str:
    parts = [
        box(28, 82, 178, 62, "Search Query", "Area ID / Name / Request ID", C_TEAL_BG, C_TEAL_BD, C_TEAL),
        line_arrow(206, 100, 248, 64),
        line_arrow(206, 126, 248, 162),
        box(250, 28, 288, 68, "1. Scan Pending Heap Snapshot", "heap.toArray() sequential loop O(p)", C_SURFACE, C_BORDER),
        box(250, 130, 288, 68, "2. Scan Completed History Nodes", "history.toArray() sequential loop O(h)", C_SURFACE, C_BORDER),
        line_arrow(538, 62, 588, 100),
        line_arrow(538, 164, 588, 126),
        f'<rect x="590" y="70" width="282" height="86" rx="8" fill="{C_OK_BG}" stroke="{C_OK_BD}" stroke-width="1.3"/>',
        f'<text x="731" y="96" text-anchor="middle" font-family="{FONT}" font-size="12.5" font-weight="600" fill="{C_TEXT}">SearchResult (O(n))</text>',
        f'<text x="731" y="118" text-anchor="middle" font-family="{FONT}" font-size="10.5" fill="{C_MUTED}">matchedArea + pendingMatches[]</text>',
        f'<text x="731" y="136" text-anchor="middle" font-family="{FONT}" font-size="10.5" fill="{C_MUTED}">+ completedMatches[]</text>',
        f'<text x="28" y="226" font-family="{FONT}" font-size="11" fill="{C_MUTED}">Two-pass counting and exact-sized array allocation avoids ArrayList; Area Name matches case-insensitively.</text>',
    ]
    return svg_wrap(900, 245, "\n  ".join(parts))


def build_fig08_merge_sort() -> str:
    parts = [
        f'<text x="450" y="24" text-anchor="middle" font-family="{FONT}" font-size="12.5" font-weight="600" fill="{C_TEXT}">MergeSort.sortHistoryByPopulation() — Divide &amp; Stable Merge Trace (Demo + QA Example)</text>',
        box(240, 40, 420, 42, "Snapshot: [6,200 (D1),  9,400 (D2),  14,800 (D3),  4,100 (QA)]", "", C_SUBTLE, C_BORDER, C_TEXT, title_size=11.5),
        line_arrow(360, 82, 230, 114, C_MUTED, "arrow-muted"),
        line_arrow(540, 82, 670, 114, C_MUTED, "arrow-muted"),
        box(95, 116, 270, 40, "Left: [6,200,  9,400]", "", C_SURFACE, C_BORDER, C_TEXT, title_size=11.5),
        box(535, 116, 270, 40, "Right: [14,800,  4,100]", "", C_SURFACE, C_BORDER, C_TEXT, title_size=11.5),
        line_arrow(170, 156, 110, 186, C_MUTED, "arrow-muted"),
        line_arrow(290, 156, 350, 186, C_MUTED, "arrow-muted"),
        line_arrow(610, 156, 550, 186, C_MUTED, "arrow-muted"),
        line_arrow(730, 156, 790, 186, C_MUTED, "arrow-muted"),
        box(40, 188, 140, 36, "[6,200]", "", C_TEAL_BG, C_TEAL_BD, C_TEAL, title_size=11.5),
        box(280, 188, 140, 36, "[9,400]", "", C_TEAL_BG, C_TEAL_BD, C_TEAL, title_size=11.5),
        box(480, 188, 140, 36, "[14,800]", "", C_TEAL_BG, C_TEAL_BD, C_TEAL, title_size=11.5),
        box(720, 188, 140, 36, "[4,100]", "", C_TEAL_BG, C_TEAL_BD, C_TEAL, title_size=11.5),
        line_arrow(110, 224, 175, 256),
        line_arrow(350, 224, 285, 256),
        line_arrow(550, 224, 615, 256),
        line_arrow(790, 224, 725, 256),
        box(95, 258, 270, 40, "Merged: [6,200,  9,400]", "", C_OK_BG, C_OK_BD, C_TEXT, title_size=11.5),
        box(535, 258, 270, 40, "Merged: [4,100,  14,800]", "", C_OK_BG, C_OK_BD, C_TEXT, title_size=11.5),
        line_arrow(230, 298, 360, 330),
        line_arrow(670, 298, 540, 330),
        box(220, 332, 460, 44, "Final Sorted Output: [4,100,  6,200,  9,400,  14,800]", "O(n log n) time, O(n) temp[] space, stable (<= / >=)", C_TEAL_BG, C_TEAL_BD, C_TEAL, title_size=12),
    ]
    return svg_wrap(900, 395, "\n  ".join(parts))


def build_fig09_workflow() -> str:
    parts = [
        box(25, 24, 195, 56, "1. Review Peak Request", "peekMax() & expectedRemaining", C_SURFACE, C_BORDER),
        line_arrow(220, 52, 255, 52),
        box(257, 24, 195, 56, "2. Confirmation Modal", "Admin verifies distribution point", C_SURFACE, C_BORDER),
        line_arrow(452, 52, 487, 52),
        box(489, 24, 215, 56, "3. processNextRequest()", "synchronized + removeMax()", C_TEAL_BG, C_TEAL_BD, C_TEAL),
        line_arrow(704, 52, 740, 52),
        box(742, 24, 134, 56, "4. Check Stock", "checkAvailability()", C_WARN_BG, C_WARN_BD),
        line_arrow(809, 80, 809, 126),
        # Sufficient left
        box(510, 128, 366, 56, "5a. Sufficient Stock -> Atomic Success", "deductStock() -> append(DIST-XXXX) -> saveAll()", C_OK_BG, C_OK_BD),
        # Shortage bottom
        line_arrow(742, 66, 440, 148, C_CRIT_BD, "arrow-crit"),
        box(25, 128, 415, 56, "5b. Insufficient Stock -> Safe Rollback", "0 deduction, 0 history; heap.insert(req) preserves Seq #", C_CRIT_BG, C_CRIT_BD),
    ]
    return svg_wrap(900, 210, "\n  ".join(parts))


def main():
    DIAGRAMS_DIR.mkdir(parents=True, exist_ok=True)
    FIGURES_DIR.mkdir(parents=True, exist_ok=True)

    specs = [
        ("fig01_system_architecture", build_fig01_architecture),
        ("fig02_bd_admin_hierarchy", build_fig02_bd_hierarchy),
        ("fig03_request_lifecycle", build_fig03_lifecycle),
        ("fig04_max_heap_example", build_fig04_max_heap),
        ("fig05_singly_linked_list", build_fig05_linked_list),
        ("fig06_inventory_array", build_fig06_inventory_array),
        ("fig07_linear_search_flow", build_fig07_linear_search),
        ("fig08_merge_sort_tree", build_fig08_merge_sort),
        ("fig09_distribution_workflow", build_fig09_workflow),
    ]

    for name, builder in specs:
        svg_path = DIAGRAMS_DIR / f"{name}.svg"
        png_path = FIGURES_DIR / f"{name}.png"
        svg_text = builder()
        svg_path.write_text(svg_text, encoding="utf-8")

        doc = fitz.open(str(svg_path))
        page = doc[0]
        pix = page.get_pixmap(dpi=250, alpha=False)
        pix.save(str(png_path))
        doc.close()
        print(f"Generated {svg_path.name} + {png_path.name} ({pix.width}x{pix.height})")


if __name__ == "__main__":
    main()
