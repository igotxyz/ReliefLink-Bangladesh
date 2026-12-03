import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/**
 * File-based persistence engine using standard JDK file I/O and UTF-8 Base64
 * line-based serialization. Reconstructs the three mandatory structures
 * directly without using ArrayList, LinkedList, HashMap, or HashSet.
 */
public class DataStore {
    private static final String HEADER_VERSION = "RLBD_V1";

    private final Path dataDir;
    private final Path pendingFile;
    private final Path inventoryFile;
    private final Path historyFile;
    private final Path metadataFile;

    private int lastCorruptRecordCount;

    public static class Metadata {
        public long arrivalSequenceCounter = 1;
        public int areaCounter = 1;
        public int requestCounter = 1;
        public int distributionCounter = 1;
        public int supplyCounter = 1;
    }

    public DataStore(String dataDirectoryPath) {
        this.dataDir = Paths.get(dataDirectoryPath);
        this.pendingFile = dataDir.resolve("pending-requests.dat");
        this.inventoryFile = dataDir.resolve("inventory.dat");
        this.historyFile = dataDir.resolve("distribution-history.dat");
        this.metadataFile = dataDir.resolve("metadata.dat");
    }

    public int getLastCorruptRecordCount() {
        return lastCorruptRecordCount;
    }

    public void saveAll(
            ReliefRequestMaxHeap heap,
            ReliefInventory inventory,
            DistributionHistory history,
            Metadata metadata) throws IOException {
        Files.createDirectories(dataDir);
        savePendingRequests(heap);
        saveInventory(inventory);
        saveDistributionHistory(history);
        saveMetadata(metadata);
    }

    public void loadAll(
            ReliefRequestMaxHeap heap,
            ReliefInventory inventory,
            DistributionHistory history,
            Metadata metadata) throws IOException {
        lastCorruptRecordCount = 0;
        heap.clear();
        inventory.clear();
        history.clear();

        Files.createDirectories(dataDir);
        loadMetadata(metadata);
        loadInventory(inventory);
        loadPendingRequests(heap, metadata);
        loadDistributionHistory(history, metadata);
    }

    private void savePendingRequests(ReliefRequestMaxHeap heap) throws IOException {
        ReliefRequest[] items = heap.toArray();
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_VERSION).append("|PENDING\n");
        for (int i = 0; i < items.length; i++) {
            ReliefRequest r = items[i];
            AffectedArea a = r.getAffectedArea();
            sb.append(enc(r.getRequestId())).append("|")
              .append(enc(r.getSupplyId())).append("|")
              .append(r.getRequestedQuantity()).append("|")
              .append(r.getUrgencyLevel()).append("|")
              .append(enc(r.getUrgencyJustification())).append("|")
              .append(r.getArrivalSequence()).append("|")
              .append(enc(r.getCreationTimestamp())).append("|")
              .append(enc(r.getRequestStatus())).append("|")
              .append(enc(a.getAreaId())).append("|")
              .append(enc(a.getAreaName())).append("|")
              .append(enc(a.getDivision())).append("|")
              .append(enc(a.getDistrict())).append("|")
              .append(enc(a.getUpazila())).append("|")
              .append(enc(a.getLocalGovernmentType())).append("|")
              .append(enc(a.getUnionName())).append("|")
              .append(enc(a.getWardNumber())).append("|")
              .append(enc(a.getLocalityName())).append("|")
              .append(enc(a.getLocalityType())).append("|")
              .append(enc(a.getDisasterType())).append("|")
              .append(enc(a.getDisasterEventName())).append("|")
              .append(a.getAffectedPopulation()).append("|")
              .append(a.getAffectedHouseholds()).append("|")
              .append(a.getDamageLevel()).append("|")
              .append(enc(a.getRoadAccessStatus())).append("|")
              .append(enc(a.getDrinkingWaterStatus())).append("|")
              .append(enc(a.getShelterStatus())).append("|")
              .append(enc(a.getCoordinationLevel())).append("|")
              .append(enc(a.getWarningSource())).append("|")
              .append(enc(a.getWarningReference())).append("|")
              .append(enc(a.getWarningIssuedAt())).append("|")
              .append(enc(a.getBmdSignalReference())).append("|")
              .append(enc(a.getWarningVerificationDate())).append("|")
              .append(enc(a.getWarningNotes())).append("|")
              .append(enc(a.getRegistrationTimestamp()))
              .append("\n");
        }
        writeAtomically(pendingFile, sb.toString());
    }

    private void loadPendingRequests(ReliefRequestMaxHeap heap, Metadata metadata) throws IOException {
        if (!Files.exists(pendingFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(pendingFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith(HEADER_VERSION + "|")) {
                    continue;
                }
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length < 34) {
                        lastCorruptRecordCount++;
                        continue;
                    }
                    String requestId = dec(p[0]);
                    String supplyId = dec(p[1]);
                    int qty = Integer.parseInt(p[2]);
                    int urgency = Integer.parseInt(p[3]);
                    String justification = dec(p[4]);
                    long arrivalSeq = Long.parseLong(p[5]);
                    String createdAt = dec(p[6]);
                    String status = dec(p[7]);

                    if (requestId.isEmpty() || supplyId.isEmpty() || qty <= 0 || urgency < 1 || urgency > 5 || arrivalSeq < 1) {
                        lastCorruptRecordCount++;
                        continue;
                    }

                    AffectedArea area = new AffectedArea(
                            dec(p[8]), dec(p[9]), dec(p[10]), dec(p[11]), dec(p[12]),
                            dec(p[13]), dec(p[14]), dec(p[15]), dec(p[16]), dec(p[17]),
                            dec(p[18]), dec(p[19]),
                            Integer.parseInt(p[20]), Integer.parseInt(p[21]), Integer.parseInt(p[22]),
                            dec(p[23]), dec(p[24]), dec(p[25]), dec(p[26]),
                            dec(p[27]), dec(p[28]), dec(p[29]), dec(p[30]),
                            dec(p[31]), dec(p[32]), dec(p[33])
                    );

                    ReliefRequest req = new ReliefRequest(
                            requestId, area, supplyId, qty, urgency,
                            justification, arrivalSeq, createdAt, status
                    );
                    heap.insert(req);

                    if (arrivalSeq >= metadata.arrivalSequenceCounter) {
                        metadata.arrivalSequenceCounter = arrivalSeq + 1;
                    }
                } catch (Exception ex) {
                    lastCorruptRecordCount++;
                }
            }
        }
    }

    private void saveInventory(ReliefInventory inventory) throws IOException {
        SupplyItem[] items = inventory.displayInventory();
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_VERSION).append("|INVENTORY\n");
        for (int i = 0; i < items.length; i++) {
            SupplyItem item = items[i];
            sb.append(enc(item.getSupplyId())).append("|")
              .append(enc(item.getSupplyName())).append("|")
              .append(enc(item.getCategory())).append("|")
              .append(item.getAvailableQuantity()).append("|")
              .append(enc(item.getUnit())).append("|")
              .append(item.getMinimumStockLevel()).append("|")
              .append(enc(item.getLastUpdatedTimestamp()))
              .append("\n");
        }
        writeAtomically(inventoryFile, sb.toString());
    }

    private void loadInventory(ReliefInventory inventory) throws IOException {
        if (!Files.exists(inventoryFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(inventoryFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith(HEADER_VERSION + "|")) {
                    continue;
                }
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length < 7) {
                        lastCorruptRecordCount++;
                        continue;
                    }
                    String id = dec(p[0]);
                    String name = dec(p[1]);
                    String category = dec(p[2]);
                    int qty = Integer.parseInt(p[3]);
                    String unit = dec(p[4]);
                    int minStock = Integer.parseInt(p[5]);
                    String updated = dec(p[6]);
                    if (id.isEmpty() || name.isEmpty() || qty < 0 || minStock < 0) {
                        lastCorruptRecordCount++;
                        continue;
                    }
                    inventory.addSupply(new SupplyItem(id, name, category, qty, unit, minStock, updated));
                } catch (Exception ex) {
                    lastCorruptRecordCount++;
                }
            }
        }
    }

    private void saveDistributionHistory(DistributionHistory history) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_VERSION).append("|HISTORY\n");
        DistributionHistory.Node current = history.getHead();
        while (current != null) {
            DistributionRecord d = current.data;
            sb.append(enc(d.getDistributionId())).append("|")
              .append(enc(d.getRequestId())).append("|")
              .append(enc(d.getAreaId())).append("|")
              .append(enc(d.getAreaName())).append("|")
              .append(enc(d.getDivision())).append("|")
              .append(enc(d.getDistrict())).append("|")
              .append(enc(d.getUpazila())).append("|")
              .append(enc(d.getUnionOrWard())).append("|")
              .append(enc(d.getLocalityName())).append("|")
              .append(enc(d.getLocalityType())).append("|")
              .append(enc(d.getDisasterType())).append("|")
              .append(d.getAffectedPopulation()).append("|")
              .append(d.getAffectedHouseholds()).append("|")
              .append(d.getDamageLevel()).append("|")
              .append(d.getUrgencyLevel()).append("|")
              .append(enc(d.getSupplyId())).append("|")
              .append(enc(d.getSupplyName())).append("|")
              .append(d.getDistributedQuantity()).append("|")
              .append(enc(d.getDistributionPoint())).append("|")
              .append(enc(d.getDistributionTimestamp())).append("|")
              .append(enc(d.getDistributionStatus())).append("|")
              .append(enc(d.getUnit())).append("|")
              .append(enc(d.getDisasterEventName())).append("|")
              .append(enc(d.getLocalGovernmentType())).append("|")
              .append(enc(d.getCoordinationLevel())).append("|")
              .append(enc(d.getRoadAccessStatus())).append("|")
              .append(enc(d.getDrinkingWaterStatus())).append("|")
              .append(enc(d.getShelterStatus())).append("|")
              .append(enc(d.getWarningSource())).append("|")
              .append(enc(d.getWarningReference())).append("|")
              .append(enc(d.getWarningIssuedAt())).append("|")
              .append(enc(d.getBmdSignalReference())).append("|")
              .append(enc(d.getWarningVerificationDate())).append("|")
              .append(enc(d.getWarningNotes()))
              .append("\n");
            current = current.next;
        }
        writeAtomically(historyFile, sb.toString());
    }

    private void loadDistributionHistory(DistributionHistory history, Metadata metadata) throws IOException {
        if (!Files.exists(historyFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(historyFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith(HEADER_VERSION + "|")) {
                    continue;
                }
                try {
                    String[] p = line.split("\\|", -1);
                    if (p.length < 21) {
                        lastCorruptRecordCount++;
                        continue;
                    }
                    String distId = dec(p[0]);
                    String reqId = dec(p[1]);
                    String areaId = dec(p[2]);
                    int pop = Integer.parseInt(p[11]);
                    int hh = Integer.parseInt(p[12]);
                    int dmg = Integer.parseInt(p[13]);
                    int urg = Integer.parseInt(p[14]);
                    int qty = Integer.parseInt(p[17]);

                    if (distId.isEmpty() || areaId.isEmpty() || qty <= 0) {
                        lastCorruptRecordCount++;
                        continue;
                    }

                    DistributionRecord rec = new DistributionRecord(
                            distId, reqId, areaId, dec(p[3]), dec(p[4]), dec(p[5]), dec(p[6]),
                            dec(p[7]), dec(p[8]), dec(p[9]), dec(p[10]),
                            pop, hh, dmg, urg,
                            dec(p[15]), dec(p[16]), qty, dec(p[18]), dec(p[19]), dec(p[20])
                    );

                    if (p.length >= 34) {
                        rec.setUnit(dec(p[21]));
                        rec.setDisasterEventName(dec(p[22]));
                        rec.setLocalGovernmentType(dec(p[23]));
                        rec.setCoordinationLevel(dec(p[24]));
                        rec.setRoadAccessStatus(dec(p[25]));
                        rec.setDrinkingWaterStatus(dec(p[26]));
                        rec.setShelterStatus(dec(p[27]));
                        rec.setWarningSource(dec(p[28]));
                        rec.setWarningReference(dec(p[29]));
                        rec.setWarningIssuedAt(dec(p[30]));
                        rec.setBmdSignalReference(dec(p[31]));
                        rec.setWarningVerificationDate(dec(p[32]));
                        rec.setWarningNotes(dec(p[33]));
                    }
                    history.append(rec);
                } catch (Exception ex) {
                    lastCorruptRecordCount++;
                }
            }
        }
    }

    private void saveMetadata(Metadata metadata) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER_VERSION).append("|METADATA\n");
        sb.append("arrivalSequenceCounter=").append(metadata.arrivalSequenceCounter).append("\n");
        sb.append("areaCounter=").append(metadata.areaCounter).append("\n");
        sb.append("requestCounter=").append(metadata.requestCounter).append("\n");
        sb.append("distributionCounter=").append(metadata.distributionCounter).append("\n");
        sb.append("supplyCounter=").append(metadata.supplyCounter).append("\n");
        writeAtomically(metadataFile, sb.toString());
    }

    private void loadMetadata(Metadata metadata) throws IOException {
        if (!Files.exists(metadataFile)) {
            return;
        }
        try (BufferedReader reader = Files.newBufferedReader(metadataFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith(HEADER_VERSION + "|")) {
                    continue;
                }
                int eq = line.indexOf('=');
                if (eq <= 0) {
                    lastCorruptRecordCount++;
                    continue;
                }
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                try {
                    switch (key) {
                        case "arrivalSequenceCounter":
                            metadata.arrivalSequenceCounter = Long.parseLong(val);
                            break;
                        case "areaCounter":
                            metadata.areaCounter = Integer.parseInt(val);
                            break;
                        case "requestCounter":
                            metadata.requestCounter = Integer.parseInt(val);
                            break;
                        case "distributionCounter":
                            metadata.distributionCounter = Integer.parseInt(val);
                            break;
                        case "supplyCounter":
                            metadata.supplyCounter = Integer.parseInt(val);
                            break;
                        default:
                            break;
                    }
                } catch (NumberFormatException ex) {
                    lastCorruptRecordCount++;
                }
            }
        }
    }

    private void writeAtomically(Path target, String content) throws IOException {
        Path temp = target.resolveSibling(target.getFileName().toString() + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            writer.write(content);
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    private static String enc(String value) {
        if (value == null) {
            return "";
        }
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String dec(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            return "";
        }
        byte[] bytes = Base64.getDecoder().decode(encoded);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
