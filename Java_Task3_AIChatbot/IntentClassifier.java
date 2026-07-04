import java.util.List;

/**
 * IntentClassifier.java
 * Classifies user input into an Intent using two strategies:
 *
 *  1. EXACT / SUBSTRING match — fast check for known phrases
 *  2. KEYWORD SIMILARITY — Jaccard similarity on stemmed keywords
 *
 * Returns the best matching Intent, or the "unknown" fallback.
 */
public class IntentClassifier {

    private List<Intent>  intents;
    private NLPProcessor  nlp;
    private static final double SIMILARITY_THRESHOLD = 0.15;

    public IntentClassifier(List<Intent> intents) {
        this.intents = intents;
        this.nlp     = new NLPProcessor();
    }

    // ── Main classify method ──────────────────────────────────────────
    public Intent classify(String userInput) {
        String normalized = userInput.toLowerCase().trim();

        // ── Pass 1: Substring match (fastest) ─────────────────────────
        for (Intent intent : intents) {
            for (String pattern : intent.getPatterns()) {
                if (normalized.contains(pattern.toLowerCase())) {
                    return intent;
                }
            }
        }

        // ── Pass 2: NLP keyword similarity ────────────────────────────
        Intent  bestIntent    = null;
        double  bestScore     = 0.0;

        for (Intent intent : intents) {
            if (intent.getPatterns().isEmpty()) continue;  // skip "unknown"

            for (String pattern : intent.getPatterns()) {
                double score = nlp.similarity(normalized, pattern);
                if (score > bestScore) {
                    bestScore  = score;
                    bestIntent = intent;
                }
            }
        }

        if (bestScore >= SIMILARITY_THRESHOLD && bestIntent != null) {
            return bestIntent;
        }

        // ── Pass 3: Return unknown intent ─────────────────────────────
        return getUnknownIntent();
    }

    private Intent getUnknownIntent() {
        for (Intent intent : intents)
            if (intent.getName().equals("unknown")) return intent;
        return intents.get(intents.size() - 1);
    }
}
