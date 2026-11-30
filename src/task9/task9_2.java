import java.util.ArrayList;

// task 9,
// 5
// словарь на упорядоченном по ключу списке (динамический массив): к середине можно перейти за O(1),
// put(): O(log n) на поиск места + O(n); перезапись существующего ключа O(log n)
// delete(): O(log n) на поиск + O(n) на сдвиг, итого O(n)
class OrderedDictionary<T> {

    private final ArrayList<String> keys = new ArrayList<>();
    private final ArrayList<T> values = new ArrayList<>();

    private int position(String key, int low, int high) {
        if (low >= high) {
            return low;
        }

        int middle = (low + high) >>> 1;

        return this.keys.get(middle).compareTo(key) < 0
                ? this.position(key, middle + 1, high)
                : this.position(key, low, middle);
    }

    private int indexOf(String key) {
        int index = this.position(key, 0, this.keys.size());

        return index < this.keys.size() && this.keys.get(index).equals(key) ? index : -1;
    }

    public int size() {
        return this.keys.size();
    }

    public boolean isKey(String key) {
        return this.indexOf(key) != -1;
    }

    public T get(String key) {
        int index = this.indexOf(key);

        return index == -1 ? null : this.values.get(index);
    }

    public void put(String key, T value) {
        int index = this.position(key, 0, this.keys.size());

        if (index < this.keys.size() && this.keys.get(index).equals(key)) {
            this.values.set(index, value);
            return;
        }

        this.keys.add(index, key);
        this.values.add(index, value);
    }

    public boolean delete(String key) {
        int index = this.indexOf(key);

        if (index == -1) {
            return false;
        }

        this.keys.remove(index);
        this.values.remove(index);

        return true;
    }
}

// task 9,
// 6
// словарь с ключами - битовыми строками фиксированной длины (до 64 бит, ключ хранится в long).
// put(), get(), isKey(), delete(): O(bits) - зависит от длины ключа, но не от числа элементов и не от коллизий
class BitKeyDictionary<T> {

    private static class Node<V> {
        @SuppressWarnings("unchecked")
        final Node<V>[] children = new Node[2];
        V value;
        boolean hasValue;

        boolean isEmpty() {
            return !this.hasValue && this.children[0] == null && this.children[1] == null;
        }
    }

    private final int bits;
    private final Node<T> root = new Node<>();
    private int count;

    public BitKeyDictionary(int bits) {
        if (bits < 1 || bits > 64) {
            throw new IllegalArgumentException("bits must be in 1..64");
        }
        this.bits = bits;
    }

    public long keyOf(String bitString) {
        if (bitString.length() != this.bits) {
            throw new IllegalArgumentException("key must have exactly " + this.bits + " bits");
        }

        return Long.parseUnsignedLong(bitString, 2);
    }

    public int size() {
        return this.count;
    }

    private static int bitAt(long key, int position) {
        return (int) ((key >>> position) & 1L);
    }

    private boolean fits(long key) {
        return this.bits == 64 || (key >>> this.bits) == 0;
    }

    private Node<T> nodeOf(long key) {
        Node<T> node = this.root;
        for (int position = this.bits - 1; position >= 0 && node != null; position--) {
            node = node.children[bitAt(key, position)];
        }

        return node;
    }

    public void put(long key, T value) {
        if (!this.fits(key)) {
            throw new IllegalArgumentException("key does not fit into " + this.bits + " bits");
        }

        Node<T> node = this.root;
        for (int position = this.bits - 1; position >= 0; position--) {
            int bit = bitAt(key, position);
            if (node.children[bit] == null) {
                node.children[bit] = new Node<>();
            }
            node = node.children[bit];
        }

        if (!node.hasValue) {
            this.count++;
        }
        node.value = value;
        node.hasValue = true;
    }

    public boolean isKey(long key) {
        Node<T> node = this.fits(key) ? this.nodeOf(key) : null;

        return node != null && node.hasValue;
    }

    public T get(long key) {
        Node<T> node = this.fits(key) ? this.nodeOf(key) : null;

        return node == null ? null : node.value;
    }

    public boolean delete(long key) {
        if (!this.fits(key)) {
            return false;
        }

        @SuppressWarnings("unchecked")
        Node<T>[] path = new Node[this.bits + 1];
        path[0] = this.root;
        for (int depth = 0; depth < this.bits && path[depth] != null; depth++) {
            path[depth + 1] = path[depth].children[bitAt(key, this.bits - 1 - depth)];
        }

        Node<T> leaf = path[this.bits];
        if (leaf == null || !leaf.hasValue) {
            return false;
        }

        leaf.value = null;
        leaf.hasValue = false;
        this.count--;

        for (int depth = this.bits; depth > 0 && path[depth].isEmpty(); depth--) {
            path[depth - 1].children[bitAt(key, this.bits - depth)] = null;
        }

        return true;
    }
}

//рефлексия 7.9 совпадает
//рефлексия 7.10 выходить сразу по длине списка не подумал, только по пустому подсписку, предложенный алгоритм разумнее моего
//рефлексия 7.11 реализация в целом совпадает, классическая задача
//рефлексия 7.12 реализовал не через двоичный поиск, а через проверку значений индексов 2^n, чтобы найти ближайший с нижней стороны индекс и от него уже искать нужный элемент 

