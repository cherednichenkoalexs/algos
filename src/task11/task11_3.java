
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class BloomFilterTest {

    private static final String[] TEST_STRINGS = {
        "0123456789", "1234567890", "2345678901", "3456789012", "4567890123",
        "5678901234", "6789012345", "7890123456", "8901234567", "9012345678"
    };

    private BloomFilter filter;

    @BeforeEach
    void setUp() {
        filter = new BloomFilter(32);
    }

    private static int setBitsCount(BloomFilter filter) {
        return (int) IntStream.range(0, filter.filter_len).filter(filter::getBit).count();
    }

    private static void addAll(BloomFilter filter, String prefix, int count) {
        IntStream.range(0, count).forEach(i -> filter.add(prefix + i));
    }

    private static int countFound(BloomFilter filter, String prefix, int count) {
        return (int) IntStream.range(0, count).filter(i -> filter.isValue(prefix + i)).count();
    }

    @Test
    void hashIsTheSameForEqualStrings() {
        assertEquals(filter.hash1("apple"), filter.hash1(new String("apple")));
        assertEquals(filter.hash2("apple"), filter.hash2(new String("apple")));
    }

    @Test
    void settingABitTwiceChangesNothing() {
        filter.setBit(5);
        filter.setBit(5);
        assertEquals(1, setBitsCount(filter));
        filter.clearBit(5);
        filter.clearBit(5);
        assertEquals(0, setBitsCount(filter));
    }

    @Test
    void addedStringIsFound() {
        filter.add("apple");
        assertTrue(filter.isValue("apple"));
    }

    @Test
    void addingTheSameStringTwiceChangesNothing() {
        filter.add("apple");
        int before = filter.bits;
        filter.add("apple");
        assertEquals(before, filter.bits);
    }
}

