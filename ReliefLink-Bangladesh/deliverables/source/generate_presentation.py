"""
Generates deliverables/ReliefLink_Bangladesh_Presentation.pptx (16 slides, 16:9 widescreen)
using python-pptx with native editable PowerPoint vector diagrams, tables, and
genuine application screenshots matching the ReliefLink Bangladesh SaaS palette.
"""

from pathlib import Path
from PIL import Image
from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE, MSO_CONNECTOR

ROOT = Path(__file__).resolve().parents[2]
DELIV = ROOT / "deliverables"
SHOTS_DIR = DELIV / "assets" / "screenshots"

# Design Palette (matches ReliefLink Bangladesh web UI)
BG_CANVAS = RGBColor(0xF7, 0xF8, 0xFA)
WHITE = RGBColor(0xFF, 0xFF, 0xFF)
GRAPHITE = RGBColor(0x20, 0x2A, 0x35)
SLATE = RGBColor(0x52, 0x5E, 0x6B)
MUTED = RGBColor(0x77, 0x81, 0x8D)
BORDER = RGBColor(0xDC, 0xE2, 0xE8)
TEAL = RGBColor(0x47, 0x7C, 0x78)
TEAL_SOFT = RGBColor(0xED, 0xF4, 0xF2)
TEAL_BD = RGBColor(0xB8, 0xD4, 0xCE)
AMBER = RGBColor(0xD8, 0x89, 0x56)
AMBER_SOFT = RGBColor(0xFE, 0xF6, 0xF0)
RED = RGBColor(0xC8, 0x5D, 0x5D)
RED_SOFT = RGBColor(0xFD, 0xF4, 0xF4)
GREEN = RGBColor(0x54, 0x86, 0x6D)
GREEN_SOFT = RGBColor(0xF1, 0xF7, 0xF4)

FONT = "Calibri"


def set_bg(slide, color=BG_CANVAS):
    bg = slide.background
    fill = bg.fill
    fill.solid()
    fill.fore_color.rgb = color


def add_header(slide, section_label: str, title: str, slide_num: int):
    # Subtle top accent bar
    bar = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(13.333), Inches(0.06))
    bar.fill.solid()
    bar.fill.fore_color.rgb = TEAL
    bar.line.fill.background()

    # Section kicker
    tb_k = slide.shapes.add_textbox(Inches(0.65), Inches(0.32), Inches(10.0), Inches(0.28))
    tf_k = tb_k.text_frame
    tf_k.margin_left = tf_k.margin_top = tf_k.margin_right = tf_k.margin_bottom = 0
    pk = tf_k.paragraphs[0]
    rk = pk.add_run()
    rk.text = section_label.upper()
    rk.font.name = FONT
    rk.font.size = Pt(10.5)
    rk.font.bold = True
    rk.font.color.rgb = TEAL

    # Slide title
    tb_t = slide.shapes.add_textbox(Inches(0.65), Inches(0.58), Inches(11.5), Inches(0.55))
    tf_t = tb_t.text_frame
    tf_t.margin_left = tf_t.margin_top = tf_t.margin_right = tf_t.margin_bottom = 0
    pt = tf_t.paragraphs[0]
    rt = pt.add_run()
    rt.text = title
    rt.font.name = FONT
    rt.font.size = Pt(24)
    rt.font.bold = True
    rt.font.color.rgb = GRAPHITE

    # Thin hairline divider
    div = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0.65), Inches(1.18), Inches(12.03), Inches(0.015))
    div.fill.solid()
    div.fill.fore_color.rgb = BORDER
    div.line.fill.background()

    # Footer (two aligned boxes so slide numbers never depend on spaces)
    tb_f = slide.shapes.add_textbox(Inches(0.65), Inches(7.08), Inches(9.5), Inches(0.28))
    tf_f = tb_f.text_frame
    tf_f.margin_left = tf_f.margin_top = tf_f.margin_right = tf_f.margin_bottom = 0
    pf = tf_f.paragraphs[0]
    rf1 = pf.add_run()
    rf1.text = "ReliefLink Bangladesh  ·  BIC2214 Data Structures & Algorithms"
    rf1.font.name = FONT
    rf1.font.size = Pt(9.5)
    rf1.font.color.rgb = MUTED

    tb_n = slide.shapes.add_textbox(Inches(10.8), Inches(7.08), Inches(1.88), Inches(0.28))
    tf_n = tb_n.text_frame
    tf_n.margin_left = tf_n.margin_top = tf_n.margin_right = tf_n.margin_bottom = 0
    pn = tf_n.paragraphs[0]
    pn.alignment = PP_ALIGN.RIGHT
    rn = pn.add_run()
    rn.text = f"{slide_num} / 16"
    rn.font.name = FONT
    rn.font.size = Pt(9.5)
    rn.font.bold = True
    rn.font.color.rgb = MUTED


def add_box(slide, x, y, w, h, title, body="", fill_color=WHITE, border_color=BORDER, title_color=GRAPHITE, title_size=13, body_size=11, align=PP_ALIGN.LEFT):
    shape = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(x), Inches(y), Inches(w), Inches(h))
    shape.adjustments[0] = 0.06
    shape.fill.solid()
    shape.fill.fore_color.rgb = fill_color
    shape.line.color.rgb = border_color
    shape.line.width = Pt(1.1)

    tf = shape.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = MSO_ANCHOR.MIDDLE
    tf.margin_left = Inches(0.14)
    tf.margin_right = Inches(0.14)
    tf.margin_top = Inches(0.08)
    tf.margin_bottom = Inches(0.08)

    p1 = tf.paragraphs[0]
    p1.alignment = align
    r1 = p1.add_run()
    r1.text = title
    r1.font.name = FONT
    r1.font.size = Pt(title_size)
    r1.font.bold = True
    r1.font.color.rgb = title_color

    if body:
        p2 = tf.add_paragraph()
        p2.alignment = align
        p2.space_before = Pt(3)
        r2 = p2.add_run()
        r2.text = body
        r2.font.name = FONT
        r2.font.size = Pt(body_size)
        r2.font.color.rgb = SLATE
    return shape


def add_line(slide, x1, y1, x2, y2, color=MUTED, width_pt=1.4):
    conn = slide.shapes.add_connector(MSO_CONNECTOR.STRAIGHT, Inches(x1), Inches(y1), Inches(x2), Inches(y2))
    conn.line.color.rgb = color
    conn.line.width = Pt(width_pt)
    return conn


def add_arrow_right(slide, x, y, w=0.32, h=0.22, color=TEAL):
    arr = slide.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, Inches(x), Inches(y), Inches(w), Inches(h))
    arr.fill.solid()
    arr.fill.fore_color.rgb = color
    arr.line.fill.background()
    return arr


def add_arrow_down(slide, x, y, w=0.22, h=0.28, color=TEAL):
    arr = slide.shapes.add_shape(MSO_SHAPE.DOWN_ARROW, Inches(x), Inches(y), Inches(w), Inches(h))
    arr.fill.solid()
    arr.fill.fore_color.rgb = color
    arr.line.fill.background()
    return arr


def add_text_block(slide, x, y, w, h, heading, bullets, heading_size=14, bullet_size=12.5):
    tb = slide.shapes.add_textbox(Inches(x), Inches(y), Inches(w), Inches(h))
    tf = tb.text_frame
    tf.word_wrap = True
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0

    p0 = tf.paragraphs[0]
    r0 = p0.add_run()
    r0.text = heading
    r0.font.name = FONT
    r0.font.size = Pt(heading_size)
    r0.font.bold = True
    r0.font.color.rgb = GRAPHITE

    for b in bullets:
        p = tf.add_paragraph()
        p.space_before = Pt(7)
        r = p.add_run()
        r.text = f"•  {b}"
        r.font.name = FONT
        r.font.size = Pt(bullet_size)
        r.font.color.rgb = SLATE
    return tb


def build_presentation():
    prs = Presentation()
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)
    blank = prs.slide_layouts[6]

    # =========================================================================
    # SLIDE 1 — TITLE
    # =========================================================================
    s1 = prs.slides.add_slide(blank)
    set_bg(s1, BG_CANVAS)
    top_bar = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(0), Inches(0), Inches(13.333), Inches(0.1))
    top_bar.fill.solid()
    top_bar.fill.fore_color.rgb = TEAL
    top_bar.line.fill.background()

    add_box(s1, 0.85, 1.05, 3.6, 0.36, "BIC2214 – DATA STRUCTURES & ALGORITHMS", "", TEAL_SOFT, TEAL_BD, TEAL, title_size=10.5, align=PP_ALIGN.CENTER)

    tb1 = s1.shapes.add_textbox(Inches(0.85), Inches(1.65), Inches(11.6), Inches(1.5))
    tf1 = tb1.text_frame
    tf1.word_wrap = True
    p1 = tf1.paragraphs[0]
    r1 = p1.add_run()
    r1.text = "ReliefLink Bangladesh"
    r1.font.name = FONT
    r1.font.size = Pt(42)
    r1.font.bold = True
    r1.font.color.rgb = GRAPHITE

    p2 = tf1.add_paragraph()
    p2.space_before = Pt(6)
    r2 = p2.add_run()
    r2.text = "Bangladesh Disaster Relief Request & Distribution Management System"
    r2.font.name = FONT
    r2.font.size = Pt(20)
    r2.font.color.rgb = SLATE

    add_box(s1, 0.85, 3.55, 5.6, 1.98,
            "Submitted By",
            "Student 1: MD Aminur Rahman Eusha (ID: 1702400154)\nStudent 2: Marwan (ID: 1702300103)",
            WHITE, BORDER, TEAL, title_size=13, body_size=13)
    add_box(s1, 6.75, 3.55, 5.7, 1.98,
            "Academic Metadata",
            "Institution: [INSTITUTION NAME]\nDepartment: [DEPARTMENT NAME]\nSubmitted To: [INSTRUCTOR NAME]\nDate: [DATE]",
            WHITE, BORDER, TEAL, title_size=13, body_size=12.5)

    add_box(s1, 0.85, 5.85, 11.6, 0.72,
            "Academic Simulation Notice",
            "Pure Java 21+ Standard Library implementation with custom DSA structures. Not an official Government of Bangladesh portal.",
            TEAL_SOFT, TEAL_BD, TEAL, title_size=11, body_size=11)

    # =========================================================================
    # SLIDE 2 — BANGLADESH CONTEXT
    # =========================================================================
    s2 = prs.slides.add_slide(blank)
    set_bg(s2)
    add_header(s2, "Bangladesh Context", "Multi-Hazard Disaster Response Across Distinct Regions", 2)

    hazards = [
        ("Cyclones & Storm Surges", "Coastal belts (e.g., Satkhira, Khulna) require saline-free water, tarpaulins, and hygiene kits.", RED_SOFT, RED),
        ("Monsoon & Riverine Floods", "Major basin inundation demands sustained dry food, rice, and shelter support.", TEAL_SOFT, TEAL_BD),
        ("Haor Flash Floods", "Northeastern basins (e.g., Sunamganj) face sudden road isolation and boat-only access.", TEAL_SOFT, TEAL_BD),
        ("Riverbank Erosion", "Char communities (e.g., Sirajganj) lose homes rapidly, requiring shelter kits and blankets.", AMBER_SOFT, AMBER),
        ("Drought & Extreme Heat", "Northwestern Barind tracts (e.g., Rajshahi) face severe water depletion and ORS needs.", AMBER_SOFT, AMBER),
        ("Landslides & Severe Weather", "Hilly districts (e.g., Bandarban) and nationwide lightning/earthquake incidents.", WHITE, BORDER),
    ]
    for idx, (ht, hb, bgc, bdc) in enumerate(hazards):
        col = idx % 3
        row = idx // 3
        add_box(s2, 0.65 + col * 4.1, 1.55 + row * 2.45, 3.85, 2.15, ht, hb, bgc, bdc, GRAPHITE, 14, 12)

    # =========================================================================
    # SLIDE 3 — PROBLEM STATEMENT
    # =========================================================================
    s3 = prs.slides.add_slide(blank)
    set_bg(s3)
    add_header(s3, "Problem Statement", "Core Coordination & Data-Structure Challenges", 3)

    probs = [
        ("1. Priority Inversion", "Standard FIFO queues delay Critical (5) life-saving requests behind earlier Low-priority (2) submissions.", RED_SOFT, RED),
        ("2. Tie-Breaking Fairness", "Equal-urgency requests must follow strict arrival order so earlier communities are never starved.", AMBER_SOFT, AMBER),
        ("3. Unsafe Stock Deduction", "Non-atomic dispatches risk partial deductions or negative inventory balances when supplies run short.", WHITE, BORDER),
        ("4. Fragmented Reporting", "Completed records must stay searchable by Area ID/Name and sortable by affected population without extra registries.", TEAL_SOFT, TEAL_BD),
    ]
    for i, (pt, pb, bgc, bdc) in enumerate(probs):
        add_box(s3, 0.65 + (i % 2) * 6.15, 1.55 + (i // 2) * 2.45, 5.88, 2.15, pt, pb, bgc, bdc, GRAPHITE, 15, 12.5)

    # =========================================================================
    # SLIDE 4 — OBJECTIVES AND SCOPE
    # =========================================================================
    s4 = prs.slides.add_slide(blank)
    set_bg(s4)
    add_header(s4, "Objectives & Scope", "Zero-Dependency Java Architecture with Strict DSA Constraints", 4)

    add_text_block(s4, 0.65, 1.55, 5.8, 4.9, "Project Objectives", [
        "Build custom Binary Max-Heap, Singly Linked List, and fixed Inventory Array from scratch.",
        "Implement manual Linear Search (O(n)) and stable Merge Sort (O(n log n)).",
        "Eliminate all java.util collection classes and built-in sorting utilities.",
        "Model Bangladesh's administrative tiers, 12 disaster categories, and 8 supply units.",
        "Provide a bilingual (EN / বাংলা) local web platform with crash-safe file persistence.",
    ], 16, 13)

    add_box(s4, 6.85, 1.55, 5.8, 2.35, "In Scope (Implemented)",
            "• ReliefManagementServer on 127.0.0.1:8080 (10 GET routes, 10 POST actions)\n• Synchronized atomic distribution & shortage rollback\n• 4-scenario fictional Bangladesh demo dataset & 30 automated tests",
            TEAL_SOFT, TEAL_BD, TEAL, 14, 12)
    add_box(s4, 6.85, 4.15, 5.8, 2.35, "Out of Scope (Academic Boundary)",
            "• Multi-user login roles or external SQL databases\n• Live automated government warning API feeds (manual entry only)\n• Automatic emergency service dispatch (numbers shown for reference only)",
            WHITE, BORDER, GRAPHITE, 14, 12)

    # =========================================================================
    # SLIDE 5 — BANGLADESH-SPECIFIC SYSTEM DESIGN
    # =========================================================================
    s5 = prs.slides.add_slide(blank)
    set_bg(s5)
    add_header(s5, "Domain Design", "Bangladesh Administrative Hierarchy & Incident Modelling", 5)

    tiers = [
        ("Division (8 Divisions)", TEAL_SOFT, TEAL_BD),
        ("District (Zila)  [DDMC]", WHITE, BORDER),
        ("Upazila  [UZDMC]", WHITE, BORDER),
        ("Union Parishad / Pourashava / City Corp Ward  [UDMC / PDMC / CCDMC]", WHITE, BORDER),
        ("Locality: Village / Mahalla / Char / Haor / Hill / Coastal", TEAL_SOFT, TEAL_BD),
    ]
    for idx, (lbl, bgc, bdc) in enumerate(tiers):
        add_box(s5, 0.65, 1.55 + idx * 1.05, 6.6, 0.72, lbl, "", bgc, bdc, GRAPHITE, 12.5, 11, PP_ALIGN.CENTER)
        if idx < 4:
            add_arrow_down(s5, 3.84, 2.29 + idx * 1.05, 0.22, 0.28, TEAL)

    add_box(s5, 7.65, 1.55, 5.0, 2.45,
            "Sample Scenario: Coastal Cyclone (Demo)",
            "Area: AREA-001 · Gabura Coastal Belt\nHierarchy: Khulna -> Satkhira -> Shyamnagar -> Gabura Union (Ward 4) -> Gabura Char\nImpact: 14,800 pop. · Damage 5/5 · UDMC",
            WHITE, BORDER, TEAL, 13.5, 11.5)
    add_box(s5, 7.65, 4.25, 5.0, 2.45,
            "Manual Hazard & Reference Rules",
            "• 12 selectable disaster types (never auto-assigned)\n• Separate Damage (1-5) and Urgency (1-5) tiers\n• Official links: DDM, AWARE, FFWC, BDRCS CPP\n• Helplines displayed: 999, 1090, 16163, 16263",
            WHITE, BORDER, GRAPHITE, 13.5, 11.5)

    # =========================================================================
    # SLIDE 6 — SYSTEM ARCHITECTURE
    # =========================================================================
    s6 = prs.slides.add_slide(blank)
    set_bg(s6)
    add_header(s6, "Architecture", "Server-Rendered Java Architecture (Zero External Dependencies)", 6)

    add_box(s6, 0.65, 2.55, 2.1, 1.65, "Browser Client", "HTML5 + CSS3\nVanilla JS\nEN / বাংলা UI", WHITE, BORDER, GRAPHITE, 13, 11.5, PP_ALIGN.CENTER)
    add_arrow_right(s6, 2.82, 3.26, 0.34, 0.22)
    add_box(s6, 3.22, 2.35, 2.35, 2.05, "ReliefManagementServer", "HttpServer (127.0.0.1:8080)\n10 GET / 10 POST\nPRG 303 & Escaping", TEAL_SOFT, TEAL_BD, TEAL, 12.5, 11.5, PP_ALIGN.CENTER)
    add_arrow_right(s6, 5.64, 3.26, 0.34, 0.22)
    add_box(s6, 6.04, 2.35, 2.4, 2.05, "Business Logic", "ReliefManagementService\n(synchronized)\n+ HtmlRenderer", WHITE, BORDER, GRAPHITE, 12.5, 11.5, PP_ALIGN.CENTER)
    add_arrow_right(s6, 8.51, 3.26, 0.34, 0.22)

    add_box(s6, 8.92, 1.55, 3.75, 1.1, "3 Mandatory Structures", "Max-Heap · Linked List · SupplyItem[100]", TEAL_SOFT, TEAL_BD, TEAL, 12.5, 11, PP_ALIGN.CENTER)
    add_box(s6, 8.92, 2.85, 3.75, 1.1, "2 Mandatory Algorithms", "LinearSearch (O(n)) · MergeSort (O(n log n))", WHITE, BORDER, GRAPHITE, 12.5, 11, PP_ALIGN.CENTER)
    add_box(s6, 8.92, 4.15, 3.75, 1.1, "DataStore Persistence", "UTF-8 Base64 .dat + atomic .tmp move", GREEN_SOFT, GREEN, GRAPHITE, 12.5, 11, PP_ALIGN.CENTER)

    add_box(s6, 0.65, 5.65, 12.02, 0.9,
            "Strict Constraint: No Fourth Persistent Structure",
            "AffectedArea is embedded in each ReliefRequest and preserved in each DistributionRecord; LinearSearch locates existing Area IDs across the heap and linked list.",
            WHITE, BORDER, TEAL, 12, 11.5)

    # =========================================================================
    # SLIDE 7 — DATA STRUCTURES OVERVIEW
    # =========================================================================
    s7 = prs.slides.add_slide(blank)
    set_bg(s7)
    add_header(s7, "Data Structures", "Three Custom Persistent Structures & Design Justifications", 7)

    ds_cols = [
        ("1. Binary Max-Heap", "ReliefRequestMaxHeap",
         "Backing: Dynamic ReliefRequest[]\nRule: Urgency 5->1, then FIFO arrivalSequence\nOps: insert O(log n), peek O(1), removeMax O(log n)\nWhy: Instant access to highest urgency without full re-sort on every insert.",
         TEAL_SOFT, TEAL_BD, TEAL),
        ("2. Singly Linked List", "DistributionHistory",
         "Backing: Node(data, next) + head & tail\nOrder: Chronological insertion order\nOps: append O(1) via tail, toArray O(n)\nWhy: Unbounded completed log with constant-time tail insertion.",
         WHITE, BORDER, GRAPHITE),
        ("3. Fixed Inventory Array", "ReliefInventory",
         "Backing: SupplyItem[100] (configurable)\nGuards: Capacity limit, no duplicates, >= 0 stock\nOps: addSupply O(1) write, search/update O(n)\nWhy: Bounded depot catalog without ArrayList or HashMap.",
         WHITE, BORDER, GRAPHITE),
    ]
    for i, (t1, cls, body, bgc, bdc, tc) in enumerate(ds_cols):
        add_box(s7, 0.65 + i * 4.1, 1.6, 3.85, 4.95, f"{t1}\n({cls})", body, bgc, bdc, tc, 14, 12)

    # =========================================================================
    # SLIDE 8 — BINARY MAX-HEAP
    # =========================================================================
    s8 = prs.slides.add_slide(blank)
    set_bg(s8)
    add_header(s8, "Data Structure 1", "Binary Max-Heap Priority Queue (ReliefRequestMaxHeap)", 8)

    # Native Heap Tree Edges + Nodes on Left
    add_line(s8, 3.75, 2.50, 2.10, 2.95, TEAL, 1.6)
    add_line(s8, 3.75, 2.50, 5.40, 2.95, TEAL, 1.6)
    add_line(s8, 2.10, 3.80, 1.60, 4.25, MUTED, 1.4)
    add_line(s8, 2.10, 3.80, 3.70, 4.25, MUTED, 1.4)
    add_line(s8, 5.40, 3.80, 5.80, 4.25, MUTED, 1.4)
    add_box(s8, 2.35, 1.65, 2.8, 0.85, "heap[0] · REQ-0004", "Urgency 5 · Seq #4 (Root)", RED_SOFT, RED, GRAPHITE, 12, 10.5, PP_ALIGN.CENTER)
    add_box(s8, 0.75, 2.95, 2.7, 0.85, "heap[1] · REQ-0005", "Urgency 5 · Seq #5", RED_SOFT, RED, GRAPHITE, 12, 10.5, PP_ALIGN.CENTER)
    add_box(s8, 4.05, 2.95, 2.7, 0.85, "heap[2] · REQ-0006", "Urgency 4 · Seq #6", AMBER_SOFT, AMBER, GRAPHITE, 12, 10.5, PP_ALIGN.CENTER)
    add_box(s8, 0.65, 4.25, 1.9, 0.78, "[3] REQ-0007", "Urgency 4 · #7", AMBER_SOFT, AMBER, GRAPHITE, 11, 10, PP_ALIGN.CENTER)
    add_box(s8, 2.75, 4.25, 1.9, 0.78, "[4] REQ-0008", "Urgency 4 · #8", AMBER_SOFT, AMBER, GRAPHITE, 11, 10, PP_ALIGN.CENTER)
    add_box(s8, 4.85, 4.25, 1.9, 0.78, "[5] REQ-0009", "Urgency 3 · #9", TEAL_SOFT, TEAL_BD, GRAPHITE, 11, 10, PP_ALIGN.CENTER)

    add_box(s8, 0.65, 5.4, 6.1, 0.95,
            "Index Arithmetic & Non-Mutating Display",
            "parent = (i - 1) / 2   |   left = 2i + 1   |   right = 2i + 2\ngetPriorityOrderedRequests() extracts from a temporary copy in O(n log n).",
            WHITE, BORDER, TEAL, 11.5, 10.5, PP_ALIGN.CENTER)

    add_text_block(s8, 7.15, 1.65, 5.5, 4.7, "Heap Mechanics & FIFO Tie-Breaking", [
        "insert(): Appends at heap[size] and sifts upward via heapifyUp() in O(log n).",
        "removeMax(): Extracts heap[0], moves last leaf to root, and runs heapifyDown() in O(log n).",
        "hasHigherPriority(a, b): Larger urgencyLevel wins; ties break on smaller arrivalSequence.",
        "Persistence: Saving and reloading pending-requests.dat restores arrivalSequence and root order.",
    ], 15, 12.5)

    # =========================================================================
    # SLIDE 9 — LINKED LIST & INVENTORY ARRAY
    # =========================================================================
    s9 = prs.slides.add_slide(blank)
    set_bg(s9)
    add_header(s9, "Data Structures 2 & 3", "Singly Linked List History & Fixed-Capacity Inventory Array", 9)

    # Top: Linked List Vector Diagram
    add_box(s9, 0.65, 1.75, 1.1, 0.65, "head", "", TEAL_SOFT, TEAL_BD, TEAL, 12, 10, PP_ALIGN.CENTER)
    add_arrow_right(s9, 1.82, 1.96, 0.28, 0.2)
    add_box(s9, 2.18, 1.62, 2.55, 0.92, "DIST-0001 (Chauhali)", "Pop: 6,200 · Dry Food -> next", WHITE, TEAL, GRAPHITE, 11.5, 10.5, PP_ALIGN.CENTER)
    add_arrow_right(s9, 4.8, 1.96, 0.28, 0.2)
    add_box(s9, 5.15, 1.62, 2.55, 0.92, "DIST-0002 (Tahirpur)", "Pop: 9,400 · Rice -> next", WHITE, TEAL, GRAPHITE, 11.5, 10.5, PP_ALIGN.CENTER)
    add_arrow_right(s9, 7.77, 1.96, 0.28, 0.2)
    add_box(s9, 8.12, 1.62, 2.68, 0.92, "DIST-0003 (Shyamnagar)", "Pop: 14,800 · Hygiene -> null", WHITE, TEAL, GRAPHITE, 11.5, 10.5, PP_ALIGN.CENTER)
    arr_left = s9.shapes.add_shape(MSO_SHAPE.LEFT_ARROW, Inches(10.86), Inches(1.96), Inches(0.26), Inches(0.2))
    arr_left.fill.solid()
    arr_left.fill.fore_color.rgb = TEAL
    arr_left.line.fill.background()
    add_box(s9, 11.18, 1.75, 1.48, 0.65, "tail (O(1))", "append()", TEAL_SOFT, TEAL_BD, TEAL, 11.5, 10, PP_ALIGN.CENTER)

    # Bottom: Inventory Array Vector Diagram
    inv_cells = [
        ("[0] SUP-001", "Water\n2,500 L", GREEN_SOFT, GREEN),
        ("[1] SUP-002", "Rice\n1,800 kg", GREEN_SOFT, GREEN),
        ("[2] SUP-003", "Dry Food\n650 pkts", GREEN_SOFT, GREEN),
        ("[3] SUP-005", "Purif Tabs\n85 (LOW)", RED_SOFT, RED),
        ("[4] SUP-008", "Tarpaulin\n35 (LOW)", RED_SOFT, RED),
        ("[5..11]", "6 more\nitems", WHITE, BORDER),
        ("[12..99]", "null\n(Free)", WHITE, BORDER),
    ]
    for idx, (h, b, bgc, bdc) in enumerate(inv_cells):
        add_box(s9, 0.65 + idx * 1.72, 3.65, 1.64, 1.35, h, b, bgc, bdc, GRAPHITE, 11, 10.5, PP_ALIGN.CENTER)

    add_box(s9, 0.65, 5.35, 5.85, 1.25, "Linked List Operations",
            "• Explicit head and tail pointers guarantee O(1) chronological append()\n• toArray() traverses head -> tail in O(n) for MergeSort input",
            WHITE, BORDER, TEAL, 12.5, 11.5)
    add_box(s9, 6.8, 5.35, 5.85, 1.25, "Inventory Array Operations",
            "• Fixed SupplyItem[100] capacity; sequential O(n) searchSupply() & updateStock()\n• Strictly prevents duplicate IDs and negative stock quantities",
            WHITE, BORDER, TEAL, 12.5, 11.5)

    # =========================================================================
    # SLIDE 10 — ALGORITHMS
    # =========================================================================
    s10 = prs.slides.add_slide(blank)
    set_bg(s10)
    add_header(s10, "Algorithms", "Linear Search (O(n)) & Stable Merge Sort (O(n log n))", 10)

    # Left: Linear Search
    add_box(s10, 0.65, 1.55, 5.8, 1.05, "Algorithm 1: LinearSearch (O(n))",
            "Scans both ReliefRequestMaxHeap.toArray() and DistributionHistory.toArray() sequentially.", TEAL_SOFT, TEAL_BD, TEAL, 13.5, 11.5)
    add_box(s10, 0.65, 2.8, 5.8, 1.1, "Supported Query Modes",
            "• Area ID (exact, case-insensitive)    • Request ID (exact)\n• Area Name (case-insensitive substring)    • Unified ALL", WHITE, BORDER, GRAPHITE, 12, 11)
    add_box(s10, 0.65, 4.1, 5.8, 1.35, "Two-Pass Exact Array Allocation",
            "Pass 1 counts matching pending & completed records; Pass 2 allocates exact-sized arrays without ArrayList. Also powers findAreaById() for repeat requests.", WHITE, BORDER, GRAPHITE, 12, 11)

    # Right: Merge Sort
    add_box(s10, 6.85, 1.55, 5.8, 1.05, "Algorithm 2: MergeSort (O(n log n))",
            "Sorts DistributionHistory snapshots by affectedPopulation (Asc / Desc).", TEAL_SOFT, TEAL_BD, TEAL, 13.5, 11.5)
    add_box(s10, 6.85, 2.8, 5.8, 0.85, "Divide: [6,200, 9,400, 14,800, 4,100]", "Demo D1-D3 + QA sample  ·  mid = left + (right - left) / 2", WHITE, BORDER, GRAPHITE, 12, 10.5, PP_ALIGN.CENTER)
    add_arrow_down(s10, 9.64, 3.7, 0.22, 0.25)
    add_box(s10, 6.85, 4.0, 2.78, 0.8, "[6,200] [9,400]", "Sorted left half", WHITE, BORDER, GRAPHITE, 11.5, 10.5, PP_ALIGN.CENTER)
    add_box(s10, 9.87, 4.0, 2.78, 0.8, "[4,100] [14,800]", "Sorted right half", WHITE, BORDER, GRAPHITE, 11.5, 10.5, PP_ALIGN.CENTER)
    add_box(s10, 6.85, 5.05, 5.8, 1.0, "Stable Merge via temp[]: [4,100, 6,200, 9,400, 14,800]",
            "Uses <= (asc) and >= (desc) so equal-population records keep chronological order.", GREEN_SOFT, GREEN, GRAPHITE, 11.5, 10.5, PP_ALIGN.CENTER)

    # =========================================================================
    # SLIDE 11 — DISTRIBUTION WORKFLOW
    # =========================================================================
    s11 = prs.slides.add_slide(blank)
    set_bg(s11)
    add_header(s11, "Operations Workflow", "Atomic Distribution Processing & Shortage Recovery", 11)

    steps_top = [
        ("1. Register Area", "AREA-XXX + Disaster"),
        ("2. Create Request", "Urgency 1-5 + Seq"),
        ("3. Max-Heap", "heapifyUp() O(log n)"),
        ("4. Peek & Confirm", "expectedRemaining"),
        ("5. Check Stock", "synchronized check"),
    ]
    for i, (st, sb_txt) in enumerate(steps_top):
        x = 0.65 + i * 2.48
        add_box(s11, x, 1.75, 2.1, 1.25, st, sb_txt, TEAL_SOFT if i == 2 else WHITE, TEAL_BD if i == 2 else BORDER, GRAPHITE, 12.5, 11, PP_ALIGN.CENTER)
        if i < 4:
            add_arrow_right(s11, x + 2.14, 2.26, 0.3, 0.2)

    add_box(s11, 0.65, 3.65, 5.8, 2.55,
            "Path A: Sufficient Inventory (Atomic Success)",
            "1. deductStock() subtracts exact requestedQuantity\n2. Generates unique DIST-XXXX DistributionRecord\n3. Appends to DistributionHistory Linked List in O(1)\n4. Persists all 4 .dat files atomically via .tmp move",
            GREEN_SOFT, GREEN, GRAPHITE, 14, 12)
    add_box(s11, 6.85, 3.65, 5.8, 2.55,
            "Path B: Insufficient Stock (Safe Rollback)",
            "1. Zero inventory deducted (never negative or partial)\n2. Zero records added to DistributionHistory\n3. Reinserts original ReliefRequest with original arrivalSequence\n4. Displays exact shortage with inline Replenish & Retry",
            RED_SOFT, RED, GRAPHITE, 14, 12)

    # =========================================================================
    # SLIDE 12 — APPLICATION DEMONSTRATION (GENUINE SCREENSHOTS)
    # =========================================================================
    s12 = prs.slides.add_slide(blank)
    set_bg(s12)
    add_header(s12, "Live Interface", "Application Demonstration (Genuine Screenshots with Demo Data)", 12)

    shot_items = [
        ("01-dashboard.png", "Dashboard (4 Areas, 12 Pending, 3 Completed)"),
        ("02-affected-areas.png", "Affected Areas (Bangladesh Hierarchy Table)"),
        ("03-relief-requests.png", "Relief Requests (Max-Heap & Detail Panel)"),
        ("04-distribution-management.png", "Distribution Desk (Max-Heap Root REQ-0004)"),
        ("05-distribution-history-mergesort.png", "Distribution History (Merge Sort Descending)"),
        ("06-search-tracking.png", "Search & Tracking (Linear Search AREA-004)"),
    ]
    for idx, (fn, cap) in enumerate(shot_items):
        col = idx % 3
        row = idx // 3
        x = 0.65 + col * 4.1
        y = 1.48 + row * 2.75
        frame = s12.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(x), Inches(y), Inches(3.85), Inches(2.55))
        frame.adjustments[0] = 0.03
        frame.fill.solid()
        frame.fill.fore_color.rgb = WHITE
        frame.line.color.rgb = BORDER

        img_file = SHOTS_DIR / fn
        with Image.open(img_file) as im:
            iw, ih = im.size
        scaled_h = 3.69 * (ih / iw)
        pic_y = y + 0.08 + max(0.0, (2.02 - scaled_h) / 2.0)
        s12.shapes.add_picture(str(img_file), Inches(x + 0.08), Inches(pic_y), width=Inches(3.69))
        tb_c = s12.shapes.add_textbox(Inches(x + 0.08), Inches(y + 2.18), Inches(3.69), Inches(0.3))
        tf_c = tb_c.text_frame
        tf_c.margin_left = tf_c.margin_right = tf_c.margin_top = tf_c.margin_bottom = 0
        pc = tf_c.paragraphs[0]
        pc.alignment = PP_ALIGN.CENTER
        rc = pc.add_run()
        rc.text = cap
        rc.font.name = FONT
        rc.font.size = Pt(9.5)
        rc.font.bold = True
        rc.font.color.rgb = SLATE

    # =========================================================================
    # SLIDE 13 — TESTING AND VALIDATION
    # =========================================================================
    s13 = prs.slides.add_slide(blank)
    set_bg(s13)
    add_header(s13, "Verification", "Testing & Quality Assurance (30 / 30 Automated Tests Passed)", 13)

    add_box(s13, 0.65, 1.55, 3.8, 1.35, "30 / 30 PASS", "DsaTests.java (javac 27.0.1.1)\n0 Failures · Pure Java suite", GREEN_SOFT, GREEN, GREEN, 24, 11.5, PP_ALIGN.CENTER)
    add_box(s13, 4.75, 1.55, 3.8, 1.35, "10 / 10 Routes", "Live HTTP 200 verification\nEN / বাংলা + modal workflows", TEAL_SOFT, TEAL_BD, TEAL, 24, 11.5, PP_ALIGN.CENTER)
    add_box(s13, 8.85, 1.55, 3.8, 1.35, "Restart Verified", "PID 16984 -> stopped -> PID 16808\nFull .dat state restored cleanly", WHITE, BORDER, GRAPHITE, 22, 11.5, PP_ALIGN.CENTER)

    add_text_block(s13, 0.65, 3.25, 5.8, 3.3, "DSA & Boundary Coverage", [
        "Heap insert, peek, removal, capacity growth, and empty-heap behavior.",
        "Critical vs. lower priorities and FIFO tie-breaking on equal urgency.",
        "Linked list head/tail invariants and empty-list behavior.",
        "Inventory capacity enforcement (100 limit), duplicate ID, and negative-stock rejection.",
    ], 14.5, 12)
    add_text_block(s13, 6.85, 3.25, 5.8, 3.3, "Workflow & Resilience Coverage", [
        "Insufficient-stock detection with zero partial deduction and sequence preservation.",
        "Linear Search by Area ID, case-insensitive Area Name, and Request ID.",
        "Merge Sort ascending, descending, and equal-population stability.",
        "Malformed .dat recovery, invalid form inputs, %ZZ URL decoding, and demo idempotency.",
    ], 14.5, 12)

    # =========================================================================
    # SLIDE 14 — COMPLEXITY ANALYSIS
    # =========================================================================
    s14 = prs.slides.add_slide(blank)
    set_bg(s14)
    add_header(s14, "Complexity Analysis", "Actual Time and Space Complexity of Implemented Structures", 14)

    comp_table_rows = [
        ("ReliefRequestMaxHeap", "insert(request)", "O(log n)", "O(n)"),
        ("ReliefRequestMaxHeap", "peekMax()", "O(1)", "O(1)"),
        ("ReliefRequestMaxHeap", "removeMax()", "O(log n)", "O(1) aux"),
        ("DistributionHistory", "append(record)", "O(1)", "O(1) / node"),
        ("LinearSearch", "executeSearch() / findAreaById()", "O(n)", "O(n)"),
        ("MergeSort", "sortHistoryByPopulation()", "O(n log n)", "O(n)"),
        ("ReliefInventory", "searchSupply() / updateStock()", "O(n)", "O(1) aux"),
    ]
    tbl_shape = s14.shapes.add_table(len(comp_table_rows) + 1, 4, Inches(0.65), Inches(1.55), Inches(12.03), Inches(4.5))
    tbl = tbl_shape.table
    tbl.columns[0].width = Inches(3.4)
    tbl.columns[1].width = Inches(4.2)
    tbl.columns[2].width = Inches(2.2)
    tbl.columns[3].width = Inches(2.23)

    headers = ["Class", "Operation", "Time Complexity", "Space Complexity"]
    for j, h in enumerate(headers):
        cell = tbl.cell(0, j)
        cell.fill.solid()
        cell.fill.fore_color.rgb = TEAL_SOFT
        p = cell.text_frame.paragraphs[0]
        r = p.add_run()
        r.text = h
        r.font.name = FONT
        r.font.size = Pt(12.5)
        r.font.bold = True
        r.font.color.rgb = GRAPHITE

    for i, row in enumerate(comp_table_rows):
        for j, val in enumerate(row):
            cell = tbl.cell(i + 1, j)
            cell.fill.solid()
            cell.fill.fore_color.rgb = WHITE if i % 2 == 0 else BG_CANVAS
            p = cell.text_frame.paragraphs[0]
            r = p.add_run()
            r.text = val
            r.font.name = FONT
            r.font.size = Pt(12)
            r.font.bold = (j == 2)
            r.font.color.rgb = TEAL if j == 2 else GRAPHITE

    add_box(s14, 0.65, 6.25, 12.03, 0.62,
            "Key Complexity Note",
            "The internal heap is NOT globally sorted; priority-ordered display on /requests clones and extracts n items in O(n log n). Inventory search is strictly linear O(n).",
            WHITE, BORDER, TEAL, 11.5, 11)

    # =========================================================================
    # SLIDE 15 — LIMITATIONS & FUTURE IMPROVEMENTS
    # =========================================================================
    s15 = prs.slides.add_slide(blank)
    set_bg(s15)
    add_header(s15, "Outlook", "Current Limitations & Potential Future Improvements", 15)

    add_box(s15, 0.65, 1.65, 5.8, 4.7, "Current Realistic Limitations",
            "• Single-node local simulation without user login roles\n\n• Flat-file persistence (.dat) reloads structures into memory on startup\n\n• Fixed 100-item ceiling and O(n) scan in ReliefInventory\n\n• Manual warning entry only — no live government API integration",
            WHITE, BORDER, GRAPHITE, 15, 12.5)
    add_box(s15, 6.85, 1.65, 5.8, 4.7, "Future Improvements (Not Yet Implemented)",
            "• Authorized read-only integration with official BMD, FFWC, and DDM alert feeds\n\n• Role-based authentication for DDMC / UZDMC / UDMC coordinators\n\n• Multi-depot warehouse transfers and printable PDF/CSV dispatch manifests\n\n• Relational database persistence for multi-year regional analytics",
            TEAL_SOFT, TEAL_BD, TEAL, 15, 12.5)

    # =========================================================================
    # SLIDE 16 — TEAM CONTRIBUTION & CONCLUSION
    # =========================================================================
    s16 = prs.slides.add_slide(blank)
    set_bg(s16)
    add_header(s16, "Team & Conclusion", "Two-Student Contribution & Project Outcome", 16)

    add_box(s16, 0.65, 1.55, 5.8, 2.3,
            "Student 1: MD Aminur Rahman Eusha (1702400154)",
            "• ReliefRequestMaxHeap (insert, peek, remove, heapifyUp/Down, FIFO tie-breaking)\n• AffectedArea & ReliefRequest Bangladesh domain models\n• LinearSearch (Area ID, Name, Request ID, findAreaById)\n• Co-developed synchronized processNextRequest() & shortage recovery",
            WHITE, BORDER, TEAL, 13, 11.5)
    add_box(s16, 6.85, 1.55, 5.8, 2.3,
            "Student 2: Marwan (1702300103)",
            "• DistributionHistory Singly Linked List (head, tail, O(1) append) & DistributionRecord\n• ReliefInventory fixed SupplyItem[100] array & negative-stock protection\n• Recursive stable MergeSort (ascending & descending population)\n• Enterprise HTML/CSS/JS bilingual interface & charts",
            WHITE, BORDER, TEAL, 13, 11.5)

    add_box(s16, 0.65, 4.1, 12.0, 1.15,
            "Joint Integration & Key Outcome",
            "Jointly integrated ReliefManagementServer, DataStore UTF-8 Base64 persistence, 30-case DsaTests (30/30 PASS), live QA, and documentation — a realistic Bangladesh disaster-relief DSA simulation with zero third-party libraries.",
            TEAL_SOFT, TEAL_BD, GRAPHITE, 13, 11.5)

    add_box(s16, 0.65, 5.5, 12.0, 1.15,
            "Thank You — Questions & Live Demonstration",
            "Ready for BIC2214 code walkthrough, complexity justification, and live demo at http://localhost:8080",
            WHITE, BORDER, TEAL, 16, 12.5, PP_ALIGN.CENTER)

    out_pptx = DELIV / "ReliefLink_Bangladesh_Presentation.pptx"
    prs.save(str(out_pptx))
    print(f"Generated PPTX: {out_pptx} (Slides: {len(prs.slides)}, Width: {prs.slide_width.inches:.2f}in, Height: {prs.slide_height.inches:.2f}in)")


if __name__ == "__main__":
    build_presentation()
