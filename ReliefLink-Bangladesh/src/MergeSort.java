/**
 * Custom stable Merge Sort implementation (O(n log n)) for sorting completed
 * DistributionRecord entries by affectedPopulation (ascending or descending).
 *
 * Uses recursive divide, midpoint calculation, temporary working array, and
 * stable merge ordering (left-half element wins on equal affectedPopulation).
 *
 * Does NOT use Arrays.sort(), Collections.sort(), or built-in comparators.
 */
public class MergeSort {

    /**
     * Sorts a snapshot of DistributionRecord entries from DistributionHistory
     * by affectedPopulation without mutating the linked list.
     *
     * Time Complexity: O(n log n) in best, average, and worst cases.
     * Space Complexity: O(n) for the temporary working array and snapshot.
     */
    public static DistributionRecord[] sortHistoryByPopulation(
            DistributionHistory history,
            boolean ascending) {
        if (history == null || history.isEmpty()) {
            return new DistributionRecord[0];
        }
        DistributionRecord[] records = history.toArray();
        return sortByAffectedPopulation(records, ascending);
    }

    /**
     * Returns a newly sorted array of DistributionRecord sorted by affectedPopulation.
     */
    public static DistributionRecord[] sortByAffectedPopulation(
            DistributionRecord[] input,
            boolean ascending) {
        if (input == null || input.length == 0) {
            return new DistributionRecord[0];
        }
        DistributionRecord[] result = new DistributionRecord[input.length];
        for (int i = 0; i < input.length; i++) {
            result[i] = input[i];
        }
        if (result.length > 1) {
            DistributionRecord[] temp = new DistributionRecord[result.length];
            mergeSortRecursive(result, temp, 0, result.length - 1, ascending);
        }
        return result;
    }

    private static void mergeSortRecursive(
            DistributionRecord[] arr,
            DistributionRecord[] temp,
            int left,
            int right,
            boolean ascending) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSortRecursive(arr, temp, left, mid, ascending);
        mergeSortRecursive(arr, temp, mid + 1, right, ascending);
        merge(arr, temp, left, mid, right, ascending);
    }

    private static void merge(
            DistributionRecord[] arr,
            DistributionRecord[] temp,
            int left,
            int mid,
            int right,
            boolean ascending) {
        for (int k = left; k <= right; k++) {
            temp[k] = arr[k];
        }

        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            int popLeft = temp[i].getAffectedPopulation();
            int popRight = temp[j].getAffectedPopulation();

            // Using <= / >= preserves relative order of equal-population elements (stability)
            boolean takeLeft = ascending ? (popLeft <= popRight) : (popLeft >= popRight);

            if (takeLeft) {
                arr[k++] = temp[i++];
            } else {
                arr[k++] = temp[j++];
            }
        }

        while (i <= mid) {
            arr[k++] = temp[i++];
        }
        while (j <= right) {
            arr[k++] = temp[j++];
        }
    }
}
