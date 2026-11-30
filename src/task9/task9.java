import java.lang.reflect.Array;

class NativeDictionary<T>
{
    public int size;
    public String [] slots;
    public T [] values;

    public NativeDictionary(int sz, Class clazz)
    {
      size = sz;
      slots = new String[size];
      values = (T[]) Array.newInstance(clazz, this.size);
    }

    public int hashFun(String key)
    {
      long hash = 0;
      for (char c : key.toCharArray()) {
          hash = (hash * 31 + c) % size;
      }

      return (int) hash;
    }

    private int locate(String key)
    {
      int start = hashFun(key);
      for (int attempt = 0; attempt < size; attempt++) {
          int index = (start + attempt) % size;
          if (slots[index] == null || slots[index].equals(key)) {
              return index;
          }
      }

      return -1;
    }

    public boolean isKey(String key)
    {
      int index = locate(key);

      return index != -1 && slots[index] != null;
    }

    public void put(String key, T value)
    {
      int index = locate(key);
      if (index == -1) {
          throw new IllegalStateException("dictionary is full");
      }

      slots[index] = key;
      values[index] = value;
    }

    public T get(String key)
    {
      int index = locate(key);

      return index == -1 ? null : values[index];
    }
}

