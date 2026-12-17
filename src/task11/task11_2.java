import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class BloomFilterTools {

    // task 11,
    // 2
    // слияние фильтров одинаковой длины (и с теми же хэш-функциями) поразрядным ИЛИ:
    // O(k), где k - число фильтров
    public static BloomFilter merge(List<BloomFilter> filters) {
        if (filters.isEmpty()) {
            throw new IllegalArgumentException("at least one filter required");
        }

        int length = filters.get(0).filter_len;
        if (filters.stream().anyMatch(filter -> filter.filter_len != length)) {
            throw new IllegalArgumentException("filters must have the same length");
        }

        BloomFilter result = new BloomFilter(length);
        result.bits = filters.stream().mapToInt(filter -> filter.bits).reduce(0, (a, b) -> a | b);

        return result;
    }
}

// task 11,
// 3
// фильтр Блюма с удалением
// add(), remove(), isValue(): O(1)
class CountingBloomFilter extends BloomFilter {

    private final int[] counters;

    public CountingBloomFilter(int f_len) {
        super(f_len);
        counters = new int[f_len];
    }

    @Override
    public void add(String str1) {
        int first = hash1(str1);
        int second = hash2(str1);

        counters[first]++;
        counters[second]++;
        setBit(first);
        setBit(second);
    }

    public boolean remove(String str1) {
        int first = hash1(str1);
        int second = hash2(str1);

        int need = first == second ? 2 : 1;
        if (counters[first] < need || counters[second] < need) {
            return false;
        }

        decrement(first);
        decrement(second);

        return true;
    }

    private void decrement(int index) {
        counters[index]--;
        if (counters[index] == 0) {
            clearBit(index);
        }
    }
}

// task 11,
// 4
// восстановление исходного множества по фильтру и списку возможных строк
// O(c * k + r * c), где c - число кандидатов, r - число выбранных строк
class BloomFilterRestorer {

    public static List<String> restore(BloomFilter filter, List<String> candidates) {
        List<String> possible = candidates.stream().filter(filter::isValue).distinct().collect(Collectors.toList());

        int[] coverage = new int[filter.filter_len];
        possible.forEach(candidate -> bitsOf(filter, candidate).forEach(bit -> coverage[bit]++));

        boolean[] covered = new boolean[filter.filter_len];
        Set<String> chosen = new LinkedHashSet<>();
        possible.stream()
                .filter(candidate -> bitsOf(filter, candidate).anyMatch(bit -> coverage[bit] == 1))
                .forEach(candidate -> take(candidate, filter, covered, chosen));

        for (int round = 0; round < possible.size(); round++) {
            Optional<String> best = possible.stream()
                    .filter(candidate -> !chosen.contains(candidate))
                    .filter(candidate -> newBits(candidate, filter, covered) > 0)
                    .max(Comparator.comparingInt(candidate -> newBits(candidate, filter, covered)));
            if (best.isEmpty()) {
                break;
            }
            take(best.get(), filter, covered, chosen);
        }

        return new ArrayList<>(chosen);
    }

    private static IntStream bitsOf(BloomFilter filter, String candidate) {
        return IntStream.of(filter.hash1(candidate), filter.hash2(candidate)).distinct();
    }

    private static void take(String candidate, BloomFilter filter, boolean[] covered, Set<String> chosen) {
        chosen.add(candidate);
        bitsOf(filter, candidate).forEach(bit -> covered[bit] = true);
    }

    private static int newBits(String candidate, BloomFilter filter, boolean[] covered) {
        return (int) bitsOf(filter, candidate).filter(bit -> !covered[bit]).count();
    }
}

//рефлексия 9.5 в моей реализации позиция ключа и его значения совпадает, поэтому в keys лежат только строки, это увеличивает количество перемещений элементов при вставке, однако позволяет упростить логику удаления, по сравнению с предложенным вариантом

