public class HashTable
  {
    public int size;
    public int step;
    public String [] slots; 

    public HashTable(int sz, int stp)
    {
      size = sz;
      step = stp;
      slots = new String[size];
      for(int i=0; i<size; i++) slots[i] = null;
    }

    public int hashFun(String value)
    {    
         long hash = 0;
         for (char c : value.toCharArray()) {
             hash = (hash * 31 + c) % size;
         }

         return (int) hash;
    }

    public int seekSlot(String value)
    {
         int start = hashFun(value);
         for (int attempt = 0; attempt < size; attempt++) {
             int index = (start + attempt * step) % size;
             if (slots[index] == null) {
                 return index;
             }
         }

         return -1;
    }

     public int put(String value)
     {
         int index = seekSlot(value);
         if (index != -1) {
             slots[index] = value;
         }

         return index;
     }

     public int find(String value)
     {
         int start = hashFun(value);
         for (int attempt = 0; attempt < size; attempt++) {
             int index = (start + attempt * step) % size;
             if (slots[index] == null) {
                 return -1;
             }
             if (slots[index].equals(value)) {
                 return index;
             }
         }

         return -1;
     }
  }

  