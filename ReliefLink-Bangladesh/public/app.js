/* ==========================================================================
   ReliefLink Bangladesh — Enterprise UI Interactions
   Strict boundary: Java handles all DSA, priority queues, search, Merge Sort,
   inventory state, and validation. JS manages presentation & accessibility only.
   ========================================================================== */
(function () {
    "use strict";

    // 1. Desktop Collapsible Sidebar (persisted preference)
    const collapseBtn = document.getElementById("sidebarCollapseBtn");
    const SIDEBAR_KEY = "relieflink_sidebar_collapsed";
    if (localStorage.getItem(SIDEBAR_KEY) === "1" && window.innerWidth > 900) {
        document.body.classList.add("sidebar-collapsed");
    }
    if (collapseBtn) {
        collapseBtn.addEventListener("click", function () {
            document.body.classList.toggle("sidebar-collapsed");
            const collapsed = document.body.classList.contains("sidebar-collapsed");
            localStorage.setItem(SIDEBAR_KEY, collapsed ? "1" : "0");
            collapseBtn.setAttribute("aria-expanded", String(!collapsed));
        });
    }

    // 2. Mobile Drawer Navigation
    const menuBtn = document.getElementById("mobileMenuBtn");
    const sidebar = document.getElementById("appSidebar");
    const backdrop = document.getElementById("sidebarBackdrop");
    function closeMobileDrawer() {
        if (sidebar) sidebar.classList.remove("open");
        if (backdrop) backdrop.classList.remove("open");
    }
    if (menuBtn && sidebar && backdrop) {
        menuBtn.addEventListener("click", function () {
            sidebar.classList.toggle("open");
            backdrop.classList.toggle("open");
        });
        backdrop.addEventListener("click", closeMobileDrawer);
    }

    // 3. Global Search Keyboard Shortcut (Ctrl+K / Cmd+K)
    const globalSearch = document.getElementById("globalSearchInput");
    document.addEventListener("keydown", function (e) {
        if ((e.metaKey || e.ctrlKey) && e.key.toLowerCase() === "k") {
            if (globalSearch) {
                e.preventDefault();
                globalSearch.focus();
                globalSearch.select();
            }
        }
    });

    // 4. Dropdown Menus (Notifications & User Menu)
    const dropdownTriggers = document.querySelectorAll("[data-dropdown-target]");
    function closeAllDropdowns() {
        document.querySelectorAll(".dropdown-menu.open").forEach(function (menu) {
            menu.classList.remove("open");
        });
    }
    dropdownTriggers.forEach(function (btn) {
        btn.addEventListener("click", function (e) {
            e.stopPropagation();
            const targetId = btn.getAttribute("data-dropdown-target");
            const target = document.getElementById(targetId);
            const wasOpen = target && target.classList.contains("open");
            closeAllDropdowns();
            if (target && !wasOpen) {
                target.classList.add("open");
            }
        });
    });
    document.addEventListener("click", closeAllDropdowns);

    // 5. Accessible Modal Dialogs
    function closeAllModals() {
        document.querySelectorAll(".modal-backdrop.open").forEach(function (m) {
            m.classList.remove("open");
        });
    }
    document.querySelectorAll("[data-modal-open]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const id = btn.getAttribute("data-modal-open");
            const modal = document.getElementById(id);
            if (!modal) return;
            // Optional pre-fill attributes for Edit Stock / Additional Request
            if (btn.hasAttribute("data-supply-id")) {
                const sid = document.getElementById("modalUpdateSupplyId");
                const sname = document.getElementById("modalUpdateSupplyName");
                const sqty = document.getElementById("modalUpdateQty");
                const smin = document.getElementById("modalUpdateMin");
                if (sid) sid.value = btn.getAttribute("data-supply-id") || "";
                if (sname) sname.textContent = (btn.getAttribute("data-supply-id") || "") + " — " + (btn.getAttribute("data-supply-name") || "");
                if (sqty) sqty.value = btn.getAttribute("data-supply-qty") || "0";
                if (smin) smin.value = btn.getAttribute("data-supply-min") || "0";
            }
            if (btn.hasAttribute("data-area-id")) {
                const areaSel = document.getElementById("modalAdditionalAreaId");
                if (areaSel) areaSel.value = btn.getAttribute("data-area-id") || "";
            }
            modal.classList.add("open");
            const firstInput = modal.querySelector("input:not([type=hidden]), select, button[type=submit]");
            if (firstInput) firstInput.focus();
        });
    });
    document.querySelectorAll("[data-modal-close]").forEach(function (btn) {
        btn.addEventListener("click", closeAllModals);
    });
    document.querySelectorAll(".modal-backdrop").forEach(function (m) {
        m.addEventListener("click", function (e) {
            if (e.target === m) closeAllModals();
        });
    });
    document.addEventListener("keydown", function (e) {
        if (e.key === "Escape") {
            closeAllDropdowns();
            closeAllModals();
            closeMobileDrawer();
        }
    });

    // 6. Toast Auto-Dismiss
    const toast = document.getElementById("flashToast");
    const toastClose = document.getElementById("toastCloseBtn");
    if (toast) {
        if (toastClose) {
            toastClose.addEventListener("click", function () {
                toast.style.display = "none";
            });
        }
        setTimeout(function () {
            if (toast) {
                toast.style.opacity = "0";
                toast.style.transition = "opacity 180ms ease";
                setTimeout(function () {
                    toast.style.display = "none";
                }, 200);
            }
        }, 6500);
    }

    // 7. Preset Supply Suggestion Chips (Inventory Modal/Form)
    document.querySelectorAll("[data-preset-name]").forEach(function (btn) {
        btn.addEventListener("click", function () {
            const nameInput = document.getElementById("supplyNameInput");
            const catSelect = document.getElementById("supplyCategorySelect");
            const unitSelect = document.getElementById("supplyUnitSelect");
            if (nameInput) nameInput.value = btn.getAttribute("data-preset-name") || "";
            if (catSelect) catSelect.value = btn.getAttribute("data-preset-category") || "Food";
            if (unitSelect) unitSelect.value = btn.getAttribute("data-preset-unit") || "packets";
            if (nameInput) nameInput.focus();
        });
    });

    // 8. Request Detail Panel Selection on /requests (reads Java-rendered row data; never re-sorts)
    const detailPanel = document.getElementById("requestDetailPanel");
    const requestRows = document.querySelectorAll("tr[data-req-id]");
    if (detailPanel && requestRows.length > 0) {
        requestRows.forEach(function (row) {
            row.addEventListener("click", function () {
                requestRows.forEach(function (r) { r.classList.remove("row-selected"); });
                row.classList.add("row-selected");
                const map = {
                    detailReqId: "data-req-id",
                    detailReqArea: "data-req-area",
                    detailReqHierarchy: "data-req-hierarchy",
                    detailReqDisaster: "data-req-disaster",
                    detailReqSupply: "data-req-supply",
                    detailReqQty: "data-req-qty",
                    detailReqJust: "data-req-just",
                    detailReqTime: "data-req-time"
                };
                Object.keys(map).forEach(function (elId) {
                    const el = document.getElementById(elId);
                    if (el) el.textContent = row.getAttribute(map[elId]) || "-";
                });
                const urgEl = document.getElementById("detailReqUrgency");
                if (urgEl) {
                    const lvl = row.getAttribute("data-filter-cat") || "1";
                    const clsMap = {
                        "5": "badge badge-critical",
                        "4": "badge badge-high",
                        "3": "badge badge-moderate",
                        "2": "badge badge-low",
                        "1": "badge badge-minimal"
                    };
                    urgEl.className = clsMap[lvl] || "badge badge-minimal";
                    urgEl.textContent = row.getAttribute("data-req-urgency") || "-";
                }
            });
        });
    }

    // 9. Presentation-Only Table Filtering (Priority Pills / Category Pills / Quick Filter)
    function applyTableFilters(tableId) {
        const table = document.getElementById(tableId);
        if (!table) return;
        const activeTab = document.querySelector("[data-filter-table='" + tableId + "'].active");
        const filterVal = activeTab ? activeTab.getAttribute("data-filter-val") : "ALL";
        const searchBox = document.querySelector("[data-search-table='" + tableId + "']");
        const q = searchBox ? searchBox.value.trim().toLowerCase() : "";

        table.querySelectorAll("tbody tr").forEach(function (row) {
            const cat = row.getAttribute("data-filter-cat") || "";
            const text = (row.textContent || "").toLowerCase();
            const catOk = filterVal === "ALL" || cat === filterVal;
            const textOk = q === "" || text.indexOf(q) !== -1;
            row.style.display = (catOk && textOk) ? "" : "none";
        });
    }

    document.querySelectorAll("[data-filter-table]").forEach(function (tab) {
        tab.addEventListener("click", function () {
            const tableId = tab.getAttribute("data-filter-table");
            document.querySelectorAll("[data-filter-table='" + tableId + "']").forEach(function (t) {
                t.classList.remove("active");
            });
            tab.classList.add("active");
            applyTableFilters(tableId);
        });
    });

    document.querySelectorAll("[data-search-table]").forEach(function (input) {
        input.addEventListener("input", function () {
            applyTableFilters(input.getAttribute("data-search-table"));
        });
    });

    // 10. Cascading Bangladesh Division -> District/Upazila Datalist Hints
    const bdDistricts = {
        "Dhaka": ["Dhaka", "Gazipur", "Narayanganj", "Tangail", "Manikganj", "Munshiganj", "Faridpur", "Kishoreganj", "Shariatpur", "Madaripur"],
        "Chattogram": ["Chattogram", "Cox's Bazar", "Bandarban", "Rangamati", "Khagrachhari", "Cumilla", "Noakhali", "Feni", "Chandpur", "Brahmanbaria"],
        "Rajshahi": ["Rajshahi", "Sirajganj", "Bogura", "Pabna", "Naogaon", "Natore", "Chapainawabganj", "Joypurhat"],
        "Khulna": ["Khulna", "Satkhira", "Bagerhat", "Jashore", "Kushtia", "Jhenaidah", "Chuadanga", "Meherpur", "Narail", "Magura"],
        "Barishal": ["Barishal", "Patuakhali", "Bhola", "Barguna", "Pirojpur", "Jhalokati"],
        "Sylhet": ["Sylhet", "Sunamganj", "Habiganj", "Moulvibazar"],
        "Rangpur": ["Rangpur", "Kurigram", "Gaibandha", "Dinajpur", "Nilphamari", "Lalmonirhat", "Thakurgaon", "Panchagarh"],
        "Mymensingh": ["Mymensingh", "Jamalpur", "Sherpur", "Netrokona"]
    };
    const bdUpazilas = {
        "Satkhira": ["Shyamnagar", "Assasuni", "Kaliganj", "Debhata", "Tala"],
        "Sunamganj": ["Tahirpur", "Dharampasha", "Jamalganj", "Dowarabazar", "Chhatak"],
        "Sirajganj": ["Chauhali", "Kazipur", "Belkuchi", "Shahjadpur", "Ullapara"],
        "Rajshahi": ["Godagari", "Tanore", "Bagmara", "Paba", "Charghat"],
        "Bandarban": ["Lama", "Thanchi", "Ruma", "Alikadam", "Rowangchhari"],
        "Cox's Bazar": ["Teknaf", "Ukhiya", "Maheshkhali", "Kutubdia", "Chakaria"],
        "Kurigram": ["Chilmari", "Rowmari", "Char Rajibpur", "Ulipur", "Nageshwari"],
        "Bhola": ["Char Fasson", "Monpura", "Lalmohan", "Tazumuddin", "Bhola Sadar"]
    };

    const divSelect = document.getElementById("areaDivisionSelect");
    const distInput = document.getElementById("areaDistrictInput");
    const distList = document.getElementById("bdDistrictOptions");
    const upaList = document.getElementById("bdUpazilaOptions");

    function updateDistrictHints() {
        if (!divSelect || !distList) return;
        const list = bdDistricts[divSelect.value] || [];
        distList.innerHTML = "";
        list.forEach(function (d) {
            const opt = document.createElement("option");
            opt.value = d;
            distList.appendChild(opt);
        });
    }

    function updateUpazilaHints() {
        if (!distInput || !upaList) return;
        const list = bdUpazilas[distInput.value.trim()] || [];
        upaList.innerHTML = "";
        list.forEach(function (u) {
            const opt = document.createElement("option");
            opt.value = u;
            upaList.appendChild(opt);
        });
    }

    if (divSelect) {
        divSelect.addEventListener("change", updateDistrictHints);
        updateDistrictHints();
    }
    if (distInput) {
        distInput.addEventListener("input", updateUpazilaHints);
        distInput.addEventListener("change", updateUpazilaHints);
    }
})();
