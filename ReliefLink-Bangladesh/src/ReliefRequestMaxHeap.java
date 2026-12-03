/**
 * Custom array-backed Binary Max-Heap for prioritizing ReliefRequest objects.
 *
 * Priority rule:
 * 1. Higher urgencyLevel comes first (5 = Critical down to 1 = Minimal).
 * 2. When urgencyLevel is equal, smaller arrivalSequence comes first (FIFO).
 *
 * Does NOT use java.util.PriorityQueue or any built-in collection classes.
 */
public class ReliefRequestMaxHeap {
    private static final int DEFAULT_CAPACITY = 16;

    private ReliefRequest[] heap;
    private int size;

    public ReliefRequestMaxHeap() {
        this(DEFAULT_CAPACITY);
    }

    public ReliefRequestMaxHeap(int initialCapacity) {
        if (initialCapacity < 1) {
            initialCapacity = DEFAULT_CAPACITY;
        }
        this.heap = new ReliefRequest[initialCapacity];
        this.size = 0;
    }

    /**
     * Inserts a relief request into the heap and restores the Max-Heap property.
     * Time Complexity: O(log n) amortized (O(n) on rare capacity resize).
     */
    public void insert(ReliefRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("ReliefRequest cannot be null.");
        }
        ensureCapacity();
        heap[size] = request;
        heapifyUp(size);
        size++;
    }

    /**
     * Returns the highest-priority request without removing it.
     * Time Complexity: O(1).
     */
    public ReliefRequest peekMax() {
        if (isEmpty()) {
            return null;
        }
        return heap[0];
    }

    /**
     * Removes and returns the highest-priority request, restoring the heap property.
     * Time Complexity: O(log n).
     */
    public ReliefRequest removeMax() {
        if (isEmpty()) {
            return null;
        }
        ReliefRequest max = heap[0];
        size--;
        if (size > 0) {
            heap[0] = heap[size];
            heap[size] = null;
            heapifyDown(0);
        } else {
            heap[0] = null;
        }
        return max;
    }

    /**
     * Restores heap property upward from index.
     * Time Complexity: O(log n).
     */
    public void heapifyUp(int index) {
        int current = index;
        while (current > 0) {
            int parent = (current - 1) / 2;
            if (hasHigherPriority(heap[current], heap[parent])) {
                swap(current, parent);
                current = parent;
            } else {
                break;
            }
        }
    }

    /**
     * Restores heap property downward from index.
     * Time Complexity: O(log n).
     */
    public void heapifyDown(int index) {
        int current = index;
        while (true) {
            int left = 2 * current + 1;
            int right = 2 * current + 2;
            int highest = current;

            if (left < size && hasHigherPriority(heap[left], heap[highest])) {
                highest = left;
            }
            if (right < size && hasHigherPriority(heap[right], heap[highest])) {
                highest = right;
            }

            if (highest != current) {
                swap(current, highest);
                current = highest;
            } else {
                break;
            }
        }
    }

    /**
     * Compares two requests: higher urgency wins; equal urgency breaks ties
     * by smaller arrivalSequence (earlier arrival first).
     */
    public static boolean hasHigherPriority(ReliefRequest a, ReliefRequest b) {
        if (a.getUrgencyLevel() != b.getUrgencyLevel()) {
            return a.getUrgencyLevel() > b.getUrgencyLevel();
        }
        return a.getArrivalSequence() < b.getArrivalSequence();
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return heap.length;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    /**
     * Returns all pending requests in true priority order (highest urgency and
     * earliest arrival first) by cloning into a temporary heap and extracting.
     * Does not mutate this heap.
     * Time Complexity: O(n log n).
     */
    public ReliefRequest[] getPriorityOrderedRequests() {
        ReliefRequestMaxHeap tempCopy = new ReliefRequestMaxHeap(size > 0 ? size : DEFAULT_CAPACITY);
        for (int i = 0; i < size; i++) {
            tempCopy.heap[i] = this.heap[i];
        }
        tempCopy.size = this.size;

        ReliefRequest[] ordered = new ReliefRequest[size];
        for (int i = 0; i < ordered.length; i++) {
            ordered[i] = tempCopy.removeMax();
        }
        return ordered;
    }

    /**
     * Returns a snapshot array of internal heap elements for linear scanning
     * or persistence.
     * Time Complexity: O(n).
     */
    public ReliefRequest[] toArray() {
        ReliefRequest[] snapshot = new ReliefRequest[size];
        for (int i = 0; i < size; i++) {
            snapshot[i] = heap[i];
        }
        return snapshot;
    }

    private void ensureCapacity() {
        if (size < heap.length) {
            return;
        }
        int newCapacity = heap.length * 2;
        ReliefRequest[] expanded = new ReliefRequest[newCapacity];
        for (int i = 0; i < size; i++) {
            expanded[i] = heap[i];
        }
        heap = expanded;
    }

    private void swap(int i, int j) {
        ReliefRequest temp = heap[i];
        heap[i] = heap[j];
        heap[j] = temp;
    }
}
