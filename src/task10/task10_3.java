
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTimeout;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PowerSetTest {

    private PowerSet empty;

    @BeforeEach
    void setUp() {
        empty = new PowerSet();
    }

    private static PowerSet setOf(String... values) {
        PowerSet set = new PowerSet();
        for (String value : values) {
            set.put(value);
        }
        return set;
    }

    private static void assertContainsExactly(PowerSet set, String... expected) {
        assertEquals(expected.length, set.size());
        for (String value : expected) {
            assertTrue(set.get(value), value);
        }
    }

    @Test
    void putAddsMissingElement() {
        empty.put("a");
        assertEquals(1, empty.size());
        assertTrue(empty.get("a"));
    }

    @Test
    void putDoesNotAddExistingElement() {
        empty.put("a");
        empty.put("a");
        assertEquals(1, empty.size());
    }

    @Test
    void removeDeletesExistingElement() {
        PowerSet set = setOf("a", "b");
        assertTrue(set.remove("a"));
        assertEquals(1, set.size());
        assertFalse(set.get("a"));
        assertTrue(set.get("b"));
    }

    @Test
    void removeMissingElementReturnsFalse() {
        PowerSet set = setOf("a");
        assertFalse(set.remove("b"));
        assertFalse(empty.remove("a"));
        assertEquals(1, set.size());
    }

    @Test
    void intersectionOfOverlappingSets() {
        PowerSet result = setOf("a", "b", "c").intersection(setOf("b", "c", "d"));
        assertContainsExactly(result, "b", "c");
    }

    @Test
    void intersectionOfDisjointSetsIsEmpty() {
        assertEquals(0, setOf("a", "b").intersection(setOf("c", "d")).size());
        assertEquals(0, setOf("a").intersection(empty).size());
        assertEquals(0, empty.intersection(setOf("a")).size());
    }

    @Test
    void unionOfTwoNonEmptySets() {
        PowerSet result = setOf("a", "b").union(setOf("b", "c"));
        assertContainsExactly(result, "a", "b", "c");
    }

    @Test
    void differenceKeepsOnlyElementsOfTheFirstSet() {
        PowerSet result = setOf("a", "b", "c").difference(setOf("b", "d"));
        assertContainsExactly(result, "a", "c");
    }

    @Test
    void differenceCanBeEmpty() {
        assertEquals(0, setOf("a", "b").difference(setOf("a", "b", "c")).size());
        assertEquals(0, setOf("a").difference(setOf("a")).size());
        assertEquals(0, empty.difference(setOf("a")).size());
    }

    @Test
    void isSubsetWhenAllElementsOfParameterAreInCurrentSet() {
        assertTrue(setOf("a", "b", "c").isSubset(setOf("a", "c")));
    }

    @Test
    void isNotSubsetWhenCurrentSetIsInsideParameter() {
        assertFalse(setOf("a", "c").isSubset(setOf("a", "b", "c")));
    }

    @Test
    void emptySetIsSubsetOfAnySet() {
        assertTrue(setOf("a").isSubset(empty));
        assertTrue(empty.isSubset(new PowerSet()));
    }

    @Test
    void equalSetsRegardlessOfOrder() {
        assertTrue(setOf("a", "b", "c").equals(setOf("c", "a", "b")));
        assertEquals(setOf("a", "b"), setOf("b", "a"));
        assertEquals(setOf("a", "b").hashCode(), setOf("b", "a").hashCode());
    }

    @Test
    void differentSizesAreNotEqual() {
        assertFalse(setOf("a", "b").equals(setOf("a")));
        assertFalse(setOf("a").equals(setOf("a", "b")));
    }

    @Test
    void sameSizeDifferentElementsAreNotEqual() {
        assertFalse(setOf("a", "b").equals(setOf("a", "c")));
        assertNotEquals(setOf("a", "b"), setOf("a", "c"));
    }

    private static PowerSet range(int from, int to) {
        PowerSet set = new PowerSet();
        for (int i = from; i < to; i++) {
            set.put("element" + i);
        }
        return set;
    }

    @Test
    void operationsOnLargeSetsAreFast() {
        assertTimeout(Duration.ofSeconds(2), () -> {
            PowerSet first = range(0, 30000);
            PowerSet second = range(15000, 45000);

            assertEquals(15000, first.intersection(second).size());
            assertEquals(45000, first.union(second).size());
            assertEquals(15000, first.difference(second).size());
            assertFalse(first.isSubset(second));
            assertTrue(first.isSubset(range(1000, 2000)));
            assertTrue(first.equals(range(0, 30000)));
        });
    }

    @Test
    void putAndRemoveManyElementsAreFast() {
        assertTimeout(Duration.ofSeconds(2), () -> {
            PowerSet set = range(0, 50000);
            assertEquals(50000, set.size());
            for (int i = 0; i < 50000; i++) {
                set.remove("element" + i);
            }
            assertEquals(0, set.size());
        });
    }
}

