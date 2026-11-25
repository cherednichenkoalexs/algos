import java.security.SecureRandom;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

// task 8,
// 3
// динамическая хэш-таблица
// put() амортизированно O(1), одно перераспределение O(n)
class DynamicHashTable extends HashTable {

    private static final double MAX_LOAD = 0.7;
    private int count;

    public DynamicHashTable(int sz, int stp) {
        super(sz, stp);
        count = 0;
    }

    public int count() {
        return count;
    }

    public int put(String value) {
        if (this.count + 1 > this.size * MAX_LOAD) {
            this.grow();
        }

        int index = super.put(value);

        if (index == -1) {
            this.grow();
            index = super.put(value);
        }

        if (index != -1) {
            this.count++;
        }

        return index;
    }

    private void grow() {
        String[] old = this.slots;
        this.size = nextPrime(Math.max(this.size * 2, this.step + 1));
        this.slots = new String[this.size];

        Arrays.stream(old).filter(Objects::nonNull).forEach(super::put);
    }

    private static int nextPrime(int from) {
        return IntStream.iterate(from, n -> n + 1).filter(DynamicHashTable::isPrime).findFirst().getAsInt();
    }

    private static boolean isPrime(int n) {
        return n > 1 && IntStream.rangeClosed(2, (int) Math.sqrt(n)).noneMatch(divisor -> n % divisor == 0);
    }
}

// task 8,
// 4
// несколько хэш-функций: сначала проверяются слоты от каждой функции, и только потом цепочка с шагом
// put() и find() в среднем быстрее при высокой заполненности
class MultiHashTable extends HashTable {
    private static final int[] BASES = {31, 37, 41, 43, 47, 53, 59, 61};
    private final int hashCount;

    public MultiHashTable(int sz, int stp, int hashCount) {
        super(sz, stp);

        if (hashCount < 1 || hashCount > BASES.length) {
            throw new IllegalArgumentException("hashCount must be in 1.." + BASES.length);
        }
        this.hashCount = hashCount;
    }

    public int hashFun(String value) {
        return this.hashFun(value, 0);
    }

    public int hashFun(String value, int which) {
        long hash = 0;
        for (char c : value.toCharArray()) {
            hash = (hash * BASES[which] + c) % this.size;
        }

        return (int) hash;
    }

    public int candidateSlot(String value, int attempt) {
        return this.slotAt(value, this.hashFun(value, 0), attempt);
    }

    private int slotAt(String value, int firstSlot, int attempt) {
        if (attempt == 0) {
            return firstSlot;
        }
        if (attempt < this.hashCount) {
            return this.hashFun(value, attempt);
        }

        return (int) ((firstSlot + (long) (attempt - this.hashCount + 1) * this.step) % this.size);
    }

    public int seekSlot(String value) {
        int first = this.hashFun(value, 0);
        int attempts = this.size + this.hashCount - 1;

        for (int attempt = 0; attempt < attempts; attempt++) {
            int index = this.slotAt(value, first, attempt);
            if (this.slots[index] == null) {
                return index;
            }
        }

        return -1;
    }

    public int find(String value) {
        int first = this.hashFun(value, 0);
        int attempts = this.size + this.hashCount - 1;

        for (int attempt = 0; attempt < attempts; attempt++) {
            int index = this.slotAt(value, first, attempt);
            if (this.slots[index] == null) {
                return -1;
            }
            if (this.slots[index].equals(value)) {
                return index;
            }
        }

        return -1;
    }
}

// task 8,
// 5
// защита от атаки: хэш с солью.
class SaltedHashTable extends HashTable {

    private static final long PRIME = 2147483647L;
    private final long salt;

    public SaltedHashTable(int sz, int stp) {
        this(sz, stp, new SecureRandom().nextLong());
    }

    // seed нужен для воспроизводимых тестов
    SaltedHashTable(int sz, int stp, long seed) {
        super(sz, stp);
        this.salt = 2 + Math.floorMod(seed, PRIME - 2);
    }

    public int hashFun(String value) {
        long hash = 0;
        for (char c : value.toCharArray()) {
            hash = (hash * this.salt + c) % PRIME;
        }

        return (int) (hash % this.size);
    }
}

//рефлексия 6.4 реализация совпадает
//рефлексия 6.5 реализация совпадает
//рефлексия 6.6 реализвоал через динамический массив

