import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NativeDictionaryTest {

    private NativeDictionary<Integer> dictionary;

    @BeforeEach
    void setUp() {
        dictionary = new NativeDictionary<>(17, Integer.class);
    }

    private static List<String> collidingKeys(NativeDictionary<Integer> dictionary, int count) {
        List<String> result = new ArrayList<>();
        int slot = dictionary.hashFun("key0");
        for (int i = 0; i < 100000 && result.size() < count; i++) {
            String candidate = "key" + i;
            if (dictionary.hashFun(candidate) == slot) {
                result.add(candidate);
            }
        }
        assertEquals(count, result.size());
        return result;
    }

    private static long usedSlots(NativeDictionary<Integer> dictionary) {
        return Arrays.stream(dictionary.slots).filter(Objects::nonNull).count();
    }

    @Test
    void hashFunReturnsIndexInsideTable() {
        // "polygenelubricants".hashCode() равен Integer.MIN_VALUE
        for (String key : new String[]{"", "a", "hello", "polygenelubricants", "x".repeat(1000), "日本語"}) {
            int index = dictionary.hashFun(key);
            assertTrue(index >= 0 && index < 17, key);
        }
    }

    @Test
    void putNewKeyStoresValue() {
        dictionary.put("apple", 5);
        assertEquals(1, usedSlots(dictionary));
        assertEquals(5, dictionary.get("apple"));
    }

    @Test
    void putExistingKeyOverwritesValue() {
        dictionary.put("apple", 5);
        dictionary.put("apple", 7);
        assertEquals(7, dictionary.get("apple"));
        assertEquals(1, usedSlots(dictionary));
    }

    @Test
    void putStoresKeyAndValueInTheSameSlot() {
        dictionary.put("apple", 5);
        int index = dictionary.hashFun("apple");
        assertEquals("apple", dictionary.slots[index]);
        assertEquals(5, dictionary.values[index]);
    }

    @Test
    void putSeveralKeys() {
        for (int i = 0; i < 10; i++) {
            dictionary.put("key" + i, i * 10);
        }
        for (int i = 0; i < 10; i++) {
            assertEquals(i * 10, dictionary.get("key" + i));
        }
    }

    @Test
    void putKeepsValuesApartAfterCollision() {
        List<String> same = collidingKeys(dictionary, 3);
        dictionary.put(same.get(0), 1);
        dictionary.put(same.get(1), 2);
        dictionary.put(same.get(2), 3);
        assertEquals(1, dictionary.get(same.get(0)));
        assertEquals(2, dictionary.get(same.get(1)));
        assertEquals(3, dictionary.get(same.get(2)));
        assertEquals(3, usedSlots(dictionary));
    }

    @Test
    void isKeyFindsPresentKeyAndNotAbsentOne() {
        dictionary.put("apple", 5);
        assertTrue(dictionary.isKey("apple"));
        assertFalse(dictionary.isKey("banana"));
    }

    @Test
    void isKeyInEmptyDictionaryIsFalse() {
        assertFalse(dictionary.isKey("apple"));
    }

    @Test
    void getReturnsValueOfExistingKey() {
        dictionary.put("apple", 5);
        dictionary.put("banana", 6);
        assertEquals(5, dictionary.get("apple"));
        assertEquals(6, dictionary.get("banana"));
    }

    @Test
    void getMissingKeyReturnsNull() {
        dictionary.put("apple", 5);
        assertNull(dictionary.get("banana"));
    }
}

