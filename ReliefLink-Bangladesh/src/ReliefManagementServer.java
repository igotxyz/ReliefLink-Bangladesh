import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.Executors;

/**
 * Embedded Java HttpServer bound strictly to 127.0.0.1:8080.
 * Serves server-rendered HTML5 pages, safe static assets from public/,
 * and handles UTF-8 application/x-www-form-urlencoded POST actions with
 * POST/Redirect/GET and server-side validation.
 *
 * Uses NO HashMap, ArrayList, or external libraries.
 */
public class ReliefManagementServer {
    public static final String DEFAULT_HOST = "127.0.0.1";
    public static final int DEFAULT_PORT = 8080;
    private static final int MAX_BODY_BYTES = 262144; // 256 KB

    private final ReliefManagementService service;
    private final HtmlRenderer renderer;
    private final Path publicDir;
    private HttpServer server;

    /**
     * Lightweight array-backed form/query parameter container (replaces Map).
     */
    public static class ParamMap {
        private String[] keys;
        private String[] values;
        private int size;

        public ParamMap() {
            this.keys = new String[16];
            this.values = new String[16];
            this.size = 0;
        }

        public void put(String key, String value) {
            if (key == null) return;
            for (int i = 0; i < size; i++) {
                if (keys[i].equals(key)) {
                    values[i] = value;
                    return;
                }
            }
            if (size >= keys.length) {
                int nextCap = keys.length * 2;
                String[] nk = new String[nextCap];
                String[] nv = new String[nextCap];
                for (int i = 0; i < size; i++) {
                    nk[i] = keys[i];
                    nv[i] = values[i];
                }
                keys = nk;
                values = nv;
            }
            keys[size] = key;
            values[size] = value;
            size++;
        }

        public String get(String key) {
            return get(key, "");
        }

        public String get(String key, String fallback) {
            if (key == null) return fallback;
            for (int i = 0; i < size; i++) {
                if (keys[i].equals(key)) {
                    return values[i] != null ? values[i] : fallback;
                }
            }
            return fallback;
        }

        public int getInt(String key, int fallback) {
            String raw = get(key, "").trim();
            if (raw.isEmpty()) return fallback;
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Invalid integer value for field '" + key + "': " + raw);
            }
        }
    }

    public ReliefManagementServer(ReliefManagementService service, String publicDirPath) {
        this.service = service;
        this.renderer = new HtmlRenderer(service);
        this.publicDir = Paths.get(publicDirPath).toAbsolutePath().normalize();
    }

    public void start(int port) throws IOException {
        InetAddress loopback = InetAddress.getByName(DEFAULT_HOST);
        server = HttpServer.create(new InetSocketAddress(loopback, port), 0);
        server.setExecutor(Executors.newFixedThreadPool(8));

        server.createContext("/", new AppHandler());
        server.createContext("/public", new StaticHandler());
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    private class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
                    sendText(exchange, 405, "Method Not Allowed");
                    return;
                }
                String rawPath = exchange.getRequestURI().getPath();
                if (!rawPath.startsWith("/public/")) {
                    sendText(exchange, 404, "Not Found");
                    return;
                }
                String relative = rawPath.substring("/public/".length());
                if (relative.isEmpty() || relative.contains("..") || relative.contains("\\") || relative.contains("/")) {
                    sendText(exchange, 403, "Forbidden");
                    return;
                }
                Path target = publicDir.resolve(relative).normalize();
                if (!target.startsWith(publicDir) || !Files.exists(target) || Files.isDirectory(target)) {
                    sendText(exchange, 404, "Not Found");
                    return;
                }

                String contentType;
                if (relative.endsWith(".css")) {
                    contentType = "text/css; charset=UTF-8";
                } else if (relative.endsWith(".js")) {
                    contentType = "application/javascript; charset=UTF-8";
                } else {
                    sendText(exchange, 403, "Unsupported static file type");
                    return;
                }

                byte[] bytes = Files.readAllBytes(target);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
            } catch (Exception ex) {
                sendText(exchange, 500, "Internal Server Error");
            }
        }
    }

    private class AppHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod().toUpperCase();
            String path = exchange.getRequestURI().getPath();

            try {
                ParamMap query = parseEncodedParams(exchange.getRequestURI().getRawQuery());
                String lang = resolveLanguage(exchange, query);
                if ("GET".equals(method)) {
                    handleGet(exchange, path, query, lang);
                } else if ("POST".equals(method)) {
                    handlePost(exchange, path, query, lang);
                } else {
                    sendText(exchange, 405, "Method Not Allowed");
                }
            } catch (BodyTooLargeException ex) {
                sendText(exchange, 413, "Payload Too Large (max 256 KB).");
            } catch (Exception ex) {
                String safeErr = HtmlRenderer.escapeHtml(ex.getMessage() != null ? ex.getMessage() : "Unexpected server error");
                sendHtml(exchange, 500, "<!DOCTYPE html><html><body style='font-family:sans-serif;padding:2rem;'><h2>Server Error</h2><p>"
                        + safeErr + "</p><a href='/'>Return to Dashboard</a></body></html>");
            }
        }
    }

    private void handleGet(HttpExchange exchange, String path, ParamMap query, String lang) throws IOException {
        String statusType = query.get("status", "");
        String flashMsg = query.get("msg", "");
        String html;

        switch (path) {
            case "/":
                html = renderer.renderDashboard(lang, statusType, flashMsg);
                break;
            case "/areas":
                html = renderer.renderAreasPage(lang, statusType, flashMsg,
                        query.get("areaId", ""), query.get("q", ""), query.getInt("page", 1));
                break;
            case "/events":
                html = renderer.renderEventsPage(lang, statusType, flashMsg);
                break;
            case "/requests":
                html = renderer.renderRequestsPage(lang, statusType, flashMsg);
                break;
            case "/inventory":
                html = renderer.renderInventoryPage(lang, statusType, flashMsg, query.get("q", ""));
                break;
            case "/distributions":
                html = renderer.renderDistributionsPage(lang, statusType, flashMsg,
                        query.get("sort", "chronological"), query.get("shortageSupplyId", ""),
                        query.get("shortageQty", ""));
                break;
            case "/history":
                html = renderer.renderHistoryPage(lang, statusType, flashMsg,
                        query.get("sort", "chronological"), query.get("q", ""));
                break;
            case "/search":
                html = renderer.renderSearchPage(lang, statusType, flashMsg,
                        query.get("q", ""), query.get("by", "ALL"));
                break;
            case "/reports":
                html = renderer.renderReportsPage(lang, statusType, flashMsg,
                        query.get("sort", "desc"));
                break;
            case "/settings":
                html = renderer.renderSettingsPage(lang, statusType, flashMsg);
                break;
            default:
                sendHtml(exchange, 404, renderer.renderNotFoundPage(lang, path));
                return;
        }
        sendHtml(exchange, 200, html);
    }

    private void handlePost(HttpExchange exchange, String path, ParamMap query, String lang)
            throws IOException, BodyTooLargeException {
        ParamMap form = parseRequestBody(exchange);
        String activeLang = form.get("lang", lang);
        if (!"bn".equalsIgnoreCase(activeLang)) {
            activeLang = "en";
        } else {
            activeLang = "bn";
        }

        try {
            switch (path) {
                case "/actions/register-area-and-request": {
                    ReliefRequest req = service.registerAreaAndInitialRequest(
                            form.get("areaName"),
                            form.get("division"),
                            form.get("district"),
                            form.get("upazila"),
                            form.get("localGovernmentType"),
                            form.get("unionName"),
                            form.get("wardNumber"),
                            form.get("localityName"),
                            form.get("localityType"),
                            form.get("disasterType"),
                            form.get("disasterEventName"),
                            form.getInt("affectedPopulation", 0),
                            form.getInt("affectedHouseholds", 0),
                            form.getInt("damageLevel", 0),
                            form.get("roadAccessStatus"),
                            form.get("drinkingWaterStatus"),
                            form.get("shelterStatus"),
                            form.get("coordinationLevel"),
                            form.get("warningSource"),
                            form.get("warningReference"),
                            form.get("warningIssuedAt"),
                            form.get("bmdSignalReference"),
                            form.get("warningVerificationDate"),
                            form.get("warningNotes"),
                            form.get("supplyId"),
                            form.getInt("requestedQuantity", 0),
                            form.getInt("urgencyLevel", 0),
                            form.get("urgencyJustification")
                    );
                    String msg = activeLang.equals("bn")
                            ? "এলাকা " + req.getAffectedArea().getAreaId() + " এবং অনুরোধ " + req.getRequestId() + " নিবন্ধিত হয়েছে।"
                            : "Registered Area " + req.getAffectedArea().getAreaId() + " with initial Request " + req.getRequestId() + ".";
                    redirectWithFlash(exchange, "/areas", "success", msg);
                    return;
                }

                case "/actions/create-request": {
                    ReliefRequest req = service.createAdditionalRequest(
                            form.get("areaId"),
                            form.get("supplyId"),
                            form.getInt("requestedQuantity", 0),
                            form.getInt("urgencyLevel", 0),
                            form.get("urgencyJustification")
                    );
                    String msg = activeLang.equals("bn")
                            ? "এলাকা " + req.getAffectedArea().getAreaId() + "-এর জন্য নতুন অনুরোধ " + req.getRequestId() + " হিপে যুক্ত হয়েছে।"
                            : "Added Request " + req.getRequestId() + " for Area " + req.getAffectedArea().getAreaId() + " into Max-Heap.";
                    redirectWithFlash(exchange, "/requests", "success", msg);
                    return;
                }

                case "/actions/register-event": {
                    String areaName = form.get("areaName");
                    if (areaName.trim().isEmpty()) {
                        areaName = form.get("disasterEventName") + " - " + form.get("upazila");
                    }
                    ReliefRequest req = service.registerAreaAndInitialRequest(
                            areaName,
                            form.get("division"),
                            form.get("district"),
                            form.get("upazila"),
                            form.get("localGovernmentType", "Union Parishad"),
                            form.get("unionName", ""),
                            form.get("wardNumber", ""),
                            form.get("localityName", form.get("upazila") + " Center"),
                            form.get("localityType", "Village"),
                            form.get("disasterType"),
                            form.get("disasterEventName"),
                            form.getInt("affectedPopulation", 100),
                            form.getInt("affectedHouseholds", 25),
                            form.getInt("damageLevel", 3),
                            form.get("roadAccessStatus", "Partially Passable"),
                            form.get("drinkingWaterStatus", "Disrupted"),
                            form.get("shelterStatus", "Needed"),
                            form.get("coordinationLevel", "District"),
                            form.get("warningSource"),
                            form.get("warningReference"),
                            form.get("warningIssuedAt"),
                            form.get("bmdSignalReference"),
                            form.get("warningVerificationDate"),
                            form.get("warningNotes"),
                            form.get("supplyId"),
                            form.getInt("requestedQuantity", 10),
                            form.getInt("urgencyLevel", 4),
                            form.get("urgencyJustification", "Manual disaster incident entry initial allocation.")
                    );
                    String msg = activeLang.equals("bn")
                            ? "দুর্যোগ ঘটনা ও সতর্কতা তথ্য সংরক্ষিত হয়েছে (" + req.getAffectedArea().getAreaId() + ")।"
                            : "Recorded manual disaster incident (" + req.getAffectedArea().getAreaId() + " / " + req.getRequestId() + ").";
                    redirectWithFlash(exchange, "/events", "success", msg);
                    return;
                }

                case "/actions/add-supply": {
                    SupplyItem item = service.addSupply(
                            form.get("supplyId"),
                            form.get("supplyName"),
                            form.get("category"),
                            form.getInt("availableQuantity", -1),
                            form.get("unit"),
                            form.getInt("minimumStockLevel", -1)
                    );
                    String msg = activeLang.equals("bn")
                            ? "নতুন ত্রাণ সামগ্রী যুক্ত হয়েছে: " + item.getSupplyId() + " (" + item.getSupplyName() + ")।"
                            : "Added supply item " + item.getSupplyId() + " (" + item.getSupplyName() + ").";
                    redirectWithFlash(exchange, "/inventory", "success", msg);
                    return;
                }

                case "/actions/update-stock": {
                    String supplyId = form.get("supplyId");
                    int newQty = form.getInt("availableQuantity", -1);
                    int newMin = form.getInt("minimumStockLevel", -1);
                    service.updateSupplyStock(supplyId, newQty, newMin);
                    String msg = activeLang.equals("bn")
                            ? "মজুদ হালনাগাদ সম্পন্ন হয়েছে: " + supplyId + "।"
                            : "Updated stock and threshold for " + supplyId + ".";
                    redirectWithFlash(exchange, "/inventory", "success", msg);
                    return;
                }

                case "/actions/replenish-stock": {
                    String supplyId = form.get("supplyId");
                    int addQty = form.getInt("addQuantity", 0);
                    service.replenishSupplyStock(supplyId, addQty);
                    String msg = activeLang.equals("bn")
                            ? supplyId + "-এ +" + addQty + " মজুদ যোগ হয়েছে। এখন পুনরায় বিতরণ প্রক্রিয়া চালান।"
                            : "Replenished " + supplyId + " by +" + addQty + ". Ready to retry distribution.";
                    String returnTo = form.get("returnTo", "/distributions");
                    redirectWithFlash(exchange, returnTo, "success", msg);
                    return;
                }

                case "/actions/process-next": {
                    if (!"yes".equalsIgnoreCase(form.get("confirmDistribution"))) {
                        redirectWithFlash(exchange, "/distributions", "error",
                                activeLang.equals("bn")
                                        ? "বিতরণ সম্পন্ন করার আগে অনুগ্রহ করে অ্যাডমিনিস্ট্রেটর নিশ্চিতকরণ চেকবক্সে টিক দিন।"
                                        : "Please check administrator confirmation before completing distribution.");
                        return;
                    }
                    ReliefManagementService.ProcessOutcome outcome = service.processNextRequest(
                            form.get("distributionPoint"),
                            form.get("expectedRequestId")
                    );
                    if (outcome.success) {
                        String msg = activeLang.equals("bn")
                                ? "বিতরণ সম্পন্ন হয়েছে! ডিস্ট্রিবিউশন আইডি: " + outcome.record.getDistributionId()
                                        + " (" + outcome.record.getAreaName() + ")"
                                : outcome.message;
                        redirectWithFlash(exchange, "/distributions", "success", msg);
                    } else {
                        String errMsg = outcome.message;
                        if (activeLang.equals("bn") && outcome.request != null && outcome.shortageQuantity > 0) {
                            errMsg = outcome.request.getSupplyId() + "-এর মজুদ অপর্যাপ্ত (মজুদ: "
                                    + outcome.availableQuantity + ", অনুরোধ: " + outcome.request.getRequestedQuantity()
                                    + ", ঘাটতি: " + outcome.shortageQuantity + ")। অনুরোধ "
                                    + outcome.request.getRequestId() + " মূল আগমন ক্রম #"
                                    + outcome.request.getArrivalSequence() + "-এ পুনরায় যুক্ত হয়েছে।";
                        }
                        String base = "/distributions?status=error&msg=" + urlEnc(errMsg);
                        if (outcome.request != null && outcome.shortageQuantity > 0) {
                            base += "&shortageSupplyId=" + urlEnc(outcome.request.getSupplyId())
                                    + "&shortageQty=" + outcome.shortageQuantity;
                        }
                        exchange.getResponseHeaders().set("Location", base);
                        exchange.sendResponseHeaders(303, -1);
                        exchange.close();
                    }
                    return;
                }

                case "/actions/load-demo-data": {
                    int added = service.loadBangladeshDemoData();
                    String msg = activeLang.equals("bn")
                            ? "বাংলাদেশ শিক্ষামূলক ডেমো ডেটা লোড সম্পন্ন (" + added + "টি নতুন এন্ট্রি যুক্ত হয়েছে)।"
                            : "Bangladesh educational demo data loaded (" + added + " new entries added; duplicates prevented).";
                    redirectWithFlash(exchange, "/", "success", msg);
                    return;
                }

                case "/actions/reset": {
                    if (!"RESET".equalsIgnoreCase(form.get("confirmReset").trim())) {
                        redirectWithFlash(exchange, "/settings", "error",
                                activeLang.equals("bn")
                                        ? "ডেটা রিসেট করতে নিশ্চিতকরণ বক্সে RESET লিখুন।"
                                        : "Type RESET in the confirmation box to clear all stored data.");
                        return;
                    }
                    service.resetAllData();
                    redirectWithFlash(exchange, "/settings", "success",
                            activeLang.equals("bn")
                                    ? "সমস্ত স্থানীয় ডেটা এবং ফাইল রিসেট করা হয়েছে।"
                                    : "All application data and persistence files have been reset.");
                    return;
                }

                case "/actions/set-language": {
                    String nextLang = "bn".equalsIgnoreCase(form.get("lang")) ? "bn" : "en";
                    String redirectTarget = form.get("redirect", "/");
                    if (!redirectTarget.startsWith("/")) {
                        redirectTarget = "/";
                    }
                    exchange.getResponseHeaders().add("Set-Cookie", "relieflink_lang=" + nextLang + "; Path=/; SameSite=Lax");
                    exchange.getResponseHeaders().set("Location", redirectTarget);
                    exchange.sendResponseHeaders(303, -1);
                    exchange.close();
                    return;
                }

                default:
                    sendText(exchange, 404, "Action not found");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            String target = resolveErrorRedirect(path);
            redirectWithFlash(exchange, target, "error", localizeErrorMessage(activeLang, ex.getMessage()));
        }
    }

    private String localizeErrorMessage(String lang, String msg) {
        if (!"bn".equals(lang) || msg == null) {
            return msg;
        }
        if (msg.contains("Area name is required")) return "এলাকার নাম আবশ্যক।";
        if (msg.contains("Division is required")) return "বিভাগ নির্বাচন আবশ্যক।";
        if (msg.contains("District (Zila) is required")) return "জেলার নাম আবশ্যক।";
        if (msg.contains("Upazila is required")) return "উপজেলার নাম আবশ্যক।";
        if (msg.contains("Locality name")) return "স্থানীয় এলাকার নাম (গ্রাম/মহল্লা/চর/হাওর) আবশ্যক।";
        if (msg.contains("Disaster type is required")) return "দুর্যোগের ধরন আবশ্যক।";
        if (msg.contains("Affected population")) return "ক্ষতিগ্রস্ত জনসংখ্যা শূন্যের বেশি হতে হবে।";
        if (msg.contains("Affected households")) return "ক্ষতিগ্রস্ত পরিবার সংখ্যা ঋণাত্মক হতে পারে না।";
        if (msg.contains("Damage level")) return "ক্ষয়ক্ষতির মাত্রা ১ থেকে ৫-এর মধ্যে হতে হবে।";
        if (msg.contains("Supply selection is required")) return "ত্রাণ সামগ্রী নির্বাচন আবশ্যক।";
        if (msg.contains("Requested quantity")) return "অনুরোধকৃত পরিমাণ শূন্যের বেশি হতে হবে।";
        if (msg.contains("Urgency level")) return "জরুরি মাত্রা ১ থেকে ৫-এর মধ্যে হতে হবে।";
        if (msg.contains("Short urgency justification")) return "জরুরি মাত্রার সংক্ষিপ্ত কারণ আবশ্যক।";
        if (msg.contains("Duplicate Supply ID")) return "এই সামগ্রী আইডি (Supply ID) ইতিমধ্যেই বিদ্যমান।";
        if (msg.contains("cannot be negative")) return "মজুদ বা ন্যূনতম সীমা ঋণাত্মক হতে পারে না।";
        if (msg.contains("capacity") && msg.contains("full")) return "ইনভেন্টরি অ্যারের ধারণক্ষমতা পূর্ণ হয়েছে।";
        if (msg.contains("Invalid integer")) return "অবৈধ সংখ্যা ইনপুট দেওয়া হয়েছে।";
        return msg;
    }

    private String resolveErrorRedirect(String actionPath) {
        switch (actionPath) {
            case "/actions/register-area-and-request":
                return "/areas";
            case "/actions/create-request":
                return "/areas";
            case "/actions/register-event":
                return "/events";
            case "/actions/add-supply":
            case "/actions/update-stock":
                return "/inventory";
            case "/actions/process-next":
            case "/actions/replenish-stock":
                return "/distributions";
            case "/actions/reset":
                return "/settings";
            default:
                return "/";
        }
    }

    private void redirectWithFlash(HttpExchange exchange, String path, String status, String message) throws IOException {
        String sep = path.contains("?") ? "&" : "?";
        String location = path + sep + "status=" + urlEnc(status) + "&msg=" + urlEnc(message);
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    private String resolveLanguage(HttpExchange exchange, ParamMap query) {
        String qLang = query.get("lang", "");
        if ("bn".equalsIgnoreCase(qLang)) {
            exchange.getResponseHeaders().add("Set-Cookie", "relieflink_lang=bn; Path=/; SameSite=Lax");
            return "bn";
        }
        if ("en".equalsIgnoreCase(qLang)) {
            exchange.getResponseHeaders().add("Set-Cookie", "relieflink_lang=en; Path=/; SameSite=Lax");
            return "en";
        }
        Headers headers = exchange.getRequestHeaders();
        String cookieHeader = headers.getFirst("Cookie");
        if (cookieHeader != null) {
            String[] cookies = cookieHeader.split(";");
            for (int i = 0; i < cookies.length; i++) {
                String c = cookies[i].trim();
                if (c.startsWith("relieflink_lang=")) {
                    String val = c.substring("relieflink_lang=".length()).trim();
                    if ("bn".equalsIgnoreCase(val)) {
                        return "bn";
                    }
                }
            }
        }
        return "en";
    }

    private ParamMap parseRequestBody(HttpExchange exchange) throws IOException, BodyTooLargeException {
        InputStream is = exchange.getRequestBody();
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        byte[] chunk = new byte[4096];
        int total = 0;
        int read;
        while ((read = is.read(chunk)) != -1) {
            total += read;
            if (total > MAX_BODY_BYTES) {
                throw new BodyTooLargeException();
            }
            buffer.write(chunk, 0, read);
        }
        String raw = new String(buffer.toByteArray(), StandardCharsets.UTF_8);
        return parseEncodedParams(raw);
    }

    public static ParamMap parseEncodedParams(String raw) {
        ParamMap map = new ParamMap();
        if (raw == null || raw.isEmpty()) {
            return map;
        }
        String[] pairs = raw.split("&");
        for (int i = 0; i < pairs.length; i++) {
            String pair = pairs[i];
            if (pair.isEmpty()) continue;
            int eq = pair.indexOf('=');
            String key;
            String val;
            if (eq >= 0) {
                key = urlDec(pair.substring(0, eq));
                val = urlDec(pair.substring(eq + 1));
            } else {
                key = urlDec(pair);
                val = "";
            }
            map.put(key, val);
        }
        return map;
    }

    private static String urlEnc(String s) {
        if (s == null) return "";
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    private static String urlDec(String s) {
        if (s == null) return "";
        try {
            return URLDecoder.decode(s, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return s;
        }
    }

    private void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private void sendText(HttpExchange exchange, int status, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static class BodyTooLargeException extends Exception {
    }
}
