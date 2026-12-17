
public class BloomFilter {

    public int filter_len;
    final int[] bits;

    public BloomFilter(int f_len) {
        if (f_len <= 0) {
            throw new IllegalArgumentException("filter length must be positive");
        }

        filter_len = f_len;
        bits = new int[(f_len + 31) / 32];
    }

    void setBit(int index) {
        bits[index >>> 5] |= 1 << (index & 31);
    }

    void clearBit(int index) {
        bits[index >>> 5] &= ~(1 << (index & 31));
    }

    boolean getBit(int index) {
        return (bits[index >>> 5] & (1 << (index & 31))) != 0;
    }

    private int hash(String str1, int random) {
        return (int) str1.chars()
                .asLongStream()
                .reduce(0L, (result, code) -> (result * random + code) % filter_len);
    }

    public int hash1(String str1) {
        return hash(str1, 17);
    }

    public int hash2(String str1) {
        return hash(str1, 223);
    }

    public void add(String str1) {
        setBit(hash1(str1));
        setBit(hash2(str1));
    }

    public boolean isValue(String str1) {
        return getBit(hash1(str1)) && getBit(hash2(str1));
    }
}

