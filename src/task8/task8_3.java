import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HashTableTest {

    private HashTable table;

    @BeforeEach
    void setUp() {
        table = new HashTable(17, 3);
    }

    private static List<String> valuesInSlot(HashTable table, int slot, int count) {
        List<String> result = new ArrayList<>();
        for (int i = 0; i < 100000 && result.size() < count; i++) {
            String candidate = "key" + i;
            if (table.hashFun(candidate) == slot) {
                result.add(candidate);
            }
        }
        assertEquals(count, result.size());
        return result;
    }

    private static List<String> collidingValues(HashTable table, int count) {
        return valuesInSlot(table, table.hashFun("key0"), count);
    }

    private static void fill(HashTable table) {
        for (int i = 0; i < table.size; i++) {
            assertNotEquals(-1, table.put("fill" + i));
        }
    }


    @Test
    void hashFunReturnsIndexInsideTable() {
        String[] values = {"", "a", "hello", "polygenelubricants", "x".repeat(1000), "日本語"};
        for (int size : new int[]{17, 19}) {
            HashTable sized = new HashTable(size, 3);
            for (String value : values) {
                int index = sized.hashFun(value);
                assertTrue(index >= 0 && index < size, value);
            }
        }
    }

    @Test
    void hashFunGivesSameIndexForEqualValues() {
        assertEquals(table.hashFun("apple"), table.hashFun("apple"));
        assertEquals(table.hashFun("apple"), table.hashFun(new String("apple")));
    }

    @Test
    void hashFunSpreadsValuesAcrossSlots() {
        Set<Integer> used = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            used.add(table.hashFun("value" + i));
        }
        assertTrue(used.size() > 8);
    }


    @Test
    void seekSlotInEmptyTableReturnsHashSlot() {
        assertEquals(table.hashFun("apple"), table.seekSlot("apple"));
    }

    @Test
    void seekSlotSkipsOccupiedSlotByStep() {
        List<String> same = collidingValues(table, 2);
        table.put(same.get(0));
        int slot = table.hashFun(same.get(0));
        assertEquals((slot + 3) % 17, table.seekSlot(same.get(1)));
    }

    @Test
    void seekSlotReturnsMinusOneWhenTableIsFull() {
        fill(table);
        assertEquals(-1, table.seekSlot("another"));
    }

    @Test
    void putStoresValueInReturnedSlot() {
        int index = table.put("apple");
        assertEquals("apple", table.slots[index]);
    }

    @Test
    void putUsesHashSlotWhenItIsFree() {
        assertEquals(table.hashFun("apple"), table.put("apple"));
    }

    @Test
    void putMovesCollidingValuesByStep() {
        List<String> same = collidingValues(table, 3);
        int slot = table.hashFun(same.get(0));
        assertEquals(slot, table.put(same.get(0)));
        assertEquals((slot + 3) % 17, table.put(same.get(1)));
        assertEquals((slot + 6) % 17, table.put(same.get(2)));
    }

    @Test
    void putWrapsAroundTheEndOfTheArray() {
        List<String> same = valuesInSlot(table, 16, 2);
        assertEquals(16, table.put(same.get(0)));
        assertEquals((16 + 3) % 17, table.put(same.get(1)));
    }

    @Test
    void putFillsTheWholeTable() {
        fill(table);
        Set<String> stored = new HashSet<>();
        for (String slot : table.slots) {
            assertNotNull(slot);
            stored.add(slot);
        }
        assertEquals(17, stored.size());
    }

    @Test
    void putReturnsMinusOneWhenTableIsFull() {
        fill(table);
        String[] before = table.slots.clone();
        assertEquals(-1, table.put("another"));
        assertArrayEquals(before, table.slots);
    }

    @Test
    void putReturnsMinusOneWhenNoFreeSlotIsReachable() {
        HashTable small = new HashTable(6, 3);
        List<String> same = collidingValues(small, 3);
        assertNotEquals(-1, small.put(same.get(0)));
        assertNotEquals(-1, small.put(same.get(1)));
        assertEquals(-1, small.put(same.get(2)));
    }

    @Test
    void findReturnsSlotOfStoredValue() {
        int index = table.put("apple");
        assertEquals(index, table.find("apple"));
    }

    @Test
    void findInEmptyTableReturnsMinusOne() {
        assertEquals(-1, table.find("apple"));
    }

    @Test
    void findMissingValueReturnsMinusOne() {
        table.put("apple");
        assertEquals(-1, table.find("banana"));
    }

    @Test
    void findLocatesCollidingValues() {
        List<String> same = collidingValues(table, 3);
        for (String value : same) {
            assertEquals(table.put(value), table.find(value));
        }
    }

    @Test
    void findLocatesValueAfterWrapAround() {
        List<String> same = valuesInSlot(table, 16, 2);
        table.put(same.get(0));
        int index = table.put(same.get(1));
        assertEquals(index, table.find(same.get(1)));
    }

    @Test
    void findInFullTableTerminates() {
        fill(table);
        assertEquals("fill5", table.slots[table.find("fill5")]);
        assertTimeoutPreemptively(Duration.ofSeconds(2), () -> assertEquals(-1, table.find("absent")));
    }
}

