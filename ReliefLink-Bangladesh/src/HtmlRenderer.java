/**
 * Server-side HTML5 renderer for ReliefLink Bangladesh.
 * Enterprise minimalist SaaS UI rendered in English or বাংলা (Bangla)
 * strictly from live Java data structures.
 */
public class HtmlRenderer {
    private final ReliefManagementService service;

    private static final String[] DIVISIONS = {
            "Dhaka", "Chattogram", "Rajshahi", "Khulna",
            "Barishal", "Sylhet", "Rangpur", "Mymensingh"
    };

    private static final String[] DISASTER_CATEGORIES = {
            "Cyclone", "Storm Surge", "Monsoon Flood", "Riverine Flood",
            "Flash Flood", "Riverbank Erosion", "Landslide", "Drought",
            "Extreme Heat", "Lightning", "Earthquake", "Other Severe Weather Event"
    };

    private static final String[] LOCALITY_TYPES = {
            "Village", "Mahalla", "Char", "Haor", "Hill locality", "Coastal locality", "Other"
    };

    private static final String[] LOCAL_GOV_TYPES = {
            "Union Parishad", "Pourashava", "City Corporation"
    };

    private static final String[] COORDINATION_LEVELS = {
            "District", "Upazila", "Union", "Pourashava", "City Corporation Ward"
    };

    private static final String[] SUPPLY_UNITS = {
            "kg", "litres", "packets", "pieces", "sachets", "kits", "rolls", "cartons"
    };

    private static final String[] SUPPLY_CATEGORIES = {
            "Food", "Water", "Health and Hygiene", "Shelter", "Emergency Equipment"
    };

    public HtmlRenderer(ReliefManagementService service) {
        this.service = service;
    }

    public static String escapeHtml(String s) {
        if (s == null) return "";
        StringBuilder out = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': out.append("&amp;"); break;
                case '<': out.append("&lt;"); break;
                case '>': out.append("&gt;"); break;
                case '"': out.append("&quot;"); break;
                case '\'': out.append("&#39;"); break;
                default: out.append(c);
            }
        }
        return out.toString();
    }

    private static String t(String lang, String en, String bn) {
        return "bn".equals(lang) ? bn : en;
    }

    private static String fmtNum(long val) {
        return String.format("%,d", val);
    }

    // =========================================================================
    // 1. DASHBOARD (/)
    // =========================================================================
    public String renderDashboard(String lang, String status, String flashMsg) {
        ReliefManagementService.DashboardStats stats = service.computeDashboardStats();
        ReliefRequest[] topPending = service.getPendingRequestsPriorityOrder();
        DistributionRecord[] recentDist = service.getDistributionHistoryRecords("chronological");
        ReliefManagementService.GroupCount[] byCategory = service.getRequestsByDisasterCategory();
        ReliefManagementService.GroupCount[] byDivision = service.getAreasByDivision();
        SupplyItem[] lowStock = service.getLowStockItems();

        StringBuilder body = new StringBuilder();

        // Page Header
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Disaster Response Overview", "দুর্যোগ সাড়া কার্যক্রম সারসংক্ষেপ")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Monitor affected communities, relief requests and distribution operations across Bangladesh.",
                    "বাংলাদেশ জুড়ে ক্ষতিগ্রস্ত এলাকা, ত্রাণ অনুরোধ এবং বিতরণ কার্যক্রম পর্যবেক্ষণ করুন।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<form method='POST' action='/actions/load-demo-data' style='margin:0;'>")
            .append("<input type='hidden' name='lang' value='").append(lang).append("'>")
            .append("<button type='submit' class='btn btn-secondary'>").append(t(lang, "Load Bangladesh Demo Data", "বাংলাদেশ ডেমো ডেটা লোড করুন")).append("</button></form>")
            .append("<a class='btn btn-secondary' href='/areas'>").append(t(lang, "+ Register Area", "+ এলাকা নিবন্ধন")).append("</a>")
            .append("<a class='btn btn-primary' href='/distributions'>").append(t(lang, "Process Next Request", "পরবর্তী অনুরোধ প্রক্রিয়া")).append("</a>")
            .append("</div></div>");

        // 4 Clean Metric Cells
        body.append("<div class='metric-grid'>");
        body.append(metricCell(t(lang, "Affected Areas", "ক্ষতিগ্রস্ত এলাকা"), fmtNum(stats.totalUniqueAreas),
                fmtNum(stats.totalAffectedPopulation) + " " + t(lang, "affected population", "ক্ষতিগ্রস্ত মানুষ"), iconMapPin(), ""));
        body.append(metricCell(t(lang, "Pending Requests", "অপেক্ষমান অনুরোধ"), fmtNum(stats.totalPendingRequests),
                t(lang, "Ordered in Binary Max-Heap", "বাইনারি ম্যাক্স-হিপে সাজানো"), iconInbox(), "is-accent"));
        body.append(metricCell(t(lang, "Critical Requests", "অতি জরুরি অনুরোধ"), fmtNum(stats.criticalRequests),
                stats.highPriorityRequests + " " + t(lang, "high-priority requests", "উচ্চ অগ্রাধিকার অনুরোধ"), iconAlert(), stats.criticalRequests > 0 ? "is-critical" : ""));
        body.append(metricCell(t(lang, "Completed Distributions", "সম্পন্ন বিতরণ"), fmtNum(stats.completedDistributions),
                fmtNum(stats.totalQuantityDistributed) + " " + t(lang, "total units delivered", "মোট ইউনিট বিতরণকৃত"), iconCheck(), "is-accent"));
        body.append("</div>");

        // Balanced 2-Column Operations Grid
        body.append("<div class='layout-two-col'>");

        // LEFT COLUMN: Highest-Priority Requests + Recent Distribution Activity
        body.append("<div class='stack'>");

        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Highest-Priority Pending Requests", "সর্বোচ্চ অগ্রাধিকারের অপেক্ষমান অনুরোধ")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Live root-first order from Java Max-Heap", "জাভা ম্যাক্স-হিপ থেকে সরাসরি অগ্রাধিকার ক্রম")).append("</span>")
            .append("</div><a class='btn btn-sm btn-tertiary' href='/requests'>").append(t(lang, "View all", "সব দেখুন")).append(" &rarr;</a></div>")
            .append("<div class='panel-body flush'>");
        if (topPending.length == 0) {
            body.append(emptyState(lang, t(lang, "No pending relief requests in queue.", "সারিতে কোনো অপেক্ষমান অনুরোধ নেই।"),
                    "/areas", t(lang, "Register Area & Request", "এলাকা ও অনুরোধ নিবন্ধন")));
        } else {
            body.append("<div class='table-wrap'><table><thead><tr><th>").append(t(lang, "Request", "অনুরোধ")).append("</th><th>")
                .append(t(lang, "Community", "এলাকা")).append("</th><th>")
                .append(t(lang, "Supply", "সামগ্রী")).append("</th><th>")
                .append(t(lang, "Urgency", "জরুরি মাত্রা")).append("</th></tr></thead><tbody>");
            int limit = Math.min(5, topPending.length);
            for (int i = 0; i < limit; i++) {
                ReliefRequest r = topPending[i];
                AffectedArea a = r.getAffectedArea();
                SupplyItem sup = service.findSupply(r.getSupplyId());
                String supName = sup != null ? sup.getSupplyName() : r.getSupplyId();
                String unit = sup != null ? sup.getUnit() : "";
                body.append("<tr>")
                    .append("<td><span class='mono cell-primary'>").append(escapeHtml(r.getRequestId())).append("</span><div class='cell-secondary mono'>#").append(r.getArrivalSequence()).append("</div></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(a.getAreaName())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(a.getUpazila())).append(", ").append(escapeHtml(a.getDistrict())).append("</div></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(supName)).append("</div><div class='cell-secondary tabular'>")
                    .append(fmtNum(r.getRequestedQuantity())).append(" ").append(escapeHtml(unit)).append("</div></td>")
                    .append("<td>").append(urgencyBadge(lang, r.getUrgencyLevel())).append("</td>")
                    .append("</tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section>");

        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Recent Distribution Activity", "সাম্প্রতিক বিতরণ কার্যক্রম")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Recorded in Singly Linked List", "সিঙ্গলি লিংকড লিস্টে সংরক্ষিত")).append("</span>")
            .append("</div><a class='btn btn-sm btn-tertiary' href='/history'>").append(t(lang, "View history", "ইতিহাস দেখুন")).append(" &rarr;</a></div>")
            .append("<div class='panel-body flush'>");
        if (recentDist.length == 0) {
            body.append(emptyState(lang, t(lang, "No completed distributions recorded yet.", "এখনও কোনো সম্পন্ন বিতরণ রেকর্ড হয়নি।"),
                    "/distributions", t(lang, "Open Distribution Desk", "বিতরণ ডেস্ক খুলুন")));
        } else {
            body.append("<div class='table-wrap'><table><thead><tr><th>").append(t(lang, "ID", "আইডি")).append("</th><th>")
                .append(t(lang, "Community", "এলাকা")).append("</th><th>")
                .append(t(lang, "Delivered", "বিতরণকৃত")).append("</th><th>")
                .append(t(lang, "Timestamp", "সময়")).append("</th></tr></thead><tbody>");
            int start = Math.max(0, recentDist.length - 5);
            for (int i = recentDist.length - 1; i >= start; i--) {
                DistributionRecord d = recentDist[i];
                body.append("<tr>")
                    .append("<td class='mono cell-primary'>").append(escapeHtml(d.getDistributionId())).append("</td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(d.getAreaName())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(d.getDistrict())).append(", ").append(escapeHtml(d.getDivision())).append("</div></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(d.getSupplyName())).append("</div><div class='cell-secondary tabular'>")
                    .append(fmtNum(d.getDistributedQuantity())).append(" ").append(escapeHtml(d.getUnit() != null ? d.getUnit() : "")).append("</div></td>")
                    .append("<td class='cell-secondary mono'>").append(escapeHtml(d.getDistributionTimestamp())).append("</td>")
                    .append("</tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section>");
        body.append("</div>");

        // RIGHT COLUMN: Disaster Category Chart + Geographic Overview + Low-Stock + Emergency Panel
        body.append("<div class='stack'>");

        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Disaster Category Summary", "দুর্যোগের ধরন সারসংক্ষেপ")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Active pending requests by hazard", "দুর্যোগ অনুযায়ী অপেক্ষমান অনুরোধ")).append("</span>")
            .append("</div></div><div class='panel-body'>")
            .append(renderVerticalChart(byCategory, t(lang, "No active hazard requests to display.", "প্রদর্শনের জন্য কোনো অনুরোধ নেই।")))
            .append("</div></section>");

        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Geographic Overview by Division", "বিভাগ অনুযায়ী ভৌগোলিক চিত্র")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Registered communities & affected population", "নিবন্ধিত এলাকা ও জনসংখ্যা")).append("</span>")
            .append("</div></div><div class='panel-body'>");
        if (byDivision.length == 0) {
            body.append("<p class='panel-subtitle' style='margin:0;'>").append(t(lang, "No areas registered yet.", "এখনও কোনো এলাকা নিবন্ধিত হয়নি।")).append("</p>");
        } else {
            body.append("<div class='hbar-list'>");
            for (int i = 0; i < byDivision.length; i++) {
                int pct = stats.totalUniqueAreas > 0 ? Math.min(100, (int) Math.round((byDivision[i].count * 100.0) / stats.totalUniqueAreas)) : 0;
                body.append("<div class='hbar-row'><div class='hbar-meta'><span><strong>").append(escapeHtml(byDivision[i].label)).append("</strong></span>")
                    .append("<span class='cell-secondary tabular'>").append(byDivision[i].count).append(" ")
                    .append(t(lang, "area(s)", "টি এলাকা")).append(" · ").append(fmtNum(byDivision[i].secondaryTotal)).append(" ")
                    .append(t(lang, "pop.", "জন")).append("</span></div>")
                    .append("<div class='hbar-track'><div class='hbar-fill' style='width:").append(pct).append("%;'></div></div></div>");
            }
            body.append("</div>");
        }
        body.append("</div></section>");

        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Inventory Shortage Alerts", "স্বল্প মজুদ সতর্কতা")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(stats.lowStockItems).append(" ").append(t(lang, "items at or below minimum", "টি সামগ্রী ন্যূনতম সীমায়")).append("</span>")
            .append("</div><a class='btn btn-sm btn-tertiary' href='/inventory'>").append(t(lang, "Inventory", "ইনভেন্টরি")).append(" &rarr;</a></div>")
            .append("<div class='panel-body'>");
        if (lowStock.length == 0) {
            body.append("<span class='badge badge-success'>").append(t(lang, "All stock levels adequate", "সকল মজুদ পর্যাপ্ত")).append("</span>");
        } else {
            body.append("<div class='hbar-list'>");
            int lowLimit = Math.min(4, lowStock.length);
            for (int i = 0; i < lowLimit; i++) {
                SupplyItem s = lowStock[i];
                body.append("<div style='display:flex;justify-content:space-between;align-items:center;gap:8px;'>")
                    .append("<div><div class='cell-primary'>").append(escapeHtml(s.getSupplyName())).append("</div>")
                    .append("<div class='cell-secondary mono'>").append(escapeHtml(s.getSupplyId())).append(" · Min ")
                    .append(fmtNum(s.getMinimumStockLevel())).append(" ").append(escapeHtml(s.getUnit())).append("</div></div>")
                    .append("<span class='badge badge-critical tabular'>").append(fmtNum(s.getAvailableQuantity())).append(" ").append(escapeHtml(s.getUnit())).append("</span></div>");
            }
            body.append("</div>");
        }
        body.append("</div></section>");

        // Compact Emergency Reference Panel
        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Bangladesh Emergency Reference", "বাংলাদেশ জরুরি হেল্পলাইন")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Informational reference only (no auto-dispatch)", "শুধুমাত্র তথ্যমূলক প্রদর্শন")).append("</span>")
            .append("</div></div><div class='panel-body'><div class='emergency-list'>")
            .append(emergencyMini("999", t(lang, "National Emergency", "জাতীয় জরুরি সেবা")))
            .append(emergencyMini("1090", t(lang, "Disaster Warning", "দুর্যোগ পূর্বাভাস")))
            .append(emergencyMini("16163", t(lang, "Fire Service", "ফায়ার সার্ভিস")))
            .append(emergencyMini("16263", t(lang, "Health Helpline", "স্বাস্থ্য সেবা")))
            .append("</div></div></section>");

        body.append("</div></div>");

        return wrapLayout(lang, "/", t(lang, "Overview", "সারসংক্ষেপ"),
                t(lang, "Disaster Response Overview", "দুর্যোগ সাড়া সারসংক্ষেপ"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 2. AFFECTED AREAS (/areas)
    // =========================================================================
    public String renderAreasPage(String lang, String status, String flashMsg, String prefillAreaId, String searchQuery, int page) {
        AffectedArea[] allAreas = service.getUniqueAffectedAreas();
        SupplyItem[] supplies = service.getAllInventoryItems();

        // Filter areas by searchQuery (working array only)
        String q = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        AffectedArea[] filtered;
        if (q.isEmpty()) {
            filtered = allAreas;
        } else {
            int count = 0;
            for (int i = 0; i < allAreas.length; i++) {
                if (matchesAreaFilter(allAreas[i], q)) count++;
            }
            filtered = new AffectedArea[count];
            int idx = 0;
            for (int i = 0; i < allAreas.length; i++) {
                if (matchesAreaFilter(allAreas[i], q)) filtered[idx++] = allAreas[i];
            }
        }

        int perPage = 10;
        int totalPages = Math.max(1, (filtered.length + perPage - 1) / perPage);
        int currentPage = Math.max(1, Math.min(page, totalPages));
        int startIdx = (currentPage - 1) * perPage;
        int endIdx = Math.min(filtered.length, startIdx + perPage);

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Affected Areas", "ক্ষতিগ্রস্ত এলাকাসমূহ")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Register affected communities using Bangladesh administrative tiers and submit relief requests.",
                    "বাংলাদেশের প্রশাসনিক স্তরবিন্যাস অনুযায়ী ক্ষতিগ্রস্ত এলাকা নিবন্ধন ও অনুরোধ জমা দিন।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-open='additionalRequestModal'>")
            .append(t(lang, "+ Additional Request", "+ অতিরিক্ত অনুরোধ")).append("</button>")
            .append("<button type='button' class='btn btn-primary' data-modal-open='registerAreaModal'>")
            .append(t(lang, "+ Register Area", "+ এলাকা নিবন্ধন")).append("</button>")
            .append("</div></div>");

        body.append("<section class='panel'>");
        body.append("<div class='toolbar'>")
            .append("<div class='filter-pills'><span class='count-tag'>").append(filtered.length).append(" ")
            .append(t(lang, "areas listed", "টি এলাকা")).append("</span></div>")
            .append("<form method='GET' action='/areas' style='display:flex;gap:8px;align-items:center;margin:0;'>")
            .append("<input class='inline-filter-input' type='text' name='q' value='").append(escapeHtml(searchQuery))
            .append("' placeholder='").append(t(lang, "Filter by Area ID, name, district, disaster...", "এলাকা, জেলা বা দুর্যোগ খুঁজুন...")).append("'>")
            .append("<button type='submit' class='btn btn-sm btn-secondary'>").append(t(lang, "Filter", "ফিল্টার")).append("</button>");
        if (!q.isEmpty()) {
            body.append("<a class='btn btn-sm btn-tertiary' href='/areas'>").append(t(lang, "Reset", "মুছুন")).append("</a>");
        }
        body.append("</form></div>");

        body.append("<div class='panel-body flush'>");
        if (filtered.length == 0) {
            body.append(emptyState(lang, t(lang, "No affected areas match your filter.", "কোনো ক্ষতিগ্রস্ত এলাকা পাওয়া যায়নি।"), "", ""));
        } else {
            body.append("<div class='table-wrap'><table><thead><tr><th>Area ID</th><th>")
                .append(t(lang, "Area Name", "এলাকার নাম")).append("</th><th>")
                .append(t(lang, "District", "জেলা")).append("</th><th>")
                .append(t(lang, "Upazila", "উপজেলা")).append("</th><th>")
                .append(t(lang, "Disaster Type", "দুর্যোগের ধরন")).append("</th><th class='num-right'>")
                .append(t(lang, "Population Affected", "ক্ষতিগ্রস্ত জনসংখ্যা")).append("</th><th>")
                .append(t(lang, "Damage Level", "ক্ষতির মাত্রা")).append("</th><th class='num-right'>")
                .append(t(lang, "Pending Requests", "অপেক্ষমান অনুরোধ")).append("</th><th>")
                .append(t(lang, "Status", "অবস্থা")).append("</th><th>")
                .append(t(lang, "Actions", "কার্যক্রম")).append("</th></tr></thead><tbody>");

            for (int i = startIdx; i < endIdx; i++) {
                AffectedArea a = filtered[i];
                int pendingCount = service.countPendingRequestsForArea(a.getAreaId());
                String statusBadge = pendingCount > 0
                        ? "<span class='badge badge-high'>" + t(lang, "Active Need", "সক্রিয় চাহিদা") + "</span>"
                        : "<span class='badge badge-success'>" + t(lang, "Fulfilled", "বিতরণ সম্পন্ন") + "</span>";
                body.append("<tr>")
                    .append("<td class='mono cell-primary'>").append(escapeHtml(a.getAreaId())).append("</td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(a.getAreaName())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(a.getLocalityName())).append(" · ").append(escapeHtml(a.getLocalityType())).append(" · ")
                    .append(escapeHtml(a.getCoordinationCommitteeCode())).append("</div></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(a.getDistrict())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(a.getDivision())).append("</div></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(a.getUpazila())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(a.getUnionOrWardDisplay())).append("</div></td>")
                    .append("<td>").append(escapeHtml(a.getDisasterType())).append("</td>")
                    .append("<td class='num-right mono'>").append(fmtNum(a.getAffectedPopulation())).append("</td>")
                    .append("<td>").append(damageBadge(a.getDamageLevel())).append("</td>")
                    .append("<td class='num-right mono'>").append(pendingCount).append("</td>")
                    .append("<td>").append(statusBadge).append("</td>")
                    .append("<td><div style='display:flex;gap:6px;'>")
                    .append("<button type='button' class='btn btn-sm btn-secondary' data-modal-open='additionalRequestModal' data-area-id='")
                    .append(escapeHtml(a.getAreaId())).append("'>+ ").append(t(lang, "Request", "অনুরোধ")).append("</button>")
                    .append("<a class='btn btn-sm btn-tertiary' href='/search?q=").append(escapeHtml(a.getAreaId())).append("&by=AREA_ID'>")
                    .append(t(lang, "Track", "ট্র্যাক")).append("</a></div></td>")
                    .append("</tr>");
            }
            body.append("</tbody></table></div>");

            if (totalPages > 1) {
                body.append("<div class='pagination'><span>").append(t(lang, "Page ", "পৃষ্ঠা "))
                    .append(currentPage).append(" / ").append(totalPages).append("</span><div style='display:flex;gap:6px;'>");
                if (currentPage > 1) {
                    body.append("<a class='btn btn-sm btn-secondary' href='/areas?page=").append(currentPage - 1)
                        .append("&q=").append(escapeHtml(searchQuery)).append("'>").append(t(lang, "Previous", "পূর্ববর্তী")).append("</a>");
                }
                if (currentPage < totalPages) {
                    body.append("<a class='btn btn-sm btn-secondary' href='/areas?page=").append(currentPage + 1)
                        .append("&q=").append(escapeHtml(searchQuery)).append("'>").append(t(lang, "Next", "পরবর্তী")).append("</a>");
                }
                body.append("</div></div>");
            }
        }
        body.append("</div></section>");

        // Modal 1: Register Area & Initial Request (5 Logical Sections + Cascading BD Hints)
        body.append("<div class='modal-backdrop' id='registerAreaModal' role='dialog' aria-modal='true' aria-labelledby='regAreaTitle'>")
            .append("<div class='modal-card'><div class='modal-header'><h3 id='regAreaTitle'>")
            .append(t(lang, "Register Affected Area & Initial Request", "ক্ষতিগ্রস্ত এলাকা ও প্রাথমিক অনুরোধ নিবন্ধন"))
            .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
            .append("<div class='modal-body'>");
        if (supplies.length == 0) {
            body.append("<div class='notice-banner notice-warning'><div>")
                .append(t(lang, "Inventory is empty. Add supply items or load demo data before registering a request.",
                        "ইনভেন্টরি খালি। অনুরোধের আগে সামগ্রী যোগ করুন বা ডেমো ডেটা লোড করুন।"))
                .append("</div><a class='btn btn-sm btn-secondary' href='/inventory'>").append(t(lang, "Open Inventory", "ইনভেন্টরি")).append("</a></div>");
        }
        body.append("<form method='POST' action='/actions/register-area-and-request'>")
            .append("<input type='hidden' name='lang' value='").append(lang).append("'>");

        body.append("<div class='form-section'><h4 class='form-section-title'><span class='step-index'>1</span>")
            .append(t(lang, "Location Information", "অবস্থান সংক্রান্ত তথ্য")).append("</h4><div class='form-grid'>")
            .append(formField("areaName", t(lang, "Area / Cluster Name *", "এলাকার নাম *"), true, "e.g., Gabura Coastal Belt"))
            .append("<div class='form-group'><label>").append(t(lang, "Division *", "বিভাগ *"))
            .append("</label><select id='areaDivisionSelect' name='division'>");
        for (int i = 0; i < DIVISIONS.length; i++) {
            body.append("<option value='").append(DIVISIONS[i]).append("'>").append(DIVISIONS[i]).append("</option>");
        }
        body.append("</select></div>")
            .append("<div class='form-group'><label>").append(t(lang, "District (Zila) *", "জেলা *"))
            .append("</label><input id='areaDistrictInput' list='bdDistrictOptions' type='text' name='district' required placeholder='e.g., Satkhira'><datalist id='bdDistrictOptions'></datalist></div>")
            .append("<div class='form-group'><label>").append(t(lang, "Upazila *", "উপজেলা *"))
            .append("</label><input id='areaUpazilaInput' list='bdUpazilaOptions' type='text' name='upazila' required placeholder='e.g., Shyamnagar'><datalist id='bdUpazilaOptions'></datalist></div>")
            .append(selectField("localGovernmentType", t(lang, "Local Government Type", "স্থানীয় সরকার ধরন"), LOCAL_GOV_TYPES, "Union Parishad"))
            .append(formField("unionName", t(lang, "Union Parishad / Pourashava", "ইউনিয়ন / পৌরসভা"), false, "e.g., Gabura Union"))
            .append(formField("wardNumber", t(lang, "Ward Number", "ওয়ার্ড নম্বর"), false, "e.g., 4"))
            .append(formField("localityName", t(lang, "Village / Mahalla / Char / Haor *", "গ্রাম / মহল্লা / চর / হাওর *"), true, "e.g., Gabura Char"))
            .append(selectField("localityType", t(lang, "Locality Type", "এলাকার ধরন"), LOCALITY_TYPES, "Village"))
            .append(selectField("coordinationLevel", t(lang, "Coordination Tier (Reporting)", "সমন্বয় স্তর"), COORDINATION_LEVELS, "Upazila"))
            .append("</div></div>");

        body.append("<div class='form-section'><h4 class='form-section-title'><span class='step-index'>2</span>")
            .append(t(lang, "Disaster Information", "দুর্যোগের তথ্য")).append("</h4><div class='form-grid'>")
            .append(selectField("disasterType", t(lang, "Disaster Category *", "দুর্যোগের ধরন *"), DISASTER_CATEGORIES, "Cyclone"))
            .append(formField("disasterEventName", t(lang, "Incident / Event Name", "ঘটনার নাম"), false, "e.g., Coastal Surge Exercise"))
            .append("<div class='form-group full-span'><span class='form-helper'>")
            .append(t(lang, "Select the actual incident type manually; hazards are never auto-assigned by location.",
                    "প্রকৃত দুর্যোগের ধরন ম্যানুয়ালি নির্বাচন করুন; অবস্থান অনুযায়ী স্বয়ংক্রিয়ভাবে নির্ধারিত হয় না।"))
            .append("</span></div>")
            .append(formField("warningSource", t(lang, "Warning Source (Optional)", "সতর্কতা উৎস (ঐচ্ছিক)"), false, "e.g., BMD / BWDB FFWC / DDM"))
            .append(formField("warningReference", t(lang, "Bulletin Reference", "বুলেটিন সূত্র"), false, "Manual entry only"))
            .append(formField("warningIssuedAt", t(lang, "Warning Date & Time", "সতর্কতা সময়"), false, "YYYY-MM-DD HH:MM"))
            .append(formField("bmdSignalReference", t(lang, "BMD Signal Reference (Optional)", "BMD সংকেত তথ্য (ঐচ্ছিক)"), false, "Do not fabricate"))
            .append(formField("warningVerificationDate", t(lang, "Verification Date", "যাচাইয়ের তারিখ"), false, "YYYY-MM-DD"))
            .append(formField("warningNotes", t(lang, "Warning Notes", "সতর্কতা নোট"), false, "Manual notes"))
            .append("</div></div>");

        body.append("<div class='form-section'><h4 class='form-section-title'><span class='step-index'>3</span>")
            .append(t(lang, "Affected Population", "ক্ষতিগ্রস্ত জনসংখ্যা")).append("</h4><div class='form-grid cols-3'>")
            .append(numberField("affectedPopulation", t(lang, "Affected Population *", "ক্ষতিগ্রস্ত জনসংখ্যা *"), true, "1", "5000"))
            .append(numberField("affectedHouseholds", t(lang, "Affected Households *", "ক্ষতিগ্রস্ত পরিবার *"), true, "0", "1100"))
            .append(damageSelect("damageLevel", lang))
            .append("</div></div>");

        body.append("<div class='form-section'><h4 class='form-section-title'><span class='step-index'>4</span>")
            .append(t(lang, "Local Conditions", "স্থানীয় অবকাঠামো অবস্থা")).append("</h4><div class='form-grid cols-3'>")
            .append(formField("roadAccessStatus", t(lang, "Road Access", "সড়ক যোগাযোগ"), false, "Passable / Blocked / Boat Only"))
            .append(formField("drinkingWaterStatus", t(lang, "Drinking Water", "পানীয় জল"), false, "Disrupted / Saline / Available"))
            .append(formField("shelterStatus", t(lang, "Shelter Status", "আশ্রয় অবস্থা"), false, "Needed / Occupied / Adequate"))
            .append("</div></div>");

        body.append("<div class='form-section'><h4 class='form-section-title'><span class='step-index'>5</span>")
            .append(t(lang, "Initial Relief Request", "প্রাথমিক ত্রাণ অনুরোধ")).append("</h4><div class='form-grid cols-3'>")
            .append(supplySelect("supplyId", t(lang, "Supply Item *", "ত্রাণ সামগ্রী *"), supplies, lang))
            .append(numberField("requestedQuantity", t(lang, "Quantity *", "পরিমাণ *"), true, "1", "200"))
            .append(urgencySelect("urgencyLevel", lang))
            .append("<div class='form-group full-span'><label>").append(t(lang, "Urgency Justification *", "জরুরি মাত্রার কারণ *"))
            .append("</label><input type='text' name='urgencyJustification' required placeholder='")
            .append(t(lang, "Brief operational justification for this urgency tier", "নির্বাচিত জরুরি মাত্রার সংক্ষিপ্ত কারণ"))
            .append("'></div></div></div>");

        body.append("<div class='form-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
            .append("<button type='submit' class='btn btn-primary'>").append(t(lang, "Register Area & Submit Request", "নিবন্ধন ও অনুরোধ জমা দিন")).append("</button>")
            .append("</div></form></div></div></div>");

        // Modal 2: Additional Request for Existing Area ID
        body.append("<div class='modal-backdrop' id='additionalRequestModal' role='dialog' aria-modal='true' aria-labelledby='addReqTitle'>")
            .append("<div class='modal-card modal-sm'><div class='modal-header'><h3 id='addReqTitle'>")
            .append(t(lang, "Submit Additional Relief Request", "বিদ্যমান এলাকার জন্য অতিরিক্ত অনুরোধ"))
            .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
            .append("<div class='modal-body'><p class='panel-subtitle' style='margin:0 0 14px;'>")
            .append(t(lang, "Locates the existing Area ID using LinearSearch across the Max-Heap and Distribution History.",
                    "ম্যাক্স-হিপ ও বিতরণ ইতিহাসে লিনিয়ার সার্চের মাধ্যমে এলাকা খুঁজে নতুন অনুরোধ যুক্ত করে।"))
            .append("</p><form method='POST' action='/actions/create-request'><input type='hidden' name='lang' value='").append(lang).append("'>")
            .append("<div class='form-grid'>")
            .append("<div class='form-group full-span'><label>").append(t(lang, "Existing Area ID *", "বিদ্যমান এলাকা আইডি *"))
            .append("</label><select id='modalAdditionalAreaId' name='areaId' required><option value=''>-- ")
            .append(t(lang, "Select Area", "এলাকা নির্বাচন করুন")).append(" --</option>");
        for (int i = 0; i < allAreas.length; i++) {
            String sel = allAreas[i].getAreaId().equalsIgnoreCase(prefillAreaId) ? " selected" : "";
            body.append("<option value='").append(escapeHtml(allAreas[i].getAreaId())).append("'").append(sel).append(">")
                .append(escapeHtml(allAreas[i].getAreaId())).append(" — ").append(escapeHtml(allAreas[i].getAreaName()))
                .append(" (").append(escapeHtml(allAreas[i].getUpazila())).append(")</option>");
        }
        body.append("</select></div>")
            .append(supplySelect("supplyId", t(lang, "Supply Item *", "সামগ্রী *"), supplies, lang))
            .append(numberField("requestedQuantity", t(lang, "Quantity *", "পরিমাণ *"), true, "1", "100"))
            .append("<div class='form-group full-span'>").append(urgencySelectInner("urgencyLevel", lang)).append("</div>")
            .append("<div class='form-group full-span'><label>").append(t(lang, "Urgency Justification *", "কারণ *"))
            .append("</label><input type='text' name='urgencyJustification' required placeholder='")
            .append(t(lang, "Short operational justification", "সংক্ষিপ্ত কারণ লিখুন")).append("'></div>")
            .append("</div><div class='form-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
            .append("<button type='submit' class='btn btn-primary'>").append(t(lang, "Add to Max-Heap", "হিপে যুক্ত করুন")).append("</button>")
            .append("</div></form></div></div></div>");

        return wrapLayout(lang, "/areas", t(lang, "Affected Areas", "ক্ষতিগ্রস্ত এলাকা"),
                t(lang, "Affected Areas", "ক্ষতিগ্রস্ত এলাকাসমূহ"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 3. DISASTER EVENTS (/events)
    // =========================================================================
    public String renderEventsPage(String lang, String status, String flashMsg) {
        AffectedArea[] areas = service.getUniqueAffectedAreas();
        SupplyItem[] supplies = service.getAllInventoryItems();

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Disaster Events", "দুর্যোগ ঘটনাবলী")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Manual incident entries and official Bangladesh disaster warning references.",
                    "ম্যানুয়াল দুর্যোগ ঘটনা নিবন্ধন এবং বাংলাদেশের সরকারি সতর্কতা তথ্যসূত্র।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<button type='button' class='btn btn-primary' data-modal-open='recordEventModal'>")
            .append(t(lang, "+ Record Disaster Event", "+ দুর্যোগ ঘটনা নিবন্ধন")).append("</button>")
            .append("</div></div>");

        body.append("<div class='notice-banner notice-info'><div><strong>")
            .append(t(lang, "Manually entered / demonstration information.", "ম্যানুয়ালি প্রবেশকৃত / শিক্ষামূলক প্রদর্শন তথ্য।"))
            .append("</strong> ")
            .append(t(lang, "Official portal links are provided for manual verification; this simulation never retrieves or invents live government alerts.",
                    "সরকারি পোর্টালের লিংকগুলো কেবল ম্যানুয়াল যাচাইয়ের জন্য; এই সিস্টেম লাইভ সরকারি সতর্কতা সংগ্রহ বা তৈরি করে না।"))
            .append("</div></div>");

        body.append("<div class='layout-two-col'>");

        // Events List Table
        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Recorded Disaster Incidents", "সংরক্ষিত দুর্যোগ ঘটনাসমূহ")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(areas.length).append(" ").append(t(lang, "incidents tracked", "টি ঘটনা")).append("</span>")
            .append("</div></div><div class='panel-body flush'>");
        if (areas.length == 0) {
            body.append(emptyState(lang, t(lang, "No disaster incidents recorded yet.", "এখনও কোনো দুর্যোগ ঘটনা রেকর্ড হয়নি।"), "", ""));
        } else {
            body.append("<div class='table-wrap'><table><thead><tr><th>").append(t(lang, "Event Name", "ঘটনার নাম")).append("</th><th>")
                .append(t(lang, "Disaster Category", "দুর্যোগের ধরন")).append("</th><th>")
                .append(t(lang, "Division & District", "বিভাগ ও জেলা")).append("</th><th>")
                .append(t(lang, "Reporting Date", "তারিখ")).append("</th><th>")
                .append(t(lang, "Official Source Ref", "সরকারি সূত্র তথ্য")).append("</th><th>")
                .append(t(lang, "Verification Status", "যাচাই অবস্থা")).append("</th></tr></thead><tbody>");
            for (int i = 0; i < areas.length; i++) {
                AffectedArea a = areas[i];
                String eventTitle = (a.getDisasterEventName() == null || a.getDisasterEventName().isEmpty())
                        ? a.getAreaName() : a.getDisasterEventName();
                boolean isDemo = eventTitle.contains("[DEMO]") || (a.getWarningReference() != null && a.getWarningReference().contains("Fictional"));
                String verifyBadge = isDemo
                        ? "<span class='badge badge-moderate'>" + t(lang, "Demo Simulation", "ডেমো সিমুলেশন") + "</span>"
                        : (a.getWarningVerificationDate() != null && !a.getWarningVerificationDate().trim().isEmpty()
                            ? "<span class='badge badge-success'>" + t(lang, "Verified Manual Entry", "যাচাইকৃত ম্যানুয়াল এন্ট্রি") + "</span>"
                            : "<span class='badge badge-low'>" + t(lang, "Manual Entry", "ম্যানুয়াল এন্ট্রি") + "</span>");
                body.append("<tr>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(eventTitle)).append("</div><div class='cell-secondary mono'>")
                    .append(escapeHtml(a.getAreaId())).append(" · ").append(escapeHtml(nonEmptyOrDash(a.getWarningNotes()))).append("</div></td>")
                    .append("<td><span class='badge badge-low'>").append(escapeHtml(a.getDisasterType())).append("</span></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(a.getDistrict())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(a.getDivision())).append("</div></td>")
                    .append("<td class='mono cell-secondary'>").append(escapeHtml(nonEmptyOrDash(a.getWarningIssuedAt()))).append("</td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(nonEmptyOrDash(a.getWarningSource()))).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(nonEmptyOrDash(a.getWarningReference()))).append("</div></td>")
                    .append("<td>").append(verifyBadge).append("</td>")
                    .append("</tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section>");

        // Official References Panel
        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Official Bangladesh Disaster Portals", "সরকারি বাংলাদেশ দুর্যোগ পোর্টাল")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "External authoritative sources", "সরকারি তথ্যসূত্র")).append("</span>")
            .append("</div></div><div class='panel-body'><div class='hbar-list'>")
            .append(officialLinkRow("Department of Disaster Management (DDM)", "https://ddm.gov.bd/"))
            .append(officialLinkRow("DDM AWARE Platform", "https://aware.ddm.gov.bd/"))
            .append(officialLinkRow("Flood Forecasting & Warning Centre (FFWC, BWDB)", "https://ffwc.gov.bd/"))
            .append(officialLinkRow("BDRCS Cyclone Preparedness Programme (CPP)", "https://bdrcs.org/cyclone-preparedness-programm-cpp/"))
            .append("</div><p class='panel-subtitle' style='margin:14px 0 0;'>")
            .append(t(lang, "CPP distributes official Bangladesh Meteorological Department (BMD) cyclone warnings. ReliefLink records manual references only and never interprets or generates signals.",
                    "সিপিপি বাংলাদেশ আবহাওয়া অধিদপ্তরের (BMD) সরকারি ঘূর্ণিঝড় সতর্কতা প্রচার করে। এই সিস্টেম কেবল ম্যানুয়াল সূত্র সংরক্ষণ করে।"))
            .append("</p></div></section>");

        body.append("</div>");

        // Record Disaster Event Modal
        body.append("<div class='modal-backdrop' id='recordEventModal' role='dialog' aria-modal='true' aria-labelledby='recEvtTitle'>")
            .append("<div class='modal-card'><div class='modal-header'><h3 id='recEvtTitle'>")
            .append(t(lang, "Record Manual Disaster Event", "ম্যানুয়াল দুর্যোগ ঘটনা সংরক্ষণ"))
            .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
            .append("<div class='modal-body'><form method='POST' action='/actions/register-event'>")
            .append("<input type='hidden' name='lang' value='").append(lang).append("'><div class='form-grid'>")
            .append(formField("disasterEventName", t(lang, "Event Name *", "ঘটনার নাম *"), true, "e.g., Monsoon Surge Simulation"))
            .append(selectField("disasterType", t(lang, "Disaster Category *", "দুর্যোগের ধরন *"), DISASTER_CATEGORIES, "Monsoon Flood"))
            .append(selectField("division", t(lang, "Division *", "বিভাগ *"), DIVISIONS, "Sylhet"))
            .append(formField("district", t(lang, "Affected District *", "ক্ষতিগ্রস্ত জেলা *"), true, "e.g., Sunamganj"))
            .append(formField("upazila", t(lang, "Upazila *", "উপজেলা *"), true, "e.g., Tahirpur"))
            .append(formField("areaName", t(lang, "Affected Cluster *", "ক্ষতিগ্রস্ত এলাকা *"), true, "e.g., Tanguar Haor North"))
            .append(formField("warningSource", t(lang, "Source Authority", "উৎস সংস্থা"), false, "e.g., DDM / BWDB FFWC"))
            .append(formField("warningReference", t(lang, "Bulletin / Source Reference", "বুলেটিন সূত্র"), false, "Manual reference"))
            .append(formField("warningIssuedAt", t(lang, "Reporting / Warning Date", "সতর্কতা তারিখ ও সময়"), false, "YYYY-MM-DD HH:MM"))
            .append(formField("bmdSignalReference", t(lang, "Optional BMD Signal Ref", "ঐচ্ছিক BMD সংকেত"), false, "Do not fabricate"))
            .append(formField("warningVerificationDate", t(lang, "Last Verification Date", "সর্বশেষ যাচাই তারিখ"), false, "YYYY-MM-DD"))
            .append(formField("warningNotes", t(lang, "Remarks", "মন্তব্য"), false, "Manual observations"))
            .append(supplySelect("supplyId", t(lang, "Initial Assessment Supply *", "প্রাথমিক সামগ্রী *"), supplies, lang))
            .append(numberField("requestedQuantity", t(lang, "Initial Quantity *", "পরিমাণ *"), true, "1", "100"))
            .append("<div class='form-group full-span'>").append(urgencySelectInner("urgencyLevel", lang)).append("</div>")
            .append("</div><div class='form-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
            .append("<button type='submit' class='btn btn-primary'>").append(t(lang, "Save Event", "সংরক্ষণ করুন")).append("</button>")
            .append("</div></form></div></div></div>");

        return wrapLayout(lang, "/events", t(lang, "Disaster Events", "দুর্যোগ ঘটনাবলী"),
                t(lang, "Disaster Events", "দুর্যোগ ঘটনাবলী"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 4. RELIEF REQUEST MANAGEMENT (/requests)
    // =========================================================================
    public String renderRequestsPage(String lang, String status, String flashMsg) {
        ReliefRequest[] ordered = service.getPendingRequestsPriorityOrder();
        ReliefManagementService.DashboardStats stats = service.computeDashboardStats();

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Relief Request Management", "ত্রাণ অনুরোধ ব্যবস্থাপনা")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Priority queue ordered strictly by the Java Binary Max-Heap (higher urgency first; FIFO arrival tie-breaking).",
                    "জাভা বাইনারি ম্যাক্স-হিপ অনুযায়ী অগ্রাধিকার সারি (বেশি জরুরি আগে; সমান জরুরিতে আগে আসা ক্রম আগে)।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<a class='btn btn-secondary' href='/areas'>").append(t(lang, "+ New Request", "+ নতুন অনুরোধ")).append("</a>");
        if (ordered.length > 0) {
            body.append("<a class='btn btn-primary' href='/distributions'>").append(t(lang, "Process Next Request", "পরবর্তী অনুরোধ প্রক্রিয়া")).append("</a>");
        }
        body.append("</div></div>");

        // Summary Strip
        body.append("<div class='metric-grid'>")
            .append(metricCell(t(lang, "Total Pending", "মোট অপেক্ষমান"), fmtNum(ordered.length), t(lang, "Inside Max-Heap", "ম্যাক্স-হিপে আছে"), iconInbox(), "is-accent"))
            .append(metricCell(t(lang, "Critical (5)", "অতি জরুরি (৫)"), fmtNum(stats.criticalRequests), t(lang, "Top response tier", "সর্বোচ্চ স্তর"), iconAlert(), stats.criticalRequests > 0 ? "is-critical" : ""))
            .append(metricCell(t(lang, "High (4)", "উচ্চ (৪)"), fmtNum(stats.highPriorityRequests), t(lang, "Severe unmet need", "তীব্র চাহিদা"), iconAlert(), ""))
            .append(metricCell(t(lang, "Next Heap Root", "পরবর্তী হিপ রুট"), ordered.length > 0 ? ordered[0].getRequestId() : "—",
                    ordered.length > 0 ? ordered[0].getAffectedArea().getAreaName() : t(lang, "Queue empty", "সারি খালি"), iconCheck(), ""))
            .append("</div>");

        body.append("<div class='layout-two-col'>");

        // Priority-Ordered Queue Table
        body.append("<section class='panel'>");
        body.append("<div class='toolbar'><div class='filter-pills'>")
            .append("<button type='button' class='pill-tab active' data-filter-table='requestsTable' data-filter-val='ALL'>").append(t(lang, "All", "সব")).append("</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='requestsTable' data-filter-val='5'>").append(t(lang, "Critical", "অতি জরুরি")).append("</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='requestsTable' data-filter-val='4'>").append(t(lang, "High", "উচ্চ")).append("</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='requestsTable' data-filter-val='3'>").append(t(lang, "Moderate", "মাঝারি")).append("</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='requestsTable' data-filter-val='2'>").append(t(lang, "Low", "নিম্ন")).append("</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='requestsTable' data-filter-val='1'>").append(t(lang, "Minimal", "ন্যূনতম")).append("</button>")
            .append("</div><input type='text' class='inline-filter-input' data-search-table='requestsTable' placeholder='")
            .append(t(lang, "Filter queue...", "সারি ফিল্টার করুন...")).append("'></div>");

        body.append("<div class='panel-body flush'>");
        if (ordered.length == 0) {
            body.append(emptyState(lang, t(lang, "The Binary Max-Heap is currently empty.", "বাইনারি ম্যাক্স-হিপ বর্তমানে খালি।"),
                    "/areas", t(lang, "Register Request", "অনুরোধ নিবন্ধন")));
        } else {
            body.append("<div class='table-wrap'><table id='requestsTable'><thead><tr><th>#</th><th>Request ID</th><th>")
                .append(t(lang, "Area", "এলাকা")).append("</th><th>")
                .append(t(lang, "Supply & Qty", "সামগ্রী ও পরিমাণ")).append("</th><th>")
                .append(t(lang, "Urgency", "জরুরি মাত্রা")).append("</th><th>")
                .append(t(lang, "Seq", "ক্রম")).append("</th></tr></thead><tbody>");
            for (int i = 0; i < ordered.length; i++) {
                ReliefRequest r = ordered[i];
                AffectedArea a = r.getAffectedArea();
                SupplyItem sup = service.findSupply(r.getSupplyId());
                String supName = sup != null ? sup.getSupplyName() : r.getSupplyId();
                String unit = sup != null ? sup.getUnit() : "";
                String hierarchy = a.getDivision() + " -> " + a.getDistrict() + " -> " + a.getUpazila() + " (" + a.getUnionOrWardDisplay() + ", " + a.getLocalityName() + ")";
                String rowCls = i == 0 ? " class='row-selected'" : "";
                body.append("<tr").append(rowCls)
                    .append(" style='cursor:pointer;'")
                    .append(" data-filter-cat='").append(r.getUrgencyLevel()).append("'")
                    .append(" data-req-id='").append(escapeHtml(r.getRequestId())).append("'")
                    .append(" data-req-area='").append(escapeHtml(a.getAreaId() + " — " + a.getAreaName())).append("'")
                    .append(" data-req-hierarchy='").append(escapeHtml(hierarchy)).append("'")
                    .append(" data-req-disaster='").append(escapeHtml(a.getDisasterType())).append("'")
                    .append(" data-req-supply='").append(escapeHtml(supName + " (" + r.getSupplyId() + ")")).append("'")
                    .append(" data-req-qty='").append(escapeHtml(fmtNum(r.getRequestedQuantity()) + " " + unit)).append("'")
                    .append(" data-req-urgency='").append(escapeHtml(r.getUrgencyLevel() + " — " + ReliefRequest.getUrgencyLabel(r.getUrgencyLevel()))).append("'")
                    .append(" data-req-just='").append(escapeHtml(r.getUrgencyJustification())).append("'")
                    .append(" data-req-time='").append(escapeHtml("Seq #" + r.getArrivalSequence() + " · " + r.getCreationTimestamp())).append("'>")
                    .append("<td class='mono'>").append(i + 1).append(i == 0 ? " ★" : "").append("</td>")
                    .append("<td class='mono cell-primary'>").append(escapeHtml(r.getRequestId())).append("</td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(a.getAreaName())).append("</div><div class='cell-secondary'>")
                    .append(escapeHtml(a.getDistrict())).append(" · ").append(escapeHtml(a.getDisasterType())).append("</div></td>")
                    .append("<td><div class='cell-primary'>").append(escapeHtml(supName)).append("</div><div class='cell-secondary tabular'>")
                    .append(fmtNum(r.getRequestedQuantity())).append(" ").append(escapeHtml(unit)).append("</div></td>")
                    .append("<td>").append(urgencyBadge(lang, r.getUrgencyLevel())).append("</td>")
                    .append("<td class='mono cell-secondary'>#").append(r.getArrivalSequence()).append("</td>")
                    .append("</tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section>");

        // Request Detail Panel (defaults to Heap Root, updates on row click)
        body.append("<section class='panel sticky-detail' id='requestDetailPanel'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Request Detail", "অনুরোধের বিস্তারিত")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Click any row to inspect full details", "বিস্তারিত দেখতে যেকোনো সারিতে ক্লিক করুন")).append("</span>")
            .append("</div></div><div class='panel-body'>");
        if (ordered.length == 0) {
            body.append("<p class='panel-subtitle' style='margin:0;'>").append(t(lang, "No pending request selected.", "কোনো অনুরোধ নির্বাচিত নেই।")).append("</p>");
        } else {
            ReliefRequest first = ordered[0];
            AffectedArea fa = first.getAffectedArea();
            SupplyItem fsup = service.findSupply(first.getSupplyId());
            String fSupLabel = (fsup != null ? fsup.getSupplyName() : first.getSupplyId()) + " (" + first.getSupplyId() + ")";
            String fQtyLabel = fmtNum(first.getRequestedQuantity()) + " " + (fsup != null ? fsup.getUnit() : "");
            String fHierarchy = fa.getDivision() + " -> " + fa.getDistrict() + " -> " + fa.getUpazila() + " (" + fa.getUnionOrWardDisplay() + ", " + fa.getLocalityName() + ")";
            String fUrgCls = first.getUrgencyLevel() == 5 ? "badge-critical" : (first.getUrgencyLevel() == 4 ? "badge-high" : (first.getUrgencyLevel() == 3 ? "badge-moderate" : (first.getUrgencyLevel() == 2 ? "badge-low" : "badge-minimal")));
            body.append("<div class='kv-list'>")
                .append(kvItem("Request ID", "<span id='detailReqId' class='mono'>" + escapeHtml(first.getRequestId()) + "</span>"))
                .append(kvItem(t(lang, "Urgency", "জরুরি মাত্রা"), "<span id='detailReqUrgency' class='badge " + fUrgCls + "'>" + escapeHtml(first.getUrgencyLevel() + " · " + ReliefRequest.getUrgencyLabel(first.getUrgencyLevel())) + "</span>"))
                .append(kvItemFull(t(lang, "Affected Area", "ক্ষতিগ্রস্ত এলাকা"), "<span id='detailReqArea'>" + escapeHtml(fa.getAreaId() + " — " + fa.getAreaName()) + "</span>"))
                .append(kvItemFull(t(lang, "Location Hierarchy", "প্রশাসনিক অবস্থান"), "<span id='detailReqHierarchy'>" + escapeHtml(fHierarchy) + "</span>"))
                .append(kvItem(t(lang, "Disaster Type", "দুর্যোগের ধরন"), "<span id='detailReqDisaster'>" + escapeHtml(fa.getDisasterType()) + "</span>"))
                .append(kvItem(t(lang, "Arrival Timestamp", "আগমন সময়"), "<span id='detailReqTime' class='mono'>" + escapeHtml("Seq #" + first.getArrivalSequence() + " · " + first.getCreationTimestamp()) + "</span>"))
                .append(kvItem(t(lang, "Supply Requested", "অনুরোধকৃত সামগ্রী"), "<span id='detailReqSupply'>" + escapeHtml(fSupLabel) + "</span>"))
                .append(kvItem(t(lang, "Quantity", "পরিমাণ"), "<span id='detailReqQty' class='mono'>" + escapeHtml(fQtyLabel) + "</span>"))
                .append(kvItemFull(t(lang, "Justification", "কারণ"), "<span id='detailReqJust'>" + escapeHtml(first.getUrgencyJustification()) + "</span>"))
                .append("</div>");
        }
        body.append("</div></section>");

        body.append("</div>");

        return wrapLayout(lang, "/requests", t(lang, "Relief Requests", "ত্রাণ অনুরোধ"),
                t(lang, "Relief Request Management", "ত্রাণ অনুরোধ ব্যবস্থাপনা"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 5. INVENTORY MANAGEMENT (/inventory)
    // =========================================================================
    public String renderInventoryPage(String lang, String status, String flashMsg, String searchQuery) {
        SupplyItem[] items = (searchQuery == null || searchQuery.trim().isEmpty())
                ? service.getAllInventoryItems()
                : service.searchInventory(searchQuery);
        SupplyItem[] lowStock = service.getLowStockItems();
        ReliefInventory inv = service.getInventory();

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Inventory Management", "ইনভেন্টরি ব্যবস্থাপনা")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Fixed-capacity SupplyItem[] array with negative-stock prevention and linear search.",
                    "নেগেটিভ মজুদ প্রতিরোধ ও লিনিয়ার সার্চসহ নির্দিষ্ট-ধারণক্ষমতার ইনভেন্টরি অ্যারে।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<button type='button' class='btn btn-primary' data-modal-open='addSupplyModal'>")
            .append(t(lang, "+ Add Supply", "+ সামগ্রী যোগ")).append("</button>")
            .append("</div></div>");

        // Summary Bar
        body.append("<div class='metric-grid'>")
            .append(metricCell(t(lang, "Total Supply Items", "মোট সামগ্রী"), fmtNum(inv.size()), t(lang, "Stored in SupplyItem[]", "অ্যারেতে সংরক্ষিত"), iconBox(), "is-accent"))
            .append(metricCell(t(lang, "Array Capacity", "অ্যারে ধারণক্ষমতা"), inv.size() + " / " + inv.getCapacity(), t(lang, "Fixed configurable ceiling", "সর্বোচ্চ ধারণক্ষমতা"), iconLayers(), ""))
            .append(metricCell(t(lang, "Low-Stock Count", "স্বল্প মজুদ সংখ্যা"), fmtNum(lowStock.length), t(lang, "At or below minimum level", "ন্যূনতম সীমার নিচে"), iconAlert(), lowStock.length > 0 ? "is-critical" : ""))
            .append(metricCell(t(lang, "Search Algorithm", "অনুসন্ধান অ্যালগরিদম"), "O(n)", t(lang, "Sequential array scan", "সিকোয়েন্সিয়াল অ্যারে স্ক্যান"), iconSearch(), ""))
            .append("</div>");

        body.append("<section class='panel'>");
        body.append("<div class='toolbar'><div class='filter-pills'>")
            .append("<button type='button' class='pill-tab active' data-filter-table='inventoryTable' data-filter-val='ALL'>").append(t(lang, "All Categories", "সব বিভাগ")).append("</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='inventoryTable' data-filter-val='Food'>Food</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='inventoryTable' data-filter-val='Water'>Water</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='inventoryTable' data-filter-val='Health and Hygiene'>Health &amp; Hygiene</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='inventoryTable' data-filter-val='Shelter'>Shelter</button>")
            .append("<button type='button' class='pill-tab' data-filter-table='inventoryTable' data-filter-val='Emergency Equipment'>Equipment</button>")
            .append("</div><form method='GET' action='/inventory' style='display:flex;gap:8px;margin:0;'>")
            .append("<input class='inline-filter-input' type='text' name='q' value='").append(escapeHtml(searchQuery))
            .append("' placeholder='").append(t(lang, "Java array search (ID, name)...", "আইডি বা নাম দিয়ে খুঁজুন...")).append("'>")
            .append("<button type='submit' class='btn btn-sm btn-secondary'>").append(t(lang, "Search", "খুঁজুন")).append("</button>");
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            body.append("<a class='btn btn-sm btn-tertiary' href='/inventory'>").append(t(lang, "Clear", "মুছুন")).append("</a>");
        }
        body.append("</form></div>");

        body.append("<div class='panel-body flush'>");
        if (items.length == 0) {
            body.append(emptyState(lang, t(lang, "No supply items found.", "কোনো সামগ্রী পাওয়া যায়নি।"), "", ""));
        } else {
            body.append("<div class='table-wrap'><table id='inventoryTable'><thead><tr><th>Supply ID</th><th>")
                .append(t(lang, "Supply Name", "সামগ্রীর নাম")).append("</th><th>")
                .append(t(lang, "Category", "বিভাগ")).append("</th><th class='num-right'>")
                .append(t(lang, "Available Quantity", "উপলব্ধ পরিমাণ")).append("</th><th>")
                .append(t(lang, "Unit", "একক")).append("</th><th class='num-right'>")
                .append(t(lang, "Min Threshold", "ন্যূনতম সীমা")).append("</th><th>")
                .append(t(lang, "Stock Level", "মজুদের অবস্থা")).append("</th><th>")
                .append(t(lang, "Actions", "কার্যক্রম")).append("</th></tr></thead><tbody>");
            for (int i = 0; i < items.length; i++) {
                SupplyItem item = items[i];
                int pct = item.getMinimumStockLevel() > 0
                        ? Math.min(100, (int) Math.round((item.getAvailableQuantity() * 100.0) / (item.getMinimumStockLevel() * 2.0)))
                        : 100;
                String fillClass = item.isLowStock() ? "fill-critical" : "fill-success";
                body.append("<tr data-filter-cat='").append(escapeHtml(item.getCategory())).append("'>")
                    .append("<td class='mono cell-primary'>").append(escapeHtml(item.getSupplyId())).append("</td>")
                    .append("<td class='cell-primary'>").append(escapeHtml(item.getSupplyName())).append("</td>")
                    .append("<td class='cell-secondary'>").append(escapeHtml(item.getCategory())).append("</td>")
                    .append("<td class='num-right mono cell-primary'>").append(fmtNum(item.getAvailableQuantity())).append("</td>")
                    .append("<td class='cell-secondary'>").append(escapeHtml(item.getUnit())).append("</td>")
                    .append("<td class='num-right mono cell-secondary'>").append(fmtNum(item.getMinimumStockLevel())).append("</td>")
                    .append("<td style='min-width:140px;'><div style='display:flex;align-items:center;gap:8px;'>")
                    .append("<div class='hbar-track' style='flex:1;'><div class='hbar-fill ").append(fillClass).append("' style='width:").append(pct).append("%;'></div></div>")
                    .append(item.isLowStock()
                            ? "<span class='badge badge-critical'>" + t(lang, "Low", "স্বল্প") + "</span>"
                            : "<span class='badge badge-success'>" + t(lang, "OK", "পর্যাপ্ত") + "</span>")
                    .append("</div></td>")
                    .append("<td><button type='button' class='btn btn-sm btn-secondary' data-modal-open='updateStockModal' data-supply-id='")
                    .append(escapeHtml(item.getSupplyId())).append("' data-supply-name='").append(escapeHtml(item.getSupplyName()))
                    .append("' data-supply-qty='").append(item.getAvailableQuantity()).append("' data-supply-min='").append(item.getMinimumStockLevel())
                    .append("'>").append(t(lang, "Update Stock", "হালনাগাদ")).append("</button></td>")
                    .append("</tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section>");

        // Modal: Add Supply (with 24 Bangladesh Suggestions)
        body.append("<div class='modal-backdrop' id='addSupplyModal' role='dialog' aria-modal='true' aria-labelledby='addSupTitle'>")
            .append("<div class='modal-card'><div class='modal-header'><h3 id='addSupTitle'>")
            .append(t(lang, "Add Relief Supply Item", "নতুন ত্রাণ সামগ্রী যোগ করুন"))
            .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
            .append("<div class='modal-body'>")
            .append("<div class='form-helper' style='margin-bottom:8px;'>")
            .append(t(lang, "Quick-fill Bangladeshi relief supply suggestions (enter initial quantity manually):",
                    "বাংলাদেশ-উপযোগী ত্রাণ সামগ্রীর পরামর্শ (ক্লিক করে নাম ও একক পূরণ করুন):")).append("</div>")
            .append("<div class='preset-chips'>")
            .append(presetChip("Rice", "Food", "kg")).append(presetChip("Lentils", "Food", "kg"))
            .append(presetChip("Dry Food Packages", "Food", "packets")).append(presetChip("Edible Oil", "Food", "litres"))
            .append(presetChip("Biscuits", "Food", "cartons")).append(presetChip("Baby Food Packages", "Food", "packets"))
            .append(presetChip("Drinking Water", "Water", "litres")).append(presetChip("Water Containers", "Water", "pieces"))
            .append(presetChip("Water Purification Tablets", "Water", "packets")).append(presetChip("ORS Sachets", "Health and Hygiene", "sachets"))
            .append(presetChip("First Aid Kits", "Health and Hygiene", "kits")).append(presetChip("Hygiene Kits", "Health and Hygiene", "kits"))
            .append(presetChip("Sanitary Pads", "Health and Hygiene", "packets")).append(presetChip("Soap", "Health and Hygiene", "pieces"))
            .append(presetChip("Mosquito Nets", "Health and Hygiene", "pieces")).append(presetChip("Blankets", "Shelter", "pieces"))
            .append(presetChip("Tarpaulins", "Shelter", "rolls")).append(presetChip("Shelter Kits", "Shelter", "kits"))
            .append(presetChip("Ropes", "Shelter", "rolls")).append(presetChip("Life Jackets", "Emergency Equipment", "pieces"))
            .append(presetChip("Flashlights", "Emergency Equipment", "pieces")).append(presetChip("Solar Lamps", "Emergency Equipment", "pieces"))
            .append(presetChip("Raincoats", "Emergency Equipment", "pieces")).append(presetChip("Warm Clothing", "Emergency Equipment", "pieces"))
            .append("</div>")
            .append("<form method='POST' action='/actions/add-supply'><input type='hidden' name='lang' value='").append(lang).append("'>")
            .append("<div class='form-grid'>")
            .append(formField("supplyId", t(lang, "Supply ID (blank = auto)", "সামগ্রী আইডি (ফাঁকা = স্বয়ংক্রিয়)"), false, "e.g., SUP-020"))
            .append("<div class='form-group'><label>").append(t(lang, "Supply Name *", "সামগ্রীর নাম *"))
            .append("</label><input id='supplyNameInput' type='text' name='supplyName' required placeholder='e.g., Drinking Water'></div>")
            .append("<div class='form-group'><label>").append(t(lang, "Category *", "বিভাগ *"))
            .append("</label><select id='supplyCategorySelect' name='category'>");
        for (int i = 0; i < SUPPLY_CATEGORIES.length; i++) {
            body.append("<option value='").append(SUPPLY_CATEGORIES[i]).append("'>").append(SUPPLY_CATEGORIES[i]).append("</option>");
        }
        body.append("</select></div>")
            .append("<div class='form-group'><label>").append(t(lang, "Unit *", "একক *"))
            .append("</label><select id='supplyUnitSelect' name='unit'>");
        for (int i = 0; i < SUPPLY_UNITS.length; i++) {
            body.append("<option value='").append(SUPPLY_UNITS[i]).append("'>").append(SUPPLY_UNITS[i]).append("</option>");
        }
        body.append("</select></div>")
            .append(numberField("availableQuantity", t(lang, "Initial Quantity *", "প্রাথমিক মজুদ *"), true, "0", "500"))
            .append(numberField("minimumStockLevel", t(lang, "Minimum Stock Level *", "ন্যূনতম সীমা *"), true, "0", "100"))
            .append("</div><div class='form-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
            .append("<button type='submit' class='btn btn-primary'>").append(t(lang, "Add Supply Item", "যোগ করুন")).append("</button>")
            .append("</div></form></div></div></div>");

        // Modal: Update Stock
        body.append("<div class='modal-backdrop' id='updateStockModal' role='dialog' aria-modal='true' aria-labelledby='updSupTitle'>")
            .append("<div class='modal-card modal-sm'><div class='modal-header'><h3 id='updSupTitle'>")
            .append(t(lang, "Update Stock & Threshold", "মজুদ ও ন্যূনতম সীমা হালনাগাদ"))
            .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
            .append("<div class='modal-body'><p id='modalUpdateSupplyName' class='cell-primary' style='margin:0 0 14px;'></p>")
            .append("<form method='POST' action='/actions/update-stock'><input type='hidden' name='lang' value='").append(lang).append("'>")
            .append("<input type='hidden' id='modalUpdateSupplyId' name='supplyId' value=''>")
            .append("<div class='form-grid'>")
            .append("<div class='form-group'><label>").append(t(lang, "Available Quantity *", "উপলব্ধ পরিমাণ *"))
            .append("</label><input id='modalUpdateQty' type='number' name='availableQuantity' min='0' required></div>")
            .append("<div class='form-group'><label>").append(t(lang, "Minimum Stock Level *", "ন্যূনতম সীমা *"))
            .append("</label><input id='modalUpdateMin' type='number' name='minimumStockLevel' min='0' required></div>")
            .append("</div><div class='form-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
            .append("<button type='submit' class='btn btn-primary'>").append(t(lang, "Save Changes", "সংরক্ষণ করুন")).append("</button>")
            .append("</div></form></div></div></div>");

        return wrapLayout(lang, "/inventory", t(lang, "Inventory", "ইনভেন্টরি"),
                t(lang, "Inventory Management", "ইনভেন্টরি ব্যবস্থাপনা"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 6. DISTRIBUTION MANAGEMENT (/distributions)
    // =========================================================================
    public String renderDistributionsPage(
            String lang, String status, String flashMsg, String sortOrder,
            String shortageSupplyId, String shortageQty) {
        ReliefRequest nextReq = service.peekNextRequest();
        DistributionRecord[] records = service.getDistributionHistoryRecords(sortOrder);

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Distribution Management", "বিতরণ ব্যবস্থাপনা")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Inspect the highest-priority heap request, verify available stock, and confirm atomic dispatch.",
                    "হিপের সর্বোচ্চ অগ্রাধিকার অনুরোধ যাচাই করে নিরাপদভাবে ত্রাণ বিতরণ সম্পন্ন করুন।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<a class='btn btn-secondary' href='/requests'>").append(t(lang, "View Queue", "সারি দেখুন")).append("</a>")
            .append("<a class='btn btn-secondary' href='/history'>").append(t(lang, "Full History", "সম্পূর্ণ ইতিহাস")).append("</a>")
            .append("</div></div>");

        // Primary Processing Console
        body.append("<section class='panel' style='margin-bottom:24px;'><div class='panel-header'><div class='panel-title-group'>")
            .append("<h2 class='panel-title'>").append(t(lang, "Next Request in Priority Queue (Max-Heap Root)", "অগ্রাধিকার সারির পরবর্তী অনুরোধ (হিপ রুট)")).append("</h2>")
            .append("<span class='panel-subtitle'>").append(t(lang, "Synchronized transaction · zero partial deduction on shortage", "সিনক্রোনাইজড লেনদেন · ঘাটতিতে কোনো আংশিক কর্তন নেই")).append("</span>")
            .append("</div></div><div class='panel-body'>");

        if (nextReq == null) {
            body.append(emptyState(lang, t(lang, "No pending requests in the Binary Max-Heap to process.",
                    "প্রক্রিয়াকরণের জন্য ম্যাক্স-হিপে কোনো অপেক্ষমান অনুরোধ নেই।"), "/areas", t(lang, "Register Request", "অনুরোধ নিবন্ধন")));
        } else {
            AffectedArea area = nextReq.getAffectedArea();
            SupplyItem item = service.findSupply(nextReq.getSupplyId());
            int available = item != null ? item.getAvailableQuantity() : 0;
            int requested = nextReq.getRequestedQuantity();
            int remaining = available - requested;
            boolean sufficient = item != null && available >= requested;
            String unit = item != null ? item.getUnit() : "";
            String fullLoc = area.getDivision() + " -> " + area.getDistrict() + " -> " + area.getUpazila()
                    + " (" + area.getUnionOrWardDisplay() + ", " + area.getLocalityName() + ")";

            body.append("<div class='grid-2' style='margin-bottom:16px;'>");
            body.append("<div class='kv-list'>")
                .append(kvItem("Request ID", "<span class='mono'>" + escapeHtml(nextReq.getRequestId()) + " (Seq #" + nextReq.getArrivalSequence() + ")</span>"))
                .append(kvItem(t(lang, "Request Priority", "অনুরোধ অগ্রাধিকার"), urgencyBadge(lang, nextReq.getUrgencyLevel())))
                .append(kvItemFull(t(lang, "Area & Location", "এলাকা ও অবস্থান"), escapeHtml(area.getAreaId() + " — " + area.getAreaName() + " · " + fullLoc)))
                .append(kvItem(t(lang, "Disaster Type", "দুর্যোগের ধরন"), escapeHtml(area.getDisasterType())))
                .append(kvItem(t(lang, "Population Affected", "ক্ষতিগ্রস্ত জনসংখ্যা"), "<span class='mono'>" + fmtNum(area.getAffectedPopulation()) + "</span>"))
                .append(kvItemFull(t(lang, "Justification", "কারণ"), escapeHtml(nextReq.getUrgencyJustification())))
                .append("</div>");

            body.append("<div class='kv-list'>")
                .append(kvItem(t(lang, "Requested Supply", "অনুরোধকৃত সামগ্রী"), escapeHtml(item != null ? item.getSupplyName() : nextReq.getSupplyId()) + " (" + escapeHtml(nextReq.getSupplyId()) + ")"))
                .append(kvItem(t(lang, "Required Quantity", "প্রয়োজনীয় পরিমাণ"), "<span class='mono'>" + fmtNum(requested) + " " + escapeHtml(unit) + "</span>"))
                .append(kvItem(t(lang, "Available Quantity", "উপলব্ধ পরিমাণ"), "<span class='mono'>" + fmtNum(available) + " " + escapeHtml(unit) + "</span>"))
                .append(kvItem(t(lang, "Expected Remaining", "বিতরণ পরবর্তী মজুদ"),
                        sufficient
                                ? "<span class='badge badge-success mono'>" + fmtNum(remaining) + " " + escapeHtml(unit) + "</span>"
                                : "<span class='badge badge-critical mono'>-" + fmtNum(requested - available) + " " + escapeHtml(unit) + " (" + t(lang, "Shortage", "ঘাটতি") + ")</span>"))
                .append("</div></div>");

            if (!sufficient && item != null) {
                int suggestedAdd = Math.max(1, requested - available);
                body.append("<div class='notice-banner notice-warning' style='flex-direction:column;'>")
                    .append("<div><strong>").append(t(lang, "Insufficient Stock:", "অপর্যাপ্ত মজুদ:")).append("</strong> ")
                    .append(t(lang, "Confirming dispatch now will leave stock untouched and reinsert this request at its original arrival sequence. Replenish stock below to fulfill:",
                            "এখন প্রক্রিয়া করলে মজুদ অপরিবর্তিত থাকবে এবং অনুরোধটি মূল আগমন ক্রমসহ হিপে ফিরে যাবে। নিচে মজুদ যোগ করুন:"))
                    .append("</div><form method='POST' action='/actions/replenish-stock' style='display:flex;gap:8px;align-items:center;flex-wrap:wrap;margin:0;'>")
                    .append("<input type='hidden' name='lang' value='").append(lang).append("'>")
                    .append("<input type='hidden' name='returnTo' value='/distributions'>")
                    .append("<input type='hidden' name='supplyId' value='").append(escapeHtml(item.getSupplyId())).append("'>")
                    .append("<input type='number' name='addQuantity' min='1' value='").append(suggestedAdd)
                    .append("' style='height:30px;width:110px;padding:0 8px;border:1px solid var(--border-strong);border-radius:6px;'>")
                    .append("<button type='submit' class='btn btn-sm btn-secondary'>").append(t(lang, "Replenish ", "মজুদ যোগ করুন "))
                    .append(escapeHtml(item.getSupplyId())).append("</button></form></div>");
            }

            body.append("<div style='display:flex;justify-content:flex-end;gap:8px;padding-top:12px;border-top:1px solid var(--border);'>")
                .append("<button type='button' class='btn btn-primary' data-modal-open='confirmDistributionModal'>")
                .append(t(lang, "Process Next Request", "পরবর্তী অনুরোধ প্রক্রিয়া করুন")).append("</button></div>");

            // Confirmation Modal Dialog
            body.append("<div class='modal-backdrop' id='confirmDistributionModal' role='dialog' aria-modal='true' aria-labelledby='confDistTitle'>")
                .append("<div class='modal-card modal-sm'><div class='modal-header'><h3 id='confDistTitle'>")
                .append(t(lang, "Confirm Distribution Dispatch", "বিতরণ নিশ্চিতকরণ"))
                .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
                .append("<div class='modal-body'>")
                .append("<p class='panel-subtitle' style='margin:0 0 14px;'>")
                .append(t(lang, "Verify distribution point and confirm execution for ", "বিতরণ কেন্দ্র যাচাই করে নিশ্চিত করুন: "))
                .append("<strong class='mono'>").append(escapeHtml(nextReq.getRequestId())).append("</strong> (")
                .append(escapeHtml(area.getAreaName())).append(").</p>")
                .append("<form method='POST' action='/actions/process-next'>")
                .append("<input type='hidden' name='lang' value='").append(lang).append("'>")
                .append("<input type='hidden' name='expectedRequestId' value='").append(escapeHtml(nextReq.getRequestId())).append("'>")
                .append("<div class='form-grid'>")
                .append("<div class='form-group full-span'><label>").append(t(lang, "Distribution Point *", "বিতরণ কেন্দ্র *"))
                .append("</label><input type='text' name='distributionPoint' required value='").append(escapeHtml(area.getUpazila()))
                .append(" Relief Center (").append(escapeHtml(area.getCoordinationCommitteeCode())).append(")'></div>")
                .append("<div class='form-group full-span'><label style='display:flex;align-items:center;gap:8px;cursor:pointer;'>")
                .append("<input type='checkbox' name='confirmDistribution' value='yes' required style='width:auto;height:auto;'> ")
                .append(t(lang, "I confirm the requested quantity and destination details.", "আমি অনুরোধকৃত পরিমাণ ও গন্তব্য তথ্য যাচাই করেছি।"))
                .append("</label></div></div>")
                .append("<div class='form-actions'>")
                .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
                .append("<button type='submit' class='btn btn-primary'>").append(t(lang, "Confirm & Complete Distribution", "নিশ্চিত করুন ও বিতরণ সম্পন্ন করুন")).append("</button>")
                .append("</div></form></div></div></div>");
        }
        body.append("</div></section>");

        // Completed History Snapshot (also accessible at dedicated /history)
        body.append(renderHistoryPanel(lang, records, sortOrder, "", "/distributions"));

        return wrapLayout(lang, "/distributions", t(lang, "Distribution Management", "বিতরণ ব্যবস্থাপনা"),
                t(lang, "Distribution Management", "বিতরণ ব্যবস্থাপনা"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 7. DISTRIBUTION HISTORY (/history)
    // =========================================================================
    public String renderHistoryPage(String lang, String status, String flashMsg, String sortOrder, String searchQuery) {
        DistributionRecord[] records = service.getDistributionHistoryRecords(sortOrder);
        String q = searchQuery == null ? "" : searchQuery.trim().toLowerCase();
        DistributionRecord[] filtered;
        if (q.isEmpty()) {
            filtered = records;
        } else {
            int count = 0;
            for (int i = 0; i < records.length; i++) {
                if (matchesHistoryFilter(records[i], q)) count++;
            }
            filtered = new DistributionRecord[count];
            int idx = 0;
            for (int i = 0; i < records.length; i++) {
                if (matchesHistoryFilter(records[i], q)) filtered[idx++] = records[i];
            }
        }

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Distribution History", "বিতরণের ইতিহাস")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Completed relief records stored in the Singly Linked List and sortable via Java Merge Sort.",
                    "সিঙ্গলি লিংকড লিস্টে সংরক্ষিত সম্পন্ন বিতরণ রেকর্ড এবং জাভা মার্জ সর্ট।")).append("</p>")
            .append("</div><div class='page-actions'>")
            .append("<span class='badge badge-success tabular'>").append(records.length).append(" ")
            .append(t(lang, "completed distributions", "টি সম্পন্ন বিতরণ")).append("</span>")
            .append("</div></div>");

        body.append(renderHistoryPanel(lang, filtered, sortOrder, searchQuery, "/history"));

        return wrapLayout(lang, "/history", t(lang, "Distribution History", "বিতরণের ইতিহাস"),
                t(lang, "Distribution History", "বিতরণের ইতিহাস"), status, flashMsg, body.toString());
    }

    private String renderHistoryPanel(String lang, DistributionRecord[] records, String sortOrder, String searchQuery, String baseRoute) {
        StringBuilder sb = new StringBuilder();
        sb.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'>")
          .append("<h2 class='panel-title'>").append(t(lang, "Completed Distribution History (Singly Linked List)", "সম্পন্ন বিতরণের ইতিহাস (সিঙ্গলি লিংকড লিস্ট)")).append("</h2>")
          .append("<span class='panel-subtitle'>").append(t(lang, "Sort controls execute recursive Java MergeSort on population", "জনসংখ্যা সর্ট জাভা মার্জ সর্ট দ্বারা পরিচালিত")).append("</span>")
          .append("</div><div class='filter-pills'>")
          .append("<a class='pill-tab ").append("chronological".equalsIgnoreCase(sortOrder) ? "active" : "").append("' href='").append(baseRoute).append("?sort=chronological'>")
          .append(t(lang, "Chronological", "সময়ের ক্রম")).append("</a>")
          .append("<a class='pill-tab ").append("asc".equalsIgnoreCase(sortOrder) ? "active" : "").append("' href='").append(baseRoute).append("?sort=asc'>")
          .append(t(lang, "Population: Ascending", "জনসংখ্যা: কম-বেশি")).append(" &uarr;</a>")
          .append("<a class='pill-tab ").append("desc".equalsIgnoreCase(sortOrder) ? "active" : "").append("' href='").append(baseRoute).append("?sort=desc'>")
          .append(t(lang, "Population: Descending", "জনসংখ্যা: বেশি-কম")).append(" &darr;</a>")
          .append("</div></div>");

        if ("/history".equals(baseRoute)) {
            sb.append("<div class='toolbar'><form method='GET' action='/history' style='display:flex;gap:8px;margin:0;width:100%;justify-content:flex-end;'>")
              .append("<input type='hidden' name='sort' value='").append(escapeHtml(sortOrder)).append("'>")
              .append("<input class='inline-filter-input' type='text' name='q' value='").append(escapeHtml(searchQuery))
              .append("' placeholder='").append(t(lang, "Filter history by area, supply, ID...", "এলাকা, সামগ্রী বা আইডি খুঁজুন...")).append("'>")
              .append("<button type='submit' class='btn btn-sm btn-secondary'>").append(t(lang, "Filter", "ফিল্টার")).append("</button>");
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                sb.append("<a class='btn btn-sm btn-tertiary' href='/history?sort=").append(escapeHtml(sortOrder)).append("'>").append(t(lang, "Reset", "মুছুন")).append("</a>");
            }
            sb.append("</form></div>");
        }

        sb.append("<div class='panel-body flush'>");
        if (records.length == 0) {
            sb.append(emptyState(lang, t(lang, "No completed distributions recorded yet.", "এখনও কোনো সম্পন্ন বিতরণ নেই।"), "", ""));
        } else {
            sb.append("<div class='table-wrap'><table><thead><tr><th>Dist ID</th><th>")
              .append(t(lang, "Area", "এলাকা")).append("</th><th>")
              .append(t(lang, "Location", "অবস্থান")).append("</th><th>")
              .append(t(lang, "Disaster", "দুর্যোগ")).append("</th><th>")
              .append(t(lang, "Supply & Qty", "সামগ্রী ও পরিমাণ")).append("</th><th class='num-right'>")
              .append(t(lang, "Population", "জনসংখ্যা")).append("</th><th>")
              .append(t(lang, "Urgency", "জরুরি মাত্রা")).append("</th><th>")
              .append(t(lang, "Date & Time", "তারিখ ও সময়")).append("</th></tr></thead><tbody>");
            for (int i = 0; i < records.length; i++) {
                DistributionRecord d = records[i];
                sb.append("<tr>")
                  .append("<td><span class='mono cell-primary'>").append(escapeHtml(d.getDistributionId())).append("</span><div class='cell-secondary mono'>")
                  .append(escapeHtml(d.getRequestId())).append("</div></td>")
                  .append("<td><div class='cell-primary'>").append(escapeHtml(d.getAreaName())).append("</div><div class='cell-secondary mono'>")
                  .append(escapeHtml(d.getAreaId())).append("</div></td>")
                  .append("<td><div class='cell-primary'>").append(escapeHtml(d.getUpazila())).append(", ").append(escapeHtml(d.getDistrict())).append("</div><div class='cell-secondary'>")
                  .append(escapeHtml(d.getDivision())).append("</div></td>")
                  .append("<td>").append(escapeHtml(d.getDisasterType())).append("</td>")
                  .append("<td><div class='cell-primary'>").append(escapeHtml(d.getSupplyName())).append("</div><div class='cell-secondary tabular'>")
                  .append(fmtNum(d.getDistributedQuantity())).append(" ").append(escapeHtml(d.getUnit() != null ? d.getUnit() : "")).append("</div></td>")
                  .append("<td class='num-right mono cell-primary'>").append(fmtNum(d.getAffectedPopulation())).append("</td>")
                  .append("<td>").append(urgencyBadge(lang, d.getUrgencyLevel())).append("</td>")
                  .append("<td><div class='mono cell-secondary'>").append(escapeHtml(d.getDistributionTimestamp())).append("</div><div class='cell-secondary'>")
                  .append(escapeHtml(d.getDistributionPoint())).append("</div></td>")
                  .append("</tr>");
            }
            sb.append("</tbody></table></div>");
        }
        sb.append("</div></section>");
        return sb.toString();
    }

    // =========================================================================
    // 8. SEARCH & TRACKING (/search)
    // =========================================================================
    public String renderSearchPage(String lang, String status, String flashMsg, String query, String mode) {
        String activeMode = (mode == null || mode.isEmpty()) ? "ALL" : mode;
        LinearSearch.SearchResult result = service.search(query, activeMode);

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Search & Tracking", "অনুসন্ধান ও ট্র্যাকিং")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Sequential O(n) Linear Search across pending requests in the Max-Heap and completed records in the Linked List.",
                    "ম্যাক্স-হিপ এবং লিংকড লিস্ট উভয় ক্ষেত্রে O(n) লিনিয়ার সার্চ।")).append("</p>")
            .append("</div></div>");

        body.append("<section class='panel' style='margin-bottom:24px;'><div class='panel-body'>")
            .append("<form method='GET' action='/search' class='form-grid cols-3' style='align-items:end;'>")
            .append("<div class='form-group'><label>").append(t(lang, "Search Query", "অনুসন্ধান শব্দ")).append("</label>")
            .append("<input type='text' name='q' value='").append(escapeHtml(query)).append("' placeholder='AREA-001, Shyamnagar, REQ-0004' required></div>")
            .append("<div class='form-group'><label>").append(t(lang, "Search Field", "অনুসন্ধান ক্ষেত্র")).append("</label>")
            .append("<select name='by'>")
            .append("<option value='ALL'").append("ALL".equalsIgnoreCase(activeMode) ? " selected" : "").append(">").append(t(lang, "All Fields", "সব ক্ষেত্র")).append("</option>")
            .append("<option value='AREA_ID'").append("AREA_ID".equalsIgnoreCase(activeMode) ? " selected" : "").append(">Area ID</option>")
            .append("<option value='AREA_NAME'").append("AREA_NAME".equalsIgnoreCase(activeMode) ? " selected" : "").append(">").append(t(lang, "Area Name (Case-Insensitive)", "এলাকার নাম")).append("</option>")
            .append("<option value='REQUEST_ID'").append("REQUEST_ID".equalsIgnoreCase(activeMode) ? " selected" : "").append(">Request ID</option>")
            .append("</select></div>")
            .append("<div class='form-group'><button type='submit' class='btn btn-primary'>")
            .append(t(lang, "Run Linear Search O(n)", "লিনিয়ার সার্চ চালান")).append("</button></div>")
            .append("</form></div></section>");

        if (query != null && !query.trim().isEmpty()) {
            if (result.getTotalMatches() == 0) {
                body.append("<section class='panel'><div class='panel-body'>")
                    .append(emptyState(lang, t(lang, "No pending or completed records matched: ", "কোনো মিল পাওয়া যায়নি: ") + escapeHtml(query), "", ""))
                    .append("</div></section>");
            } else {
                AffectedArea area = result.getMatchedArea();
                if (area != null) {
                    body.append("<section class='panel' style='margin-bottom:24px;'><div class='panel-header'><div class='panel-title-group'>")
                        .append("<h2 class='panel-title'>").append(t(lang, "Matched Area Profile", "সংযুক্ত এলাকার বিবরণ")).append("</h2>")
                        .append("</div><span class='badge badge-accent mono'>").append(escapeHtml(area.getAreaId())).append("</span></div><div class='panel-body'><div class='kv-list'>")
                        .append(kvItem(t(lang, "Area Name", "এলাকা"), escapeHtml(area.getAreaName())))
                        .append(kvItem(t(lang, "Locality", "স্থানীয় এলাকা"), escapeHtml(area.getLocalityName() + " (" + area.getLocalityType() + ")")))
                        .append(kvItem(t(lang, "Administrative Hierarchy", "প্রশাসনিক স্তর"), escapeHtml(area.getDivision() + " -> " + area.getDistrict() + " -> " + area.getUpazila() + " · " + area.getUnionOrWardDisplay())))
                        .append(kvItem(t(lang, "Disaster & Population", "দুর্যোগ ও জনসংখ্যা"), escapeHtml(area.getDisasterType()) + " · " + fmtNum(area.getAffectedPopulation()) + " (" + escapeHtml(area.getCoordinationCommitteeCode()) + ")"))
                        .append("</div></div></section>");
                }

                body.append("<div class='grid-2'>");
                body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
                    .append(t(lang, "Pending Requests (Heap)", "অপেক্ষমান অনুরোধ (হিপ)")).append("</h2><span class='badge badge-high tabular'>")
                    .append(result.getPendingMatches().length).append("</span></div><div class='panel-body flush'>");
                if (result.getPendingMatches().length == 0) {
                    body.append(emptyState(lang, t(lang, "None in pending queue.", "অপেক্ষমান সারিতে নেই।"), "", ""));
                } else {
                    body.append("<div class='table-wrap'><table><thead><tr><th>Request ID</th><th>").append(t(lang, "Area", "এলাকা")).append("</th><th>")
                        .append(t(lang, "Supply", "সামগ্রী")).append("</th><th class='num-right'>").append(t(lang, "Qty", "পরিমাণ")).append("</th><th>")
                        .append(t(lang, "Urgency", "জরুরি")).append("</th></tr></thead><tbody>");
                    ReliefRequest[] p = result.getPendingMatches();
                    for (int i = 0; i < p.length; i++) {
                        SupplyItem sup = service.findSupply(p[i].getSupplyId());
                        body.append("<tr><td class='mono cell-primary'>").append(escapeHtml(p[i].getRequestId())).append("</td>")
                            .append("<td>").append(escapeHtml(p[i].getAffectedArea().getAreaName())).append("</td>")
                            .append("<td>").append(escapeHtml(sup != null ? sup.getSupplyName() : p[i].getSupplyId())).append("</td>")
                            .append("<td class='num-right mono'>").append(fmtNum(p[i].getRequestedQuantity())).append("</td>")
                            .append("<td>").append(urgencyBadge(lang, p[i].getUrgencyLevel())).append("</td></tr>");
                    }
                    body.append("</tbody></table></div>");
                }
                body.append("</div></section>");

                body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
                    .append(t(lang, "Completed Distributions (Linked List)", "সম্পন্ন বিতরণ (লিংকড লিস্ট)")).append("</h2><span class='badge badge-success tabular'>")
                    .append(result.getCompletedMatches().length).append("</span></div><div class='panel-body flush'>");
                if (result.getCompletedMatches().length == 0) {
                    body.append(emptyState(lang, t(lang, "None in completed history.", "সম্পন্ন ইতিহাসে নেই।"), "", ""));
                } else {
                    body.append("<div class='table-wrap'><table><thead><tr><th>Dist ID</th><th>Request ID</th><th>")
                        .append(t(lang, "Area", "এলাকা")).append("</th><th>").append(t(lang, "Supply", "সামগ্রী")).append("</th><th class='num-right'>")
                        .append(t(lang, "Qty", "পরিমাণ")).append("</th></tr></thead><tbody>");
                    DistributionRecord[] c = result.getCompletedMatches();
                    for (int i = 0; i < c.length; i++) {
                        body.append("<tr><td class='mono cell-primary'>").append(escapeHtml(c[i].getDistributionId())).append("</td>")
                            .append("<td class='mono'>").append(escapeHtml(c[i].getRequestId())).append("</td>")
                            .append("<td>").append(escapeHtml(c[i].getAreaName())).append("</td>")
                            .append("<td>").append(escapeHtml(c[i].getSupplyName())).append("</td>")
                            .append("<td class='num-right mono'>").append(fmtNum(c[i].getDistributedQuantity())).append("</td></tr>");
                    }
                    body.append("</tbody></table></div>");
                }
                body.append("</div></section></div>");
            }
        }

        return wrapLayout(lang, "/search", t(lang, "Search & Tracking", "অনুসন্ধান ও ট্র্যাকিং"),
                t(lang, "Search & Tracking", "অনুসন্ধান ও ট্র্যাকিং"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 9. REPORTS & ANALYTICS (/reports)
    // =========================================================================
    public String renderReportsPage(String lang, String status, String flashMsg, String sortOrder) {
        ReliefManagementService.DashboardStats stats = service.computeDashboardStats();
        ReliefManagementService.GroupCount[] byUrgency = service.getRequestsByUrgency();
        ReliefManagementService.GroupCount[] byCategory = service.getRequestsByDisasterCategory();
        ReliefManagementService.GroupCount[] byDivision = service.getDistributionsByDivision();
        SupplyItem[] allSupplies = service.getAllInventoryItems();
        String activeSort = "asc".equalsIgnoreCase(sortOrder) ? "asc" : "desc";
        DistributionRecord[] sortedHistory = service.getDistributionHistoryRecords(activeSort);

        long pendingAffectedPop = 0;
        ReliefRequest[] pending = service.getPendingHeap().toArray();
        for (int i = 0; i < pending.length; i++) {
            pendingAffectedPop += pending[i].getAffectedArea().getAffectedPopulation();
        }

        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "Reports & Analytics", "প্রতিবেদন ও বিশ্লেষণ")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Operational analytics computed live from Java structures and sorted via Merge Sort.",
                    "জাভা ডেটা স্ট্রাকচার এবং মার্জ সর্ট থেকে সরাসরি প্রস্তুত প্রতিবেদন।")).append("</p>")
            .append("</div></div>");

        body.append("<div class='metric-grid'>")
            .append(metricCell(t(lang, "Pending Requests", "অপেক্ষমান অনুরোধ"), fmtNum(stats.totalPendingRequests), "Binary Max-Heap", iconInbox(), "is-accent"))
            .append(metricCell(t(lang, "Pop. in Pending Requests", "অনুরোধে জনসংখ্যা"), fmtNum(pendingAffectedPop), t(lang, "Cumulative across heap", "হিপ জুড়ে মোট"), iconMapPin(), ""))
            .append(metricCell(t(lang, "Completed Distributions", "সম্পন্ন বিতরণ"), fmtNum(stats.completedDistributions), "Singly Linked List", iconCheck(), "is-accent"))
            .append(metricCell(t(lang, "Units Distributed", "মোট বিতরণ"), fmtNum(stats.totalQuantityDistributed), t(lang, "Verified deliveries", "সম্পন্ন সরবরাহ"), iconLayers(), ""))
            .append("</div>");

        body.append("<div class='grid-2'>");
        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Disaster Category Distribution", "দুর্যোগের ধরন অনুযায়ী বণ্টন")).append("</h2></div><div class='panel-body'>")
            .append(renderVerticalChart(byCategory, t(lang, "No pending requests.", "কোনো অপেক্ষমান অনুরোধ নেই।")))
            .append("</div></section>");

        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Requests by Urgency", "জরুরি মাত্রা অনুযায়ী অনুরোধ")).append("</h2></div><div class='panel-body'>")
            .append(renderHorizontalBars(byUrgency, Math.max(1, stats.totalPendingRequests), "fill-high", t(lang, "No data", "কোনো তথ্য নেই")))
            .append("</div></section>");
        body.append("</div>");

        body.append("<div class='grid-2'>");
        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Completed Distributions by Division", "বিভাগ অনুযায়ী সম্পন্ন বিতরণ")).append("</h2></div><div class='panel-body'>")
            .append(renderVerticalChart(byDivision, t(lang, "No completed distributions yet.", "এখনও কোনো সম্পন্ন বিতরণ নেই।")))
            .append("</div></section>");

        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Inventory Stock Overview", "ইনভেন্টরি মজুদ সারসংক্ষেপ")).append("</h2><span class='badge ")
            .append(stats.lowStockItems > 0 ? "badge-critical" : "badge-success").append("'>")
            .append(stats.lowStockItems).append(" ").append(t(lang, "Low Stock", "স্বল্প মজুদ")).append("</span></div><div class='panel-body flush'>");
        if (allSupplies.length == 0) {
            body.append(emptyState(lang, t(lang, "No supply items in inventory.", "ইনভেন্টরিতে কোনো সামগ্রী নেই।"), "", ""));
        } else {
            body.append("<div class='table-wrap'><table><thead><tr><th>").append(t(lang, "Supply", "সামগ্রী"))
                .append("</th><th class='num-right'>").append(t(lang, "Available", "উপলব্ধ"))
                .append("</th><th class='num-right'>").append(t(lang, "Min", "ন্যূনতম"))
                .append("</th><th>").append(t(lang, "Status", "অবস্থা")).append("</th></tr></thead><tbody>");
            for (int i = 0; i < allSupplies.length; i++) {
                SupplyItem s = allSupplies[i];
                body.append("<tr><td class='cell-primary'>").append(escapeHtml(s.getSupplyName())).append("</td>")
                    .append("<td class='num-right mono'>").append(fmtNum(s.getAvailableQuantity())).append(" ").append(escapeHtml(s.getUnit())).append("</td>")
                    .append("<td class='num-right mono cell-secondary'>").append(fmtNum(s.getMinimumStockLevel())).append("</td>")
                    .append("<td>").append(s.isLowStock()
                            ? "<span class='badge badge-critical'>" + t(lang, "Low", "স্বল্প") + "</span>"
                            : "<span class='badge badge-success'>" + t(lang, "OK", "পর্যাপ্ত") + "</span>").append("</td></tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section></div>");

        // Affected Population Distribution via Java Merge Sort
        body.append("<section class='panel'><div class='panel-header'><div class='panel-title-group'><h2 class='panel-title'>")
            .append(t(lang, "Affected Population Distribution (Java Merge Sort O(n log n))", "ক্ষতিগ্রস্ত জনসংখ্যা অনুযায়ী বিতরণ (জাভা মার্জ সর্ট)"))
            .append("</h2></div><div class='filter-pills'>")
            .append("<a class='pill-tab ").append("asc".equals(activeSort) ? "active" : "").append("' href='/reports?sort=asc'>")
            .append(t(lang, "Population: Ascending", "কম থেকে বেশি")).append(" &uarr;</a>")
            .append("<a class='pill-tab ").append("desc".equals(activeSort) ? "active" : "").append("' href='/reports?sort=desc'>")
            .append(t(lang, "Population: Descending", "বেশি থেকে কম")).append(" &darr;</a>")
            .append("</div></div><div class='panel-body flush'>");
        if (sortedHistory.length == 0) {
            body.append(emptyState(lang, t(lang, "No distribution history available to sort.", "সাজানোর জন্য কোনো বিতরণ ইতিহাস নেই।"), "", ""));
        } else {
            body.append("<div class='table-wrap'><table><thead><tr><th>Dist ID</th><th>").append(t(lang, "Area", "এলাকা"))
                .append("</th><th>").append(t(lang, "Division / District", "বিভাগ / জেলা"))
                .append("</th><th>").append(t(lang, "Disaster", "দুর্যোগ"))
                .append("</th><th class='num-right'>").append(t(lang, "Population", "জনসংখ্যা"))
                .append("</th><th>").append(t(lang, "Supply", "সামগ্রী"))
                .append("</th><th class='num-right'>").append(t(lang, "Qty", "পরিমাণ")).append("</th></tr></thead><tbody>");
            for (int i = 0; i < sortedHistory.length; i++) {
                DistributionRecord d = sortedHistory[i];
                body.append("<tr><td class='mono cell-primary'>").append(escapeHtml(d.getDistributionId())).append("</td>")
                    .append("<td class='cell-primary'>").append(escapeHtml(d.getAreaName())).append("</td>")
                    .append("<td>").append(escapeHtml(d.getDivision())).append(" / ").append(escapeHtml(d.getDistrict())).append("</td>")
                    .append("<td>").append(escapeHtml(d.getDisasterType())).append("</td>")
                    .append("<td class='num-right mono cell-primary'>").append(fmtNum(d.getAffectedPopulation())).append("</td>")
                    .append("<td>").append(escapeHtml(d.getSupplyName())).append("</td>")
                    .append("<td class='num-right mono'>").append(fmtNum(d.getDistributedQuantity())).append("</td></tr>");
            }
            body.append("</tbody></table></div>");
        }
        body.append("</div></section>");

        return wrapLayout(lang, "/reports", t(lang, "Reports & Analytics", "প্রতিবেদন ও বিশ্লেষণ"),
                t(lang, "Reports & Analytics", "প্রতিবেদন ও বিশ্লেষণ"), status, flashMsg, body.toString());
    }

    // =========================================================================
    // 10. SETTINGS & SYSTEM INFORMATION (/settings)
    // =========================================================================
    public String renderSettingsPage(String lang, String status, String flashMsg) {
        StringBuilder body = new StringBuilder();
        body.append("<div class='page-header'><div class='page-title-wrap'>")
            .append("<h1>").append(t(lang, "System Settings & Information", "সিস্টেম সেটিংস ও তথ্য")).append("</h1>")
            .append("<p class='page-subtitle'>").append(t(lang,
                    "Academic project metadata, bilingual configuration, demo data management, and official references.",
                    "একাডেমিক প্রকল্পের তথ্য, ভাষা সেটিংস, ডেমো ডেটা নিয়ন্ত্রণ এবং সরকারি তথ্যসূত্র।")).append("</p>")
            .append("</div></div>");

        body.append("<div class='grid-2'>");
        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Academic Simulation Profile", "একাডেমিক সিমুলেশন পরিচিতি")).append("</h2></div><div class='panel-body'>")
            .append("<div class='kv-list' style='margin-bottom:16px;'>")
            .append(kvItemFull(t(lang, "Application", "অ্যাপ্লিকেশন"), "RELIEFLINK BANGLADESH — Disaster Relief Request &amp; Distribution Management System"))
            .append(kvItem(t(lang, "Course", "কোর্স"), "BIC2214 – Data Structures &amp; Algorithms"))
            .append(kvItem(t(lang, "Runtime", "রানটাইম"), "Java 21+ HttpServer · 127.0.0.1:8080"))
            .append("</div>")
            .append("<div class='notice-banner notice-warning' style='margin-bottom:0;'><div><strong>")
            .append(t(lang, "Non-Official Simulation Disclaimer:", "অ-সরকারি সিমুলেশন ঘোষণা:"))
            .append("</strong> ").append(t(lang,
                    "This is a local educational project. It is NOT affiliated with the Government of Bangladesh, DDM, BMD, BWDB, or BDRCS, does not receive live alerts, and does not contact emergency services.",
                    "এটি একটি শিক্ষামূলক প্রকল্প। এটি বাংলাদেশ সরকার, ডিডিএম, বিএমডি, পাউবো বা বিডিআরসিএস-এর সরকারি সিস্টেম নয়।"))
            .append("</div></div></div></section>");

        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Language & Data Operations", "ভাষা ও ডেটা নিয়ন্ত্রণ")).append("</h2></div><div class='panel-body'>")
            .append("<div style='display:flex;justify-content:space-between;align-items:center;padding-bottom:14px;margin-bottom:14px;border-bottom:1px solid var(--border);'>")
            .append("<div><div class='cell-primary'>").append(t(lang, "Interface Language", "ইন্টারফেস ভাষা")).append("</div>")
            .append("<div class='cell-secondary'>").append(t(lang, "Switch between English and বাংলা", "ইংরেজি ও বাংলা ভাষা পরিবর্তন করুন")).append("</div></div>")
            .append("<form method='POST' action='/actions/set-language' class='lang-toggle' style='margin:0;'>")
            .append("<input type='hidden' name='redirect' value='/settings'>")
            .append("<button type='submit' name='lang' value='en' class='lang-btn ").append("en".equals(lang) ? "active" : "").append("'>English</button>")
            .append("<button type='submit' name='lang' value='bn' class='lang-btn ").append("bn".equals(lang) ? "active" : "").append("'>বাংলা</button>")
            .append("</form></div>")
            .append("<div style='display:flex;justify-content:space-between;align-items:center;gap:12px;padding-bottom:14px;margin-bottom:14px;border-bottom:1px solid var(--border);'>")
            .append("<div><div class='cell-primary'>").append(t(lang, "Bangladesh Demo Dataset", "বাংলাদেশ ডেমো ডেটা")).append("</div>")
            .append("<div class='cell-secondary'>").append(t(lang, "Loads 4 fictional scenarios idempotently", "৪টি কাল্পনিক দৃশ্যপট লোড করে")).append("</div></div>")
            .append("<form method='POST' action='/actions/load-demo-data' style='margin:0;'><input type='hidden' name='lang' value='").append(lang)
            .append("'><button type='submit' class='btn btn-secondary'>").append(t(lang, "Load Demo Data", "ডেমো লোড")).append("</button></form></div>")
            .append("<div style='display:flex;justify-content:space-between;align-items:center;gap:12px;'>")
            .append("<div><div class='cell-primary'>").append(t(lang, "Reset Persistent Files", "সকল ডেটা রিসেট করুন")).append("</div>")
            .append("<div class='cell-secondary'>").append(t(lang, "Clears heap, inventory, and history .dat files", "হিপ, ইনভেন্টরি ও ইতিহাসের ফাইল মুছে ফেলে")).append("</div></div>")
            .append("<button type='button' class='btn btn-danger' data-modal-open='resetDataModal'>").append(t(lang, "Reset Data", "রিসেট করুন")).append("</button>")
            .append("</div></div></section>");
        body.append("</div>");

        body.append("<div class='grid-2'>");
        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Bangladesh Emergency Reference Numbers", "বাংলাদেশ জরুরি হেল্পলাইন নম্বর")).append("</h2><span class='badge badge-low'>")
            .append(t(lang, "Informational Only", "তথ্যমূলক")).append("</span></div><div class='panel-body'><div class='emergency-list'>")
            .append(emergencyMini("999", t(lang, "National Emergency Service", "জাতীয় জরুরি সেবা")))
            .append(emergencyMini("1090", t(lang, "Disaster Early Warning Helpline", "দুর্যোগের আগাম বার্তা হেল্পলাইন")))
            .append(emergencyMini("16163", t(lang, "Fire Service & Civil Defence", "ফায়ার সার্ভিস ও সিভিল ডিফেন্স")))
            .append(emergencyMini("16263", t(lang, "Health & Medical Emergency", "স্বাস্থ্য ও চিকিৎসা জরুরি সেবা")))
            .append("</div></div></section>");

        body.append("<section class='panel'><div class='panel-header'><h2 class='panel-title'>")
            .append(t(lang, "Official Disaster Information Links", "সরকারি দুর্যোগ তথ্যসূত্র")).append("</h2></div><div class='panel-body'><div class='hbar-list'>")
            .append(officialLinkRow("Department of Disaster Management (DDM)", "https://ddm.gov.bd/"))
            .append(officialLinkRow("DDM AWARE Platform", "https://aware.ddm.gov.bd/"))
            .append(officialLinkRow("Flood Forecasting & Warning Centre (FFWC, BWDB)", "https://ffwc.gov.bd/"))
            .append(officialLinkRow("BDRCS Cyclone Preparedness Programme (CPP)", "https://bdrcs.org/cyclone-preparedness-programm-cpp/"))
            .append("</div></div></section>");
        body.append("</div>");

        // Reset Confirmation Modal
        body.append("<div class='modal-backdrop' id='resetDataModal' role='dialog' aria-modal='true' aria-labelledby='rstTitle'>")
            .append("<div class='modal-card modal-sm'><div class='modal-header'><h3 id='rstTitle'>")
            .append(t(lang, "Confirm System Data Reset", "সিস্টেম ডেটা রিসেট নিশ্চিতকরণ"))
            .append("</h3><button type='button' class='toast-close' data-modal-close aria-label='Close'>&times;</button></div>")
            .append("<div class='modal-body'><p class='panel-subtitle' style='margin:0 0 14px;'>")
            .append(t(lang, "This clears all pending requests, inventory items, and distribution records. Type RESET to confirm.",
                    "এটি সমস্ত অনুরোধ, ইনভেন্টরি এবং ইতিহাস মুছে ফেলবে। নিশ্চিত করতে RESET লিখুন।"))
            .append("</p><form method='POST' action='/actions/reset'><input type='hidden' name='lang' value='").append(lang).append("'>")
            .append("<div class='form-grid'><div class='form-group full-span'><label>").append(t(lang, "Confirmation Text *", "নিশ্চিতকরণ লেখা *"))
            .append("</label><input type='text' name='confirmReset' placeholder='RESET' required></div></div>")
            .append("<div class='form-actions'>")
            .append("<button type='button' class='btn btn-secondary' data-modal-close>").append(t(lang, "Cancel", "বাতিল")).append("</button>")
            .append("<button type='submit' class='btn btn-danger'>").append(t(lang, "Reset All Data", "সব ডেটা মুছুন")).append("</button>")
            .append("</div></form></div></div></div>");

        return wrapLayout(lang, "/settings", t(lang, "Settings", "সেটিংস"),
                t(lang, "System Settings", "সিস্টেম সেটিংস"), status, flashMsg, body.toString());
    }

    public String renderNotFoundPage(String lang, String path) {
        String body = "<section class='panel'><div class='panel-body'>"
                + emptyState(lang, t(lang, "Page not found: ", "পৃষ্ঠাটি পাওয়া যায়নি: ") + escapeHtml(path),
                        "/", t(lang, "Return to Overview", "সারসংক্ষেপে ফিরে যান"))
                + "</div></section>";
        return wrapLayout(lang, "", t(lang, "Not Found", "পাওয়া যায়নি"),
                t(lang, "Page Not Found", "পৃষ্ঠা পাওয়া যায়নি"), "", "", body);
    }

    // =========================================================================
    // SHARED ENTERPRISE SHELL & COMPONENTS
    // =========================================================================
    private String wrapLayout(
            String lang, String activePath, String breadcrumbLabel, String docTitle,
            String status, String flashMsg, String innerHtml) {
        ReliefManagementService.DashboardStats quick = service.computeDashboardStats();
        int alertCount = quick.lowStockItems + quick.criticalRequests;

        StringBuilder sb = new StringBuilder(12000);
        sb.append("<!DOCTYPE html><html lang='").append("bn".equals(lang) ? "bn" : "en").append("'><head>")
          .append("<meta charset='UTF-8'>")
          .append("<meta name='viewport' content='width=device-width, initial-scale=1.0'>")
          .append("<title>").append(escapeHtml(docTitle)).append(" — ReliefLink Bangladesh</title>")
          .append("<link rel='stylesheet' href='/public/styles.css'>")
          .append("</head><body>");

        sb.append("<div class='sidebar-backdrop' id='sidebarBackdrop'></div>");
        sb.append("<div class='app-shell'>");

        // Minimalist White Sidebar
        sb.append("<aside class='sidebar' id='appSidebar' aria-label='Main Navigation'>")
          .append("<div class='sidebar-brand'>")
          .append("<div class='brand-lockup'>")
          .append("<span class='brand-mark' aria-hidden='true'>")
          .append("<svg width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2.2' stroke-linecap='round' stroke-linejoin='round'><path d='M12 2L3 7v6c0 5.25 3.83 10.15 9 11 5.17-.85 9-5.75 9-11V7l-9-5z'/><path d='M9 12h6'/><path d='M12 9v6'/></svg>")
          .append("</span>")
          .append("<div class='brand-text'><div class='brand-title-row'><span class='brand-name'>ReliefLink</span><span class='bd-tag'>BD</span></div>")
          .append("<span class='brand-sub'>").append(t(lang, "Disaster Relief Management", "দুর্যোগ ত্রাণ ব্যবস্থাপনা")).append("</span></div>")
          .append("</div></div>");

        sb.append("<nav class='sidebar-nav'>")
          .append("<div class='sidebar-section-label'>").append(t(lang, "Operations", "অপারেশনস")).append("</div>")
          .append(navLink("/", activePath, t(lang, "Dashboard", "ড্যাশবোর্ড"), "", iconHome()))
          .append(navLink("/areas", activePath, t(lang, "Affected Areas", "ক্ষতিগ্রস্ত এলাকা"), String.valueOf(quick.totalUniqueAreas), iconMapPin()))
          .append(navLink("/events", activePath, t(lang, "Disaster Events", "দুর্যোগ ঘটনাবলী"), "", iconFlag()))
          .append(navLink("/requests", activePath, t(lang, "Relief Requests", "ত্রাণ অনুরোধ"), String.valueOf(quick.totalPendingRequests), iconInbox()))
          .append(navLink("/inventory", activePath, t(lang, "Inventory", "ইনভেন্টরি"), String.valueOf(quick.totalInventoryItems), iconBox()))
          .append(navLink("/distributions", activePath, t(lang, "Distribution Mgmt", "বিতরণ ব্যবস্থাপনা"), "", iconSend()))
          .append(navLink("/history", activePath, t(lang, "Distribution History", "বিতরণ ইতিহাস"), String.valueOf(quick.completedDistributions), iconClock()))
          .append("<div class='sidebar-section-label'>").append(t(lang, "Intelligence", "বিশ্লেষণ")).append("</div>")
          .append(navLink("/search", activePath, t(lang, "Search & Tracking", "অনুসন্ধান ও ট্র্যাকিং"), "", iconSearch()))
          .append(navLink("/reports", activePath, t(lang, "Reports & Analytics", "প্রতিবেদন ও বিশ্লেষণ"), "", iconChart()))
          .append(navLink("/settings", activePath, t(lang, "Settings", "সেটিংস"), "", iconSettings()))
          .append("</nav>");

        sb.append("<div class='sidebar-footer'>")
          .append("<div class='sidebar-footer-text'><strong>ReliefLink Bangladesh</strong><br>BIC2214 · Academic Sim</div>")
          .append("<button type='button' class='sidebar-collapse-btn' id='sidebarCollapseBtn' aria-label='Collapse sidebar' aria-expanded='true'>")
          .append("<svg width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'><polyline points='15 18 9 12 15 6'/></svg>")
          .append("</button></div></aside>");

        // Main Workspace + Slim Header
        sb.append("<div class='main-area'>");
        sb.append("<header class='topbar'>")
          .append("<div class='topbar-left'>")
          .append("<button type='button' class='mobile-menu-btn' id='mobileMenuBtn' aria-label='Open navigation'>")
          .append("<svg width='16' height='16' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><line x1='3' y1='6' x2='21' y2='6'/><line x1='3' y1='12' x2='21' y2='12'/><line x1='3' y1='18' x2='21' y2='18'/></svg>")
          .append("</button>")
          .append("<nav class='breadcrumb' aria-label='Breadcrumb'>")
          .append("<a href='/'>ReliefLink Bangladesh</a><span>/</span><span class='breadcrumb-current'>").append(escapeHtml(breadcrumbLabel)).append("</span>")
          .append("</nav>")
          .append("<span class='env-badge'>").append(t(lang, "Bangladesh Operations", "বাংলাদেশ কার্যক্রম")).append("</span>")
          .append("</div>");

        sb.append("<div class='topbar-right'>")
          .append("<form method='GET' action='/search' class='global-search-form'>")
          .append(iconSearch())
          .append("<input id='globalSearchInput' class='global-search-input' type='text' name='q' placeholder='")
          .append(t(lang, "Search areas, requests...", "এলাকা বা অনুরোধ খুঁজুন...")).append("'>")
          .append("<input type='hidden' name='by' value='ALL'><span class='kbd-hint'>⌘K</span></form>");

        sb.append("<form method='POST' action='/actions/set-language' class='lang-toggle' style='margin:0;'>")
          .append("<input type='hidden' name='redirect' value='").append(escapeHtml(activePath.isEmpty() ? "/" : activePath)).append("'>")
          .append("<button type='submit' name='lang' value='en' class='lang-btn ").append("en".equals(lang) ? "active" : "").append("'>EN</button>")
          .append("<button type='submit' name='lang' value='bn' class='lang-btn ").append("bn".equals(lang) ? "active" : "").append("'>বাংলা</button>")
          .append("</form>");

        // Notification Bell Dropdown
        sb.append("<div class='dropdown-wrap'>")
          .append("<button type='button' class='icon-trigger' data-dropdown-target='notifMenu' aria-label='Notifications'>")
          .append("<svg width='15' height='15' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9'/><path d='M13.73 21a2 2 0 0 1-3.46 0'/></svg>");
        if (alertCount > 0) {
            sb.append("<span class='notif-dot'></span>");
        }
        sb.append("</button><div class='dropdown-menu' id='notifMenu'>")
          .append("<div class='dropdown-header'>").append(t(lang, "Operational Alerts", "কার্যক্রম সতর্কতা")).append("</div>")
          .append("<a class='dropdown-item' href='/requests'><span>").append(t(lang, "Critical requests", "অতি জরুরি অনুরোধ"))
          .append("</span><span class='badge badge-critical tabular'>").append(quick.criticalRequests).append("</span></a>")
          .append("<a class='dropdown-item' href='/inventory'><span>").append(t(lang, "Low-stock supplies", "স্বল্প মজুদ সামগ্রী"))
          .append("</span><span class='badge badge-high tabular'>").append(quick.lowStockItems).append("</span></a>")
          .append("</div></div>");

        // Coordinator Menu Dropdown
        sb.append("<div class='dropdown-wrap'>")
          .append("<button type='button' class='user-pill' data-dropdown-target='userMenu'>")
          .append("<span class='user-avatar'>CO</span><span>").append(t(lang, "Coordinator", "সমন্বয়ক")).append("</span></button>")
          .append("<div class='dropdown-menu' id='userMenu'>")
          .append("<div class='dropdown-header'>").append(t(lang, "Academic Simulation Desk", "একাডেমিক সিমুলেশন ডেস্ক")).append("</div>")
          .append("<a class='dropdown-item' href='/events'>").append(t(lang, "Official Disaster Portals", "সরকারি দুর্যোগ পোর্টাল")).append("</a>")
          .append("<a class='dropdown-item' href='/settings'>").append(t(lang, "System Settings", "সিস্টেম সেটিংস")).append("</a>")
          .append("</div></div>");

        sb.append("</div></header>");

        // Main Content Canvas
        sb.append("<main class='content-wrap'>");

        if (flashMsg != null && !flashMsg.isEmpty()) {
            String bannerClass = "error".equalsIgnoreCase(status) ? "notice-error" : "notice-success";
            sb.append("<div class='notice-banner ").append(bannerClass).append("'><div>")
              .append(escapeHtml(flashMsg)).append("</div></div>");
        }

        sb.append(innerHtml);
        sb.append("<footer class='academic-footer'><div class='academic-strip'><span>")
          .append(t(lang, "Academic simulation: Local administrative tiers (DDMC/UZDMC/UDMC/PDMC/CCDMC) are reporting labels only. Not an official Government of Bangladesh system.",
                  "একাডেমিক সিমুলেশন: স্থানীয় প্রশাসনিক স্তর (DDMC/UZDMC/UDMC/PDMC/CCDMC) কেবল রিপোর্টিং শ্রেণিবিন্যাস; এটি সরকারি সিস্টেম নয়।"))
          .append("</span><a href='/settings'>").append(t(lang, "Emergency Info & Sources", "জরুরি তথ্য ও সূত্র")).append("</a></div></footer>");
        sb.append("</main></div></div>");

        if (flashMsg != null && !flashMsg.isEmpty()) {
            String toastClass = "error".equalsIgnoreCase(status) ? "toast toast-error" : "toast";
            sb.append("<div class='toast-wrap'><div class='").append(toastClass).append("' id='flashToast'>")
              .append("<span>").append(escapeHtml(flashMsg)).append("</span>")
              .append("<button type='button' class='toast-close' id='toastCloseBtn' aria-label='Close'>&times;</button>")
              .append("</div></div>");
        }

        sb.append("<script src='/public/app.js'></script></body></html>");
        return sb.toString();
    }

    // =========================================================================
    // COMPONENT HELPERS & INLINE SVG LINE ICONS
    // =========================================================================
    private String navLink(String href, String activePath, String label, String count, String svgIcon) {
        boolean isActive = href.equals(activePath);
        String active = isActive ? " active" : "";
        String aria = isActive ? " aria-current='page'" : "";
        String countHtml = (count != null && !count.isEmpty()) ? "<span class='nav-count'>" + escapeHtml(count) + "</span>" : "";
        return "<a class='nav-link" + active + "'" + aria + " href='" + href + "' title='" + escapeHtml(label) + "'>"
                + svgIcon + "<span class='nav-label'>" + escapeHtml(label) + "</span>" + countHtml + "</a>";
    }

    private String metricCell(String label, String value, String meta, String svgIcon, String iconClass) {
        return "<div class='metric-cell'><div class='metric-head'><span class='metric-label'>" + escapeHtml(label)
                + "</span><span class='metric-icon " + iconClass + "'>" + svgIcon + "</span></div>"
                + "<div class='metric-value'>" + escapeHtml(value) + "</div>"
                + "<div class='metric-meta'>" + escapeHtml(meta) + "</div></div>";
    }

    private String urgencyBadge(String lang, int level) {
        String cls;
        String label;
        switch (level) {
            case 5: cls = "badge-critical"; label = t(lang, "Critical", "অতি জরুরি"); break;
            case 4: cls = "badge-high"; label = t(lang, "High", "উচ্চ"); break;
            case 3: cls = "badge-moderate"; label = t(lang, "Moderate", "মাঝারি"); break;
            case 2: cls = "badge-low"; label = t(lang, "Low", "নিম্ন"); break;
            default: cls = "badge-minimal"; label = t(lang, "Minimal", "ন্যূনতম"); break;
        }
        return "<span class='badge " + cls + "'>" + level + " · " + escapeHtml(label) + "</span>";
    }

    private String damageBadge(int level) {
        String cls = level >= 5 ? "badge-critical" : (level == 4 ? "badge-high" : (level == 3 ? "badge-moderate" : "badge-low"));
        return "<span class='badge " + cls + "'>" + level + "/5 · " + escapeHtml(AffectedArea.getDamageLabel(level)) + "</span>";
    }

    private String renderVerticalChart(ReliefManagementService.GroupCount[] groups, String emptyText) {
        if (groups == null || groups.length == 0) {
            return "<p class='panel-subtitle' style='margin:0;'>" + escapeHtml(emptyText) + "</p>";
        }
        int maxVal = 1;
        for (int i = 0; i < groups.length; i++) {
            if (groups[i].count > maxVal) maxVal = groups[i].count;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("<div class='vbar-chart'>");
        for (int i = 0; i < groups.length; i++) {
            int pct = Math.max(10, (int) Math.round((groups[i].count * 100.0) / maxVal));
            String peakCls = (groups[i].count == maxVal) ? " is-peak" : "";
            sb.append("<div class='vbar-col' title='").append(escapeHtml(groups[i].label + ": " + groups[i].count)).append("'>")
              .append("<span class='vbar-count'>").append(groups[i].count).append("</span>")
              .append("<div class='vbar-bar-slot'><div class='vbar-fill").append(peakCls).append("' style='height:").append(pct).append("%;'></div></div>")
              .append("<div class='vbar-label'>").append(escapeHtml(groups[i].label)).append("</div>")
              .append("</div>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String renderHorizontalBars(ReliefManagementService.GroupCount[] groups, int denom, String fillCls, String emptyText) {
        if (groups == null || groups.length == 0) {
            return "<p class='panel-subtitle' style='margin:0;'>" + escapeHtml(emptyText) + "</p>";
        }
        StringBuilder sb = new StringBuilder("<div class='hbar-list'>");
        for (int i = 0; i < groups.length; i++) {
            int pct = denom > 0 ? Math.min(100, (int) Math.round((groups[i].count * 100.0) / denom)) : 0;
            sb.append("<div class='hbar-row'><div class='hbar-meta'><span>").append(escapeHtml(groups[i].label))
              .append("</span><span class='mono cell-secondary'>").append(groups[i].count).append(" (").append(pct).append("%)</span></div>")
              .append("<div class='hbar-track'><div class='hbar-fill ").append(fillCls).append("' style='width:").append(pct).append("%;'></div></div></div>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String emptyState(String lang, String msg, String ctaHref, String ctaLabel) {
        StringBuilder sb = new StringBuilder("<div class='empty-state'><span class='empty-state-icon' aria-hidden='true'>")
                .append(iconInbox()).append("</span><p>").append(escapeHtml(msg)).append("</p>");
        if (ctaHref != null && !ctaHref.isEmpty()) {
            sb.append("<a class='btn btn-sm btn-secondary' href='").append(escapeHtml(ctaHref)).append("'>")
              .append(escapeHtml(ctaLabel)).append("</a>");
        }
        sb.append("</div>");
        return sb.toString();
    }

    private String emergencyMini(String number, String title) {
        return "<div class='emergency-item'><span class='cell-secondary'>" + escapeHtml(title)
                + "</span><span class='emergency-code'>" + escapeHtml(number) + "</span></div>";
    }

    private String officialLinkRow(String label, String url) {
        return "<div style='display:flex;justify-content:space-between;align-items:center;gap:8px;padding-bottom:8px;border-bottom:1px solid var(--border);'>"
                + "<span class='cell-primary'>" + escapeHtml(label) + "</span>"
                + "<a class='btn btn-sm btn-tertiary' href='" + escapeHtml(url) + "' target='_blank' rel='noopener noreferrer'>Open &nearr;</a></div>";
    }

    private String kvItem(String label, String htmlVal) {
        return "<div class='kv-item'><span class='kv-label'>" + escapeHtml(label) + "</span><span class='kv-val'>" + htmlVal + "</span></div>";
    }

    private String kvItemFull(String label, String htmlVal) {
        return "<div class='kv-item full'><span class='kv-label'>" + escapeHtml(label) + "</span><span class='kv-val'>" + htmlVal + "</span></div>";
    }

    private String presetChip(String name, String category, String unit) {
        return "<button type='button' class='chip-btn' data-preset-name='" + escapeHtml(name)
                + "' data-preset-category='" + escapeHtml(category)
                + "' data-preset-unit='" + escapeHtml(unit) + "'>+ " + escapeHtml(name) + "</button>";
    }

    private String formField(String name, String label, boolean req, String placeholder) {
        return "<div class='form-group'><label>" + escapeHtml(label) + "</label><input type='text' name='"
                + escapeHtml(name) + "' placeholder='" + escapeHtml(placeholder) + "'" + (req ? " required" : "") + "></div>";
    }

    private String numberField(String name, String label, boolean req, String min, String placeholder) {
        return "<div class='form-group'><label>" + escapeHtml(label) + "</label><input type='number' name='"
                + escapeHtml(name) + "' min='" + escapeHtml(min) + "' placeholder='" + escapeHtml(placeholder) + "'" + (req ? " required" : "") + "></div>";
    }

    private String selectField(String name, String label, String[] options, String selected) {
        StringBuilder sb = new StringBuilder("<div class='form-group'><label>").append(escapeHtml(label))
                .append("</label><select name='").append(escapeHtml(name)).append("'>");
        for (int i = 0; i < options.length; i++) {
            String sel = options[i].equals(selected) ? " selected" : "";
            sb.append("<option value='").append(escapeHtml(options[i])).append("'").append(sel).append(">")
              .append(escapeHtml(options[i])).append("</option>");
        }
        sb.append("</select></div>");
        return sb.toString();
    }

    private String damageSelect(String name, String lang) {
        return "<div class='form-group'><label>" + t(lang, "Damage Level *", "ক্ষতির মাত্রা *")
                + "</label><select name='" + escapeHtml(name) + "'>"
                + "<option value='5'>5 — Extreme</option><option value='4'>4 — Severe</option>"
                + "<option value='3' selected>3 — Significant</option><option value='2'>2 — Moderate</option>"
                + "<option value='1'>1 — Minor</option></select></div>";
    }

    private String urgencySelect(String name, String lang) {
        return "<div class='form-group'>" + urgencySelectInner(name, lang) + "</div>";
    }

    private String urgencySelectInner(String name, String lang) {
        return "<label>" + t(lang, "Urgency Tier *", "জরুরি মাত্রা *") + "</label><select name='" + escapeHtml(name) + "'>"
                + "<option value='5'>5 — Critical</option><option value='4' selected>4 — High</option>"
                + "<option value='3'>3 — Moderate</option><option value='2'>2 — Low</option>"
                + "<option value='1'>1 — Minimal</option></select>";
    }

    private String supplySelect(String name, String label, SupplyItem[] supplies, String lang) {
        StringBuilder sb = new StringBuilder("<div class='form-group'><label>").append(escapeHtml(label))
                .append("</label><select name='").append(escapeHtml(name)).append("' required>");
        if (supplies.length == 0) {
            sb.append("<option value=''>-- ").append(t(lang, "No supplies in inventory", "ইনভেন্টরিতে সামগ্রী নেই")).append(" --</option>");
        } else {
            for (int i = 0; i < supplies.length; i++) {
                SupplyItem s = supplies[i];
                sb.append("<option value='").append(escapeHtml(s.getSupplyId())).append("'>")
                  .append(escapeHtml(s.getSupplyId())).append(" — ").append(escapeHtml(s.getSupplyName()))
                  .append(" (").append(fmtNum(s.getAvailableQuantity())).append(" ").append(escapeHtml(s.getUnit())).append(")</option>");
            }
        }
        sb.append("</select></div>");
        return sb.toString();
    }

    private boolean matchesAreaFilter(AffectedArea a, String q) {
        return (a.getAreaId() != null && a.getAreaId().toLowerCase().contains(q))
                || (a.getAreaName() != null && a.getAreaName().toLowerCase().contains(q))
                || (a.getDistrict() != null && a.getDistrict().toLowerCase().contains(q))
                || (a.getUpazila() != null && a.getUpazila().toLowerCase().contains(q))
                || (a.getDisasterType() != null && a.getDisasterType().toLowerCase().contains(q));
    }

    private boolean matchesHistoryFilter(DistributionRecord d, String q) {
        return (d.getDistributionId() != null && d.getDistributionId().toLowerCase().contains(q))
                || (d.getAreaName() != null && d.getAreaName().toLowerCase().contains(q))
                || (d.getDistrict() != null && d.getDistrict().toLowerCase().contains(q))
                || (d.getSupplyName() != null && d.getSupplyName().toLowerCase().contains(q));
    }

    private String nonEmptyOrDash(String s) {
        return (s == null || s.trim().isEmpty()) ? "—" : s.trim();
    }

    private String iconHome() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><path d='M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z'/><polyline points='9 22 9 12 15 12 15 22'/></svg>"; }
    private String iconMapPin() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><path d='M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z'/><circle cx='12' cy='10' r='3'/></svg>"; }
    private String iconFlag() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><path d='M4 15s1-1 4-1 5 2 8 2 4-1 4-1V3s-1 1-4 1-5-2-8-2-4 1-4 1z'/><line x1='4' y1='22' x2='4' y2='15'/></svg>"; }
    private String iconInbox() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><polyline points='22 12 16 12 14 15 10 15 8 12 2 12'/><path d='M5.45 5.11L2 12v6a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-6l-3.45-6.89A2 2 0 0 0 16.76 4H7.24a2 2 0 0 0-1.79 1.11z'/></svg>"; }
    private String iconBox() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><path d='M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z'/><polyline points='3.27 6.96 12 12.01 20.73 6.96'/><line x1='12' y1='22.08' x2='12' y2='12'/></svg>"; }
    private String iconSend() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><line x1='22' y1='2' x2='11' y2='13'/><polygon points='22 2 15 22 11 13 2 9 22 2'/></svg>"; }
    private String iconClock() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><circle cx='12' cy='12' r='10'/><polyline points='12 6 12 12 16 14'/></svg>"; }
    private String iconSearch() { return "<svg viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='1.8'><circle cx='11' cy='11' r='8'/><line x1='21' y1='21' x2='16.65' y2='16.65'/></svg>"; }
    private String iconChart() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><line x1='18' y1='20' x2='18' y2='10'/><line x1='12' y1='20' x2='12' y2='4'/><line x1='6' y1='20' x2='6' y2='14'/></svg>"; }
    private String iconSettings() { return "<svg viewBox='0 0 24 24' fill='none' stroke-width='1.8'><circle cx='12' cy='12' r='3'/><path d='M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z'/></svg>"; }
    private String iconAlert() { return "<svg width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><path d='M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z'/><line x1='12' y1='9' x2='12' y2='13'/><line x1='12' y1='17' x2='12.01' y2='17'/></svg>"; }
    private String iconCheck() { return "<svg width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><polyline points='20 6 9 17 4 12'/></svg>"; }
    private String iconLayers() { return "<svg width='14' height='14' viewBox='0 0 24 24' fill='none' stroke='currentColor' stroke-width='2'><polygon points='12 2 2 7 12 12 22 7 12 2'/><polyline points='2 17 12 22 22 17'/><polyline points='2 12 12 17 22 12'/></svg>"; }
}
