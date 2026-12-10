
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class PowerSetExtended extends PowerSet {

    // task 10,
    // 4
    // декартово произведение множеств
    // O(n * m)
    public PowerSet deacrtProduct(PowerSet set2) {
        PowerSet result = new PowerSet();
        List<String> seconds = set2.elements();
        for (String first : this.elements()) {
            for (String second : seconds) {
                result.put(Pairs.of(first, second));
            }
        }

        return result;
    }

    // task 10,
    // 5
    // пересечение любого числа множеств
    // O(k * n), где k - число множеств, n - размер самого маленького
    public static PowerSet intersectionOf(List<PowerSet> sets) {
        if (sets.isEmpty()) {
            throw new IllegalArgumentException("at least one set required");
        }

        PowerSet smallest = sets.get(0);
        for (PowerSet set : sets) {
            if (set.size() < smallest.size()) {
                smallest = set;
            }
        }

        PowerSet result = new PowerSet();
        for (String value : smallest.elements()) {
            if (isInAll(sets, value)) {
                result.put(value);
            }
        }

        return result;
    }

    private static boolean isInAll(List<PowerSet> sets, String value) {
        for (PowerSet set : sets) {
            if (!set.get(value)) {
                return false;
            }
        }

        return true;
    }
}

class Pairs {

    public static String of(String first, String second) {
        return first.length() + ":" + first + second;
    }

    public static String first(String pair) {
        int colon = pair.indexOf(':');
        int length = Integer.parseInt(pair.substring(0, colon));

        return pair.substring(colon + 1, colon + 1 + length);
    }

    public static String second(String pair) {
        int colon = pair.indexOf(':');
        int length = Integer.parseInt(pair.substring(0, colon));

        return pair.substring(colon + 1 + length);
    }
}

record Frequency(String value, int count) {

}

// task 10,
// 6
// мульти-множество
// add(), remove(), count(): O(1) в среднем; frequencies(): O(d log d), где d - число разных элементов
class Bag {

    private static final int CAPACITY = 20000;

    private static class Cell {

        final String value;
        int count;

        Cell(String value) {
            this.value = value;
        }
    }

    private final List<Cell>[] buckets;
    private int total;
    private int distinct;

    public Bag() {
        this.buckets = new List[CAPACITY];
    }

    private int slotOf(String value) {
        long hash = 0;
        for (char c : value.toCharArray()) {
            hash = (hash * 31 + c) % CAPACITY;
        }

        return (int) hash;
    }

    private Cell get(String value) {
        List<Cell> bucket = this.buckets[this.slotOf(value)];
        if (bucket == null) {
            return null;
        }

        for (Cell cell : bucket) {
            if (cell.value.equals(value)) {
                return cell;
            }
        }

        return null;
    }

    private void put(String value) {
        if (value == null) {
            return;
        }

        int slot = this.slotOf(value);
        if (this.buckets[slot] == null) {
            this.buckets[slot] = new ArrayList<Cell>();
        }

        Cell cell = this.get(value);
        if (cell == null) {
            cell = new Cell(value);
            this.buckets[slot].add(cell);
            this.distinct++;
        }

        cell.count++;
        this.total++;
    }

    public boolean remove(String value) {
        Cell cell = value == null ? null : this.get(value);
        if (cell == null) {
            return false;
        }

        cell.count--;
        this.total--;

        if (cell.count == 0) {
            this.buckets[this.slotOf(value)].remove(cell);
            this.distinct--;
        }

        return true;
    }

    public int count(String value) {
        Cell cell = value == null ? null : this.get(value);

        return cell == null ? 0 : cell.count;
    }

    public int size() {
        return this.total;
    }

    public int distinctCount() {
        return this.distinct;
    }

    public List<Frequency> frequencies() {
        List<Frequency> result = new ArrayList<>();
        for (List<Cell> bucket : this.buckets) {
            if (bucket == null) {
                continue;
            }
            for (Cell cell : bucket) {
                result.add(new Frequency(cell.value, cell.count));
            }
        }

        result.sort(Comparator.comparing(Frequency::value));

        return result;
    }
}

//рефлексия 8.3 реализация совпадает, только порого в 0.7 вместо 0.8
//рефлексия 8.5 соль у меня каждый раз берётся случайная и подмешивается в хеш, мне сложно оценить чем предложенный метод может быть лучше или хуже

