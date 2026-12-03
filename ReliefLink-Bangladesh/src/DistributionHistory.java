/**
 * Custom Singly Linked List maintaining successfully completed DistributionRecord
 * entries in chronological insertion order.
 *
 * Uses explicit head and tail pointers so append() runs in O(1) time.
 * Does NOT use java.util.LinkedList or any built-in collection classes.
 */
public class DistributionHistory {

    /**
     * Node of the singly linked list.
     */
    public static class Node {
        public DistributionRecord data;
        public Node next;

        public Node(DistributionRecord data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public DistributionHistory() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Appends a completed distribution record to the tail of the list.
     * Time Complexity: O(1).
     */
    public void append(DistributionRecord record) {
        if (record == null) {
            throw new IllegalArgumentException("DistributionRecord cannot be null.");
        }
        Node newNode = new Node(record);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        size++;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public Node getHead() {
        return head;
    }

    public Node getTail() {
        return tail;
    }

    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Traverses the linked list from head to tail and creates a snapshot array
     * for display, searching, or Merge Sort input.
     * Time Complexity: O(n).
     */
    public DistributionRecord[] toArray() {
        DistributionRecord[] records = new DistributionRecord[size];
        Node current = head;
        int index = 0;
        while (current != null) {
            records[index++] = current.data;
            current = current.next;
        }
        return records;
    }

    /**
     * Alias for toArray() representing full chronological history traversal.
     * Time Complexity: O(n).
     */
    public DistributionRecord[] displayHistory() {
        return toArray();
    }
}
