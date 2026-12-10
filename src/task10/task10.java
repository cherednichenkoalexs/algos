
import java.util.ArrayList;
import java.util.List;

public class PowerSet {

    private static final int CAPACITY = 20000;

    private final List<String>[] buckets;
    private int count;

    @SuppressWarnings("unchecked")
    public PowerSet() {
        buckets = new List[CAPACITY];
        count = 0;
    }

    private int slotOf(String value) {
        long hash = 0;
        for (char c : value.toCharArray()) {
            hash = (hash * 31 + c) % CAPACITY;
        }

        return (int) hash;
    }

    List<String> elements() {
        List<String> result = new ArrayList<String>(count);
        for (List<String> bucket : buckets) {
            if (bucket == null) {
                continue;
            }
            result.addAll(bucket);
        }

        return result;
    }

    public int size() {
        return count;
    }

    public void put(String value) {
        if (value == null) {
            return;
        }

        if (get(value)) {
            return;
        }

        int slot = slotOf(value);
        if (buckets[slot] == null) {
            buckets[slot] = new ArrayList<String>();
        }

        buckets[slot].add(value);
        count++;
    }

    public boolean get(String value) {
        if (value == null) {
            return false;
        }

        List<String> bucket = buckets[slotOf(value)];

        return bucket != null && bucket.contains(value);
    }

    public boolean remove(String value) {
        if (value == null) {
            return false;
        }

        List<String> bucket = buckets[slotOf(value)];
        boolean removed = bucket != null && bucket.remove(value);
        if (removed) {
            count--;
        }

        return removed;
    }

    public PowerSet intersection(PowerSet set2) {
        PowerSet result = new PowerSet();
        for (String value : elements()) {
            if (set2.get(value)) {
                result.put(value);
            }
        }

        return result;
    }

    public PowerSet union(PowerSet set2) {
        PowerSet result = new PowerSet();
        for (String value : elements()) {
            result.put(value);
        }
        for (String value : set2.elements()) {
            result.put(value);
        }

        return result;
    }

    public PowerSet difference(PowerSet set2) {
        PowerSet result = new PowerSet();
        for (String value : elements()) {
            if (!set2.get(value)) {
                result.put(value);
            }
        }

        return result;
    }

    public boolean isSubset(PowerSet set2) {
        for (String value : set2.elements()) {
            if (!get(value)) {
                return false;
            }
        }

        return true;
    }

    public boolean equals(PowerSet set2) {

        return set2 != null && size() == set2.size() && isSubset(set2);
    }
}

