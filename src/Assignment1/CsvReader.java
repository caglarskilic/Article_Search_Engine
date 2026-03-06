package Assignment1;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CsvReader {
    private HashTableArticle articleMap;
    private HashTableIndex indexMap;
    private String path = "CNN_Articels.csv";
    private String stopWordsPath = "stop_words_en.txt";

    private Set<String> stopWords;

    public CsvReader(HashTableArticle articleMap, HashTableIndex indexMap) {
        this.articleMap = articleMap;
        this.indexMap = indexMap;
        loadStopWords();
    }


    private void loadStopWords() {
        stopWords = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new FileReader(stopWordsPath))) {
            String line;
            while ((line = br.readLine()) != null) {
                stopWords.add(line.trim().toLowerCase());
            }
        } catch (IOException e) {
            System.out.println("Warning: stop_words_en.txt not found! Using empty set.");
        }
    }
    private static final String WORD_SPLIT_REGEX = "[^a-zA-Z]+"; // used different regex to increase execute speed


    private static String clean(String s) {
        if (s == null) return "";
        s = s.trim();
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\""))
            s = s.substring(1, s.length() - 1);
        return s.replace("\"\"", "\"").trim();
    }

    // Read CSV file and index data
    public void readCsv() throws Exception {
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            br.readLine(); // Skip header
            String line;
            while ((line = br.readLine()) != null) {
                processLine(line);
            }
        }
    }

    public List<String> loadLinesToMemory() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(path), StandardCharsets.UTF_8))) {
            br.readLine(); // Skip header
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            System.out.println("Error reading file to memory: " + e.getMessage());
        }
        return lines;
    }

    // Index data from memory list
    public void indexFromMemory(List<String> lines) {
        for (String line : lines) {
            processLine(line);
        }
    }

    private void processLine(String line) {
        String[] p = splitCsvLine(line);

        if(p.length < 11) return; // Skip invalid lines

        String id = clean(p[0]);
        String author = clean(p[1]);
        String datePublished = clean(p[2]);
        String category = clean(p[3]);
        String section = clean(p[4]);
        String url = clean(p[5]);
        String headline = clean(p[6]);
        String description = clean(p[7]);
        String keywords = clean(p[8]);
        String secondHead = clean(p[9]);
        String articleText = clean(p[10]);

        Article a = new Article(id, author, datePublished, category, section,
                url, headline, description, keywords, secondHead, articleText);

        articleMap.put(id, a);

        // Merge headline and text for indexing
        String content = (headline + " " + articleText).toLowerCase();
        String[] words = content.split(WORD_SPLIT_REGEX);

        for (String w : words) {
            if (w.length() < 2) continue; // Skip short words
            if (stopWords.contains(w)) continue; // Skip stop words
            indexMap.addWord(w, id);
        }
    }

    public Set<String> getStopWords() {
        return stopWords;
    }

    // Custom CSV splitter to handle commas inside quotes
    private String[] splitCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '\"') {
                inQuotes = !inQuotes;
                sb.append(c);
            } else if (c == ',' && !inQuotes) {
                tokens.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString());

        return tokens.toArray(new String[0]);
    }
}