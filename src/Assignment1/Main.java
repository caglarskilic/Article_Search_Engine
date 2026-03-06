package Assignment1;

import java.util.List;
import java.util.Scanner;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Set;

public class Main {

    private static Set<String> globalStopWords;

    public static void main(String[] args) {
        // High prime capacity to avoid frequent resizing
        HashTableArticle articleMap = new HashTableArticle(400009, 0.8, false, true);
        HashTableIndex indexMap = new HashTableIndex(400009, 0.8, false, true);

        CsvReader reader = new CsvReader(articleMap, indexMap);
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("### NEWS ARTICLE SEARCH ENGINE ###");

        while (running) {
            System.out.println("\nPlease select an option:");
            System.out.println("1. Load Articles & Create Index");
            System.out.println("2. Search Article by ID");
            System.out.println("3. Search Article by Text");
            System.out.println("4. Performance Test");
            System.out.println("5. Exit");
            System.out.print("Choice: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":

                    try {
                        System.out.println("Loading articles...");
                        long startTime = System.currentTimeMillis();
                        reader.readCsv();
                        globalStopWords = reader.getStopWords();
                        long endTime = System.currentTimeMillis();
                        System.out.println("Articles loaded. Time: " + (endTime - startTime) + " ms");
                        System.out.println("Total Articles: " + articleMap.size());
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                        e.printStackTrace();
                    }
                    break;

                case "2":
                    if (globalStopWords == null) {
                        System.out.println("Please load articles first! (Option 1) ");
                        break;
                    }
                    System.out.print("Enter Article ID: ");
                    String searchId = scanner.nextLine();
                    Article result = articleMap.get(searchId);
                    if (result != null) System.out.println(result.toString());
                    else System.out.println("Article not found!");
                    break;

                case "3":
                    if (globalStopWords == null) {
                        System.out.println("Please load articles first! (Option 1) ");
                        break;
                    }
                    System.out.print("Enter search query: ");
                    String query = scanner.nextLine();
                    performTextSearch(query, indexMap, articleMap);
                    break;

                case "4":
                    if (globalStopWords == null) {
                        System.out.println("Please load articles first! (Option 1) ");
                        break;
                    }
                    runPerformanceTest();
                    break;

                case "5":
                    System.out.println("fb 2 gs 1 - manifest");
                    running = false;
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

    private static void performTextSearch(String query, HashTableIndex indexMap, HashTableArticle articleMap) {
        String[] searchTerms = query.toLowerCase().split("[^a-zA-Z]+");
        MyHashTable<String, Integer> scores = new MyHashTable<>(400009, 0.7, false, true);
        boolean anyValidWord = false;

        for (String term : searchTerms) {
            if (term.length() < 2) continue;
            if (globalStopWords != null && globalStopWords.contains(term)) continue;

            anyValidWord = true;

            // CHANGE: Used Map instead of Linked List for efficiency
            MyHashTable<String, Integer> wordMap = indexMap.get(term);

            if (wordMap != null) {
                // Get Article IDs from the inner map
                List<String> articleIds = wordMap.getKeys();

                for (String docId : articleIds) {
                    Integer count = wordMap.get(docId);

                    // Calculate and update score for the document
                    Integer currentScore = scores.get(docId);
                    int newScore = (currentScore == null ? 0 : currentScore) + count;
                    scores.put(docId, newScore);
                }
            }
        }

        if (!anyValidWord) {
            System.out.println("Invalid query.");
            return;
        }

        List<String> allIds = scores.getKeys();
        if (allIds.isEmpty()) {
            System.out.println("No results found.");
            return;
        }

        // to find top 5 highest scores
        String[] topIds = new String[5];
        int[] topScores = new int[5];

        for (String id : allIds) {
            int score = scores.get(id);
            for (int i = 0; i < 5; i++) {
                if (score > topScores[i]) {
                    for (int k = 4; k > i; k--) {
                        topScores[k] = topScores[k - 1];
                        topIds[k] = topIds[k - 1];
                    }
                    topScores[i] = score;
                    topIds[i] = id;
                    break;
                }
            }
        }

        System.out.println("\n--- Search Results ---");
        for (int i = 0; i < 5; i++) {
            if (topIds[i] != null) {
                Article a = articleMap.get(topIds[i]);
                System.out.println((i + 1) + ". Score: " + topScores[i] + " - " + (a != null ? a.getHeadline() : "Unknown"));
            }
        }
        System.out.println("----------------------");
    }

    // PERFORMANCE TEST
    private static void runPerformanceTest() {
        System.out.println("Starting Performance Tests");
        HashTableArticle tempMap = new HashTableArticle(1, 0.5, true, true);
        CsvReader tempReader = new CsvReader(tempMap, null);
        List<String> lines = tempReader.loadLinesToMemory();

        System.out.println("------------------------------------------------------------------------------------------");
        System.out.printf("%-12s %-10s %-15s %-15s %-15s %-15s%n", "Load Factor", "HashFunc", "CollisionHandle", "CollisionCount", "IndexTime(ms)", "AvgSearch(ns)");
        System.out.println("------------------------------------------------------------------------------------------");

        List<String> searchWords = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader("search.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.trim().split("\\s+");
                for (String s : parts) if (!s.isEmpty()) searchWords.add(s);
            }
        } catch (IOException e) {
            System.out.println("Error: search.txt not found!");
            return;
        }

        double[] loadFactors = {0.5, 0.8};
        boolean[] useSSFs = {true, false};
        boolean[] useDHs = {false, true};

        for (double lf : loadFactors) {
            for (boolean isSSF : useSSFs) {
                for (boolean isDH : useDHs) {

                    HashTableArticle testArticleMap = new HashTableArticle(400009, lf, isSSF, isDH);
                    HashTableIndex testIndexMap = new HashTableIndex(400009, lf, isSSF, isDH);
                    CsvReader testReader = new CsvReader(testArticleMap, testIndexMap);

                    long startIndex = System.currentTimeMillis();


                    testReader.indexFromMemory(lines);

                    long endIndex = System.currentTimeMillis();
                    long indexTime = endIndex - startIndex;


                    long totalCollisions = testArticleMap.getCollisionCount() + testIndexMap.getCollisionCount();

                    long totalSearchTimeNs = 0;
                    for (String word : searchWords) {
                        long t1 = System.nanoTime();
                        testIndexMap.get(word); // O(1)
                        long t2 = System.nanoTime();
                        totalSearchTimeNs += (t2 - t1);
                    }

                    double avgSearchTime = (double) totalSearchTimeNs / searchWords.size();

                    String hashName = isSSF ? "SSF" : "PAF";
                    String collName = isDH ? "DH" : "LP";
                    String lfName = (int) (lf * 100) + "%";

                    System.out.printf("%-12s %-10s %-15s %-15d %-15d %-15.2f%n", lfName, hashName, collName, totalCollisions, indexTime, avgSearchTime);

                    testArticleMap = null;
                    testIndexMap = null;
                    System.gc(); // if you want you can delete this line :) just in case, you will need some ram area
                }
            }
        }
        System.out.println("------------------------------------------------------------------------------------------");
    }
}