import java.util.*;

/**
 * NLPProcessor.java
 * Handles Natural Language Processing tasks:
 *   - Tokenization (splitting text into words)
 *   - Normalization (lowercase, punctuation removal)
 *   - Stop word removal
 *   - Basic stemming (suffix stripping)
 *   - Keyword extraction
 */
public class NLPProcessor {

    // Common English stop words to filter out
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "an", "the", "is", "it", "in", "on", "at", "to", "for",
        "of", "and", "or", "but", "not", "with", "this", "that", "are",
        "was", "be", "by", "from", "as", "i", "me", "my", "we", "you",
        "your", "he", "she", "they", "do", "did", "does", "can", "could",
        "will", "would", "should", "have", "has", "had", "am", "were",
        "been", "what", "how", "when", "where", "who", "which", "there"
    ));

    // ── Tokenize ──────────────────────────────────────────────────────
    /**
     * Splits text into individual word tokens.
     * Removes punctuation and converts to lowercase.
     */
    public List<String> tokenize(String text) {
        String cleaned = text.toLowerCase()
                .replaceAll("[^a-z0-9\\s]", " ")  // remove punctuation
                .replaceAll("\\s+", " ")            // collapse whitespace
                .trim();
        return Arrays.asList(cleaned.split(" "));
    }

    // ── Normalize ────────────────────────────────────────────────────
    /**
     * Full normalization pipeline:
     * tokenize → remove stop words → stem
     */
    public List<String> normalize(String text) {
        List<String> tokens = tokenize(text);
        List<String> result = new ArrayList<>();
        for (String token : tokens) {
            if (!token.isEmpty() && !STOP_WORDS.contains(token)) {
                result.add(stem(token));
            }
        }
        return result;
    }

    // ── Basic Stemmer ─────────────────────────────────────────────────
    /**
     * Simple suffix-stripping stemmer (lightweight Porter-like).
     * Strips common English suffixes to find word roots.
     * Example: "running" → "run", "prices" → "price"
     */
    public String stem(String word) {
        if (word.length() <= 3) return word;

        // Order matters — check longer suffixes first
        String[][] suffixes = {
            {"inging", "ing"}, {"ating", "ate"}, {"izing", "ize"},
            {"ising", "ise"}, {"ing", ""}, {"tion", "te"},
            {"sion", "se"},   {"ness", ""}, {"ment", ""},
            {"able", ""}, {"ible", ""}, {"ful", ""},
            {"less", ""}, {"ive", ""}, {"ous", ""},
            {"ies", "y"}, {"ed", ""}, {"er", ""},
            {"ly", ""}, {"es", "e"}, {"s", ""}
        };

        for (String[] pair : suffixes) {
            if (word.endsWith(pair[0]) && word.length() - pair[0].length() >= 3) {
                return word.substring(0, word.length() - pair[0].length()) + pair[1];
            }
        }
        return word;
    }

    // ── Keyword Extraction ────────────────────────────────────────────
    /**
     * Returns the most meaningful words from input
     * after removing stop words and stemming.
     */
    public Set<String> extractKeywords(String text) {
        return new HashSet<>(normalize(text));
    }

    // ── Similarity Score ─────────────────────────────────────────────
    /**
     * Computes Jaccard similarity between two texts.
     * Score of 1.0 = identical keywords, 0.0 = no overlap.
     */
    public double similarity(String text1, String text2) {
        Set<String> kw1 = extractKeywords(text1);
        Set<String> kw2 = extractKeywords(text2);

        if (kw1.isEmpty() && kw2.isEmpty()) return 1.0;
        if (kw1.isEmpty() || kw2.isEmpty()) return 0.0;

        Set<String> intersection = new HashSet<>(kw1);
        intersection.retainAll(kw2);

        Set<String> union = new HashSet<>(kw1);
        union.addAll(kw2);

        return (double) intersection.size() / union.size();
    }

    // ── Sentence cleaner for display ──────────────────────────────────
    public String cleanInput(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }
}
