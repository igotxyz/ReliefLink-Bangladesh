# ReliefLink Bangladesh — Final University Submission Package (BIC2214)

**Course:** BIC2214 – Data Structures & Algorithms  
**Project Title:** ReliefLink Bangladesh — Bangladesh Disaster Relief Request & Distribution Management System  
**Team Members:**
- **Student 1:** MD Aminur Rahman Eusha (`ID: 1702400154`)
- **Student 2:** Marwan (`ID: 1702300103`)

---

## 1. Directory Contents (`deliverables/`)

| Path | Description | Status |
|---|---|---|
| `ReliefLink_Bangladesh_Technical_Report.pdf` | Complete printable A4 technical project report (27 pages, cover page, clickable Table of Contents, running headers/footers, Chapters 1–13, References, Appendices, vector diagrams, and genuine application screenshots). | Generated & Verified |
| `ReliefLink_Bangladesh_Technical_Report.docx` | Editable Microsoft Word companion copy of the technical project report (with all tables, figures, and screenshots embedded so institutional cover metadata can be edited before submission). | Generated & Verified |
| `ReliefLink_Bangladesh_Presentation.pptx` | Editable 16:9 widescreen PowerPoint deck (16 slides, enterprise minimalist ReliefLink palette `#F7F8FA` / `#FFFFFF` / `#202A35` / `#477C78`, native shapes/diagrams, complexity table, and Slide 12 screenshot showcase). | Generated & Verified |
| `ReliefLink_Bangladesh_Presentation.pdf` | Slide PDF export of `ReliefLink_Bangladesh_Presentation.pptx`. | **Not auto-generated** (see Section 2) |
| `ReliefLink_Bangladesh_Speaker_Notes.md` | Detailed 16-slide speaker script divided between MD Aminur Rahman Eusha and Marwan (~11-minute target presentation runtime, technical talking points, and Q&A defense answers). | Generated |
| `SUBMISSION_README.md` | This submission guide explaining all files, placeholders, export steps, and regeneration commands. | Generated |
| `assets/screenshots/` | 6 genuine screenshots captured directly from the running Java application (`http://127.0.0.1:8080`) with fictional Bangladesh demo data loaded (`01-dashboard.png` – `06-search-tracking.png`). | Verified PNGs |
| `assets/diagrams/` | 9 crisp SVG technical diagrams (`fig01_system_architecture.svg` – `fig09_distribution_workflow.svg`) used in the PDF technical report. | Generated & Verified |
| `assets/figures/` | 250-DPI PNG renders of the 9 diagrams (`fig01_system_architecture.png` – `fig09_distribution_workflow.png`) embedded inside the `.docx` report. | Generated & Verified |
| `source/` | Reproducible Python generator scripts (`generate_diagrams.py`, `generate_report.py`, `generate_presentation.py`, `report_styles.css`) and local virtual environment `.venv/`. | Included |

---

## 2. Exporting `ReliefLink_Bangladesh_Presentation.pdf`

During final deliverable generation on this Windows workstation, neither **LibreOffice (`soffice.exe`)**, **Microsoft PowerPoint**, **Microsoft Word**, nor **Pandoc** was installed locally, so an authentic `.pptx -> .pdf` export could not be executed automatically. Rather than fabricating or converting slides with an approximate HTML mockup, only the genuine editable `.pptx` deck was saved.

To produce `deliverables/ReliefLink_Bangladesh_Presentation.pdf` before university portal upload:

### Option A — Microsoft PowerPoint (Windows / macOS)
1. Open `deliverables/ReliefLink_Bangladesh_Presentation.pptx` in PowerPoint.
2. Replace the four placeholders on Slide 1 (see Section 3 below).
3. Click **File -> Export -> Create PDF/XPS Document** (or **File -> Save As -> PDF**).
4. Save as `deliverables/ReliefLink_Bangladesh_Presentation.pdf`.

### Option B — LibreOffice CLI (Windows / Linux / macOS)
```powershell
soffice --headless --convert-to pdf "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\ReliefLink_Bangladesh_Presentation.pptx" --outdir "d:\Coding Projects\ReliefLink-Bangladesh\deliverables"
```

---

## 3. Institutional Placeholders to Complete Before Submission

Student names and IDs (`MD Aminur Rahman Eusha` / `1702400154` and `Marwan` / `1702300103`) were filled directly from the verified project documentation. Institutional metadata that was absent from the repository was intentionally kept as clear placeholders so nothing is invented:

- `[INSTITUTION NAME]`
- `[DEPARTMENT NAME]`
- `[INSTRUCTOR NAME]`
- `[DATE]`

### Where to Fill Them
- **Word Report:** Open `ReliefLink_Bangladesh_Technical_Report.docx`, edit the Cover Page table/metadata block, and export/save updated PDF (`File -> Save As -> PDF`) if desired.
- **PowerPoint Deck:** Edit the Academic Metadata box on **Slide 1** of `ReliefLink_Bangladesh_Presentation.pptx`.
- **Automated Regeneration (Recommended if keeping PDF/DOCX/PPTX in sync):** Replace those four strings in `deliverables/source/generate_report.py` and `deliverables/source/generate_presentation.py`, then re-run Section 4 below.

---

## 4. Regenerating Deliverables from Source

All deliverable generators run using the self-contained virtual environment in `deliverables/source/.venv` plus Microsoft Edge headless (`msedge.exe`) for PDF rendering:

```powershell
# 1. Regenerate SVG diagrams + 250-DPI PNG figures
& "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\source\.venv\Scripts\python.exe" "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\source\generate_diagrams.py"

# 2. Regenerate Technical Report (.pdf and .docx)
& "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\source\.venv\Scripts\python.exe" "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\source\generate_report.py"

# 3. Regenerate PowerPoint Presentation (.pptx)
& "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\source\.venv\Scripts\python.exe" "d:\Coding Projects\ReliefLink-Bangladesh\deliverables\source\generate_presentation.py"
```

---

## 5. Genuine Application Screenshots Inventory

Every UI screenshot inside `assets/screenshots/` was captured from the live running ReliefLink Bangladesh server with fictional educational demo data loaded (never mocked in Figma or HTML mockups):

1. `01-dashboard.png` — Main Operational Dashboard (`4` active areas, `12` pending requests, `3` completed distributions, low-stock notices, emergency helplines `999`/`1090`/`16163`/`16263`).
2. `02-affected-areas.png` — Bangladesh Administrative Hierarchy & Affected Areas Registry (`AREA-001`–`AREA-004` across Shyamnagar/Satkhira, Tahirpur/Sunamganj, Chauhali/Sirajganj, and Godagari/Rajshahi).
3. `03-relief-requests.png` — Relief Requests Queue ordered via Max-Heap extraction alongside selected incident details.
4. `04-distribution-management.png` — Distribution Dispatch Desk showing root priority `REQ-0004` (`Urgency 5`) and stock pre-check / inventory balances.
5. `05-distribution-history-mergesort.png` — Distribution History Ledger sorted descending by affected population via manual `MergeSort` (`14,800` -> `9,400` -> `6,200`).
6. `06-search-tracking.png` — Cross-Structure Search & Tracking via two-pass `LinearSearch` querying `AREA-004`.

---

## 6. Source Integrity Note

All original Java source code (`src/`), static assets (`public/`), build/run scripts (`build.bat`, `run.bat`, `test.bat`), and baseline Markdown documents (`docs/`) remain completely unmodified and intact. All submission outputs reside solely inside `deliverables/`.
