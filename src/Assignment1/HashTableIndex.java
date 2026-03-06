package Assignment1;

public class HashTableIndex extends MyHashTable<String, MyHashTable<String, Integer>> {

    public HashTableIndex(int capacity, double loadFactor, boolean useSSF, boolean useDH) {
        super(capacity, loadFactor, useSSF, useDH);
    }

    public void addWord(String word, String articleId) {
        MyHashTable<String, Integer> wordMap = this.get(word);

        // If the word is new, create a new map
        if (wordMap == null) {
            wordMap = new MyHashTable<>(10, 0.8, false, true);
            this.put(word, wordMap);
        }

        Integer count = wordMap.get(articleId);

        if (count == null) {
            wordMap.put(articleId, 1);
        } else {
            wordMap.put(articleId, count + 1);
        }
    }
}