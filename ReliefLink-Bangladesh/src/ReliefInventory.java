/**
 * Custom fixed-capacity array structure for managing relief SupplyItem stock.
 *
 * Default capacity is 100 items (configurable via constructor).
 * Does NOT use ArrayList or any java.util collection classes.
 */
public class ReliefInventory {
    public static final int DEFAULT_CAPACITY = 100;

    private final SupplyItem[] items;
    private int size;
    private final int capacity;

    public ReliefInventory() {
        this(DEFAULT_CAPACITY);
    }

    public ReliefInventory(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Inventory capacity must be at least 1.");
        }
        this.capacity = capacity;
        this.items = new SupplyItem[capacity];
        this.size = 0;
    }

    /**
     * Adds a new supply item to the inventory array after validating capacity,
     * non-negative quantities, and duplicate ID prevention.
     * Note: Duplicate check uses searchSupply (O(n)); array append itself is O(1).
     */
    public void addSupply(SupplyItem item) {
        if (item == null) {
            throw new IllegalArgumentException("SupplyItem cannot be null.");
        }
        if (item.getSupplyId() == null || item.getSupplyId().trim().isEmpty()) {
            throw new IllegalArgumentException("Supply ID is required.");
        }
        if (item.getSupplyName() == null || item.getSupplyName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supply name is required.");
        }
        if (item.getAvailableQuantity() < 0) {
            throw new IllegalArgumentException("Available quantity cannot be negative.");
        }
        if (item.getMinimumStockLevel() < 0) {
            throw new IllegalArgumentException("Minimum stock level cannot be negative.");
        }
        if (size >= capacity) {
            throw new IllegalStateException("Inventory array capacity (" + capacity + ") is full.");
        }
        if (searchSupply(item.getSupplyId()) != null) {
            throw new IllegalArgumentException("Duplicate Supply ID: " + item.getSupplyId());
        }
        items[size++] = item;
    }

    /**
     * Searches the inventory array sequentially by Supply ID (case-insensitive).
     * Time Complexity: O(n).
     */
    public SupplyItem searchSupply(String supplyId) {
        if (supplyId == null) {
            return null;
        }
        String target = supplyId.trim();
        for (int i = 0; i < size; i++) {
            if (items[i].getSupplyId() != null && items[i].getSupplyId().equalsIgnoreCase(target)) {
                return items[i];
            }
        }
        return null;
    }

    /**
     * Searches inventory items by ID, name, or category (case-insensitive substring).
     * Time Complexity: O(n).
     */
    public SupplyItem[] searchByQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return displayInventory();
        }
        String q = query.trim().toLowerCase();
        int matchCount = 0;
        for (int i = 0; i < size; i++) {
            if (matchesQuery(items[i], q)) {
                matchCount++;
            }
        }
        SupplyItem[] results = new SupplyItem[matchCount];
        int idx = 0;
        for (int i = 0; i < size; i++) {
            if (matchesQuery(items[i], q)) {
                results[idx++] = items[i];
            }
        }
        return results;
    }

    private boolean matchesQuery(SupplyItem item, String lowerQuery) {
        if (item.getSupplyId() != null && item.getSupplyId().toLowerCase().contains(lowerQuery)) {
            return true;
        }
        if (item.getSupplyName() != null && item.getSupplyName().toLowerCase().contains(lowerQuery)) {
            return true;
        }
        return item.getCategory() != null && item.getCategory().toLowerCase().contains(lowerQuery);
    }

    /**
     * Sets the stock quantity and minimum stock level for an existing item.
     * Prevents negative values.
     * Time Complexity: O(n) due to linear search.
     */
    public void updateStock(String supplyId, int newQuantity, int newMinimumStockLevel, String timestamp) {
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Stock quantity cannot be negative.");
        }
        if (newMinimumStockLevel < 0) {
            throw new IllegalArgumentException("Minimum stock level cannot be negative.");
        }
        SupplyItem item = searchSupply(supplyId);
        if (item == null) {
            throw new IllegalArgumentException("Supply item not found: " + supplyId);
        }
        item.setAvailableQuantity(newQuantity);
        item.setMinimumStockLevel(newMinimumStockLevel);
        item.setLastUpdatedTimestamp(timestamp);
    }

    /**
     * Adds quantity to an existing supply item.
     * Time Complexity: O(n).
     */
    public void replenishStock(String supplyId, int addQuantity, String timestamp) {
        if (addQuantity <= 0) {
            throw new IllegalArgumentException("Replenishment quantity must be greater than zero.");
        }
        SupplyItem item = searchSupply(supplyId);
        if (item == null) {
            throw new IllegalArgumentException("Supply item not found: " + supplyId);
        }
        item.setAvailableQuantity(item.getAvailableQuantity() + addQuantity);
        item.setLastUpdatedTimestamp(timestamp);
    }

    /**
     * Checks whether the requested quantity is available in stock.
     * Time Complexity: O(n).
     */
    public boolean checkAvailability(String supplyId, int requiredQuantity) {
        if (requiredQuantity <= 0) {
            return false;
        }
        SupplyItem item = searchSupply(supplyId);
        return item != null && item.getAvailableQuantity() >= requiredQuantity;
    }

    /**
     * Deducts the exact requested quantity from stock. Never allows negative stock.
     * Time Complexity: O(n).
     */
    public void deductStock(String supplyId, int quantity, String timestamp) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Deduction quantity must be positive.");
        }
        SupplyItem item = searchSupply(supplyId);
        if (item == null) {
            throw new IllegalArgumentException("Supply item not found: " + supplyId);
        }
        if (item.getAvailableQuantity() < quantity) {
            throw new IllegalStateException("Insufficient stock for " + supplyId
                    + ". Available: " + item.getAvailableQuantity() + ", Requested: " + quantity);
        }
        item.setAvailableQuantity(item.getAvailableQuantity() - quantity);
        item.setLastUpdatedTimestamp(timestamp);
    }

    /**
     * Returns all inventory items as a snapshot array of length size.
     * Time Complexity: O(n).
     */
    public SupplyItem[] displayInventory() {
        SupplyItem[] snapshot = new SupplyItem[size];
        for (int i = 0; i < size; i++) {
            snapshot[i] = items[i];
        }
        return snapshot;
    }

    /**
     * Returns all items whose availableQuantity is at or below minimumStockLevel.
     * Time Complexity: O(n).
     */
    public SupplyItem[] lowStockCheck() {
        int count = 0;
        for (int i = 0; i < size; i++) {
            if (items[i].isLowStock()) {
                count++;
            }
        }
        SupplyItem[] lowItems = new SupplyItem[count];
        int idx = 0;
        for (int i = 0; i < size; i++) {
            if (items[i].isLowStock()) {
                lowItems[idx++] = items[i];
            }
        }
        return lowItems;
    }

    public int size() {
        return size;
    }

    public int getCapacity() {
        return capacity;
    }

    public boolean isFull() {
        return size >= capacity;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            items[i] = null;
        }
        size = 0;
    }
}
