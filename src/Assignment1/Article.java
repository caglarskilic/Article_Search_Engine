package Assignment1;

public class Article {
    private String id;
    private String author;
    private String datePublished;
    private String category;
    private String section;
    private String url;
    private String headline;
    private String description;
    private String keywords;
    private String secondHead;
    private String articleText;

    public Article(String id, String author, String datePublished, String category,
                   String section, String url, String headline, String description,
                   String keywords, String secondHead, String articleText) {
        this.id = id;
        this.author = author;
        this.datePublished = datePublished;
        this.category = category;
        this.section = section;
        this.url = url;
        this.headline = headline;
        this.description = description;
        this.keywords = keywords;
        this.secondHead = secondHead;
        this.articleText = articleText;
    }

    public String getHeadline() { return headline; }
    // Override toString to print article details easily
    @Override
    public String toString() {
        return "Article ID: " + id + "\n" +
                "Headline: " + headline + "\n" +
                "URL: " + url + "\n" +
                "--------------------------------------------------";
    }
}
