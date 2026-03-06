package Assignment1;

public class HashTableArticle extends MyHashTable<String, Article> {
    public HashTableArticle(int capacity, double loadFactor, boolean useSSF, boolean useDH) {
        super(capacity, loadFactor, useSSF, useDH);
    }
}