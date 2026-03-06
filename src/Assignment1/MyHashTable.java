package Assignment1;

import java.util.ArrayList;
import java.util.List;

public class MyHashTable<K, V> {


    private static class Entry<K, V> {
        K key;
        V value;
        boolean isActive; // To check availability of slot

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
            this.isActive = true;
        }
    }

    private long collisionCount = 0; //long because collision count might exceed integer limit
    private Entry<K, V>[] table;
    private int size;
    private int capacity;
    private double loadFactor;

    private boolean useSSF; // Simple Summation Function flag
    private boolean useDH;  // Double Hashing flag

    @SuppressWarnings("unchecked")
    public MyHashTable(int initialCapacity, double loadFactor, boolean useSSF, boolean useDH) {
        this.capacity = nextPrime(initialCapacity);
        this.table = new Entry[this.capacity];
        this.size = 0;
        this.loadFactor = loadFactor;
        this.useSSF = useSSF;
        this.useDH = useDH;
    }


    public void put(K key, V value) {

        if ((double) size / capacity >= loadFactor) {
            resize();
        }
        int index = findPos(key);
        if (table[index] == null) {
            table[index] = new Entry<>(key, value);
            size++;
        } else {

            table[index].value = value;
            table[index].isActive = true;
        }
    }


    public V get(K key) {
        int index = findPos(key);
        if (table[index] != null && table[index].isActive) {
            return table[index].value;
        }
        return null;
    }


    public List<K> getKeys() {
        List<K> keys = new ArrayList<>();
        for (Entry<K, V> e : table) {
            if (e != null && e.isActive) {
                keys.add(e.key);
            }
        }
        return keys;
    }

    // Find position for the key to handle collisions
    private int findPos(K key) {
        int offset = 0;
        int h1 = hash1(key);
        int h2 = 0;
        if (useDH) h2 = hash2(key); // Calculate second hash if Double Hashing is active

        int currentPos = h1;

        // Loop until empty spot or the key is found
        while (table[currentPos] != null && !table[currentPos].key.equals(key)) {
            collisionCount++;
            offset++;
            if (useDH) {
                // Double Hashing
                currentPos = (h1 + (offset * h2)) % capacity;
            } else {
                // Linear Probing
                currentPos = (currentPos + 1) % capacity;
            }
            if (currentPos < 0) currentPos += capacity;
        }
        return currentPos;
    }

    // Primary Hash Function
    private int hash1(K key) {
        String s = key.toString();
        int hashVal = useSSF ? simpleSummationFunction(s) : polynomialAccumulationFunction(s);
        hashVal %= capacity;
        if (hashVal < 0) hashVal += capacity;
        return hashVal;
    }

    // Secondary Hash Function for Double Hashing
    private int hash2(K key) {
        String s = key.toString();
        int k = useSSF ? simpleSummationFunction(s) : polynomialAccumulationFunction(s);
        int q = prevPrime(capacity);
        int d_k = q - (k % q);
        if (d_k == 0) d_k = 1;
        return d_k;
    }

    // Simple Summation Function
    private int simpleSummationFunction(String s) {
        int sum = 0;
        for (int i = 0; i < s.length(); i++) {
            sum += s.charAt(i);
        }
        // Multiply by a prime number to reduce collisions
        sum = sum * 113;

        return sum;
    }

    // Polynomial Accumulation Function
    private int polynomialAccumulationFunction(String s) {
        int z = 33; // Constant z
        int h = 0;
        for (int i = 0; i < s.length(); i++) {
            h = (h * z + s.charAt(i)) % capacity;
        }
        return h;
    }

    // Resize the table when load factor is reached
    @SuppressWarnings("unchecked")
    private void resize() {
        // Keep old collision
        long oldCollisionCount = this.collisionCount;

        Entry<K, V>[] oldTable = table;
        this.capacity = nextPrime(capacity * 2); // Double the capacity and find next prime
        this.table = new Entry[this.capacity];
        this.size = 0;

        // Rehash all existing entries
        for (Entry<K, V> entry : oldTable) {
            if (entry != null && entry.isActive) {
                put(entry.key, entry.value);
            }
        }

        this.collisionCount = oldCollisionCount;
    }

    // to find the next prime number
    private int nextPrime(int n) {
        if (n % 2 == 0) n++;
        while (!isPrime(n)) n += 2;
        return n;
    }

    private int prevPrime(int n) {
        n--;
        if (n % 2 == 0) n--;
        while (!isPrime(n)) n -= 2;
        return n;
    }

    // Check if a number is prime (the rule of 6 :))
    private boolean isPrime(int n) {
        if (n <= 1) return false;
        if (n <= 3) return true;
        if (n % 2 == 0 || n % 3 == 0) return false;
        for (int i = 5; i * i <= n; i = i + 6)
            if (n % i == 0 || n % (i + 2) == 0) return false;
        return true;
    }

    public long getCollisionCount() { return collisionCount; }
    public int size() { return size; }
}