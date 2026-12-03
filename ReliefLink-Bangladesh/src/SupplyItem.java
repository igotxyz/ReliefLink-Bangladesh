/**
 * Represents a relief supply item stored inside the fixed-capacity ReliefInventory array.
 */
public class SupplyItem {
    private String supplyId;
    private String supplyName;
    private String category;
    private int availableQuantity;
    private String unit;               // kg, litres, packets, pieces, sachets, kits, rolls, cartons
    private int minimumStockLevel;
    private String lastUpdatedTimestamp;

    public SupplyItem() {
    }

    public SupplyItem(
            String supplyId,
            String supplyName,
            String category,
            int availableQuantity,
            String unit,
            int minimumStockLevel,
            String lastUpdatedTimestamp) {
        this.supplyId = supplyId;
        this.supplyName = supplyName;
        this.category = category;
        this.availableQuantity = availableQuantity;
        this.unit = unit;
        this.minimumStockLevel = minimumStockLevel;
        this.lastUpdatedTimestamp = lastUpdatedTimestamp;
    }

    public boolean isLowStock() {
        return availableQuantity <= minimumStockLevel;
    }

    public String getSupplyId() { return supplyId; }
    public void setSupplyId(String supplyId) { this.supplyId = supplyId; }

    public String getSupplyName() { return supplyName; }
    public void setSupplyName(String supplyName) { this.supplyName = supplyName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public int getAvailableQuantity() { return availableQuantity; }
    public void setAvailableQuantity(int availableQuantity) { this.availableQuantity = availableQuantity; }

    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }

    public int getMinimumStockLevel() { return minimumStockLevel; }
    public void setMinimumStockLevel(int minimumStockLevel) { this.minimumStockLevel = minimumStockLevel; }

    public String getLastUpdatedTimestamp() { return lastUpdatedTimestamp; }
    public void setLastUpdatedTimestamp(String lastUpdatedTimestamp) { this.lastUpdatedTimestamp = lastUpdatedTimestamp; }
}
