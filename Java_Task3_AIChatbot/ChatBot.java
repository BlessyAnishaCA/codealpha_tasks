import java.util.List;
import java.util.ArrayList;

/**
 * ChatBot.java
 * The brain of the chatbot.
 * Manages conversation flow, context, and response generation.
 */
public class ChatBot {

    private String           name = "JavaBot";
    private NLPProcessor     nlp;
    private IntentClassifier classifier;
    private List<Message>    history;
    private String           lastIntent = "";
    private String           userName   = "";

    public ChatBot() {
        this.nlp        = new NLPProcessor();
        this.history    = new ArrayList<>();
        List<Intent> intents = Intent.buildIntents();
        this.classifier = new IntentClassifier(intents);
    }

    // ── Process user message and return bot response ──────────────────
    public Message respond(String userText) {
        String cleaned = nlp.cleanInput(userText);
        if (cleaned.isEmpty()) return botMessage("Please type something! 😊");

        // Store user message
        Message userMsg = new Message(cleaned, Message.Sender.USER);
        history.add(userMsg);

        // Handle special commands
        String lower = cleaned.toLowerCase();

        // Name detection
        if (lower.startsWith("my name is ") || lower.startsWith("i am ") || lower.startsWith("i'm ")) {
            String[] parts = cleaned.split("\\s+", 3);
            if (parts.length >= 3) {
                userName = capitalise(parts[2].replaceAll("[^a-zA-Z]", ""));
                return botMessage("Nice to meet you, " + userName + "! 😊 How can I help you today?");
            }
        }

        // Call the user by name if we know it
        Intent intent   = classifier.classify(cleaned);
        String response = intent.getRandomResponse();

        // Add personalisation if name is known and it's a greeting
        if (!userName.isEmpty() && intent.getName().equals("greeting")) {
            response = "Hello again, " + userName + "! 👋 How can I help?";
        }

        // Context-aware follow-up
        if (intent.getName().equals("unknown") && lastIntent.equals("java_help")) {
            response = "Still on Java? Try being more specific — e.g. 'What is inheritance?' or 'How do ArrayLists work?'";
        }

        lastIntent = intent.getName();
        return botMessage(response);
    }

    // ── Greeting message sent on startup ─────────────────────────────
    public Message getWelcomeMessage() {
        return botMessage(
            "Hello! 👋 I'm " + name + ", your AI assistant.\n\n" +
            "I'm built with Java and NLP techniques. I can help with:\n" +
            "• 💻 Java & programming\n" +
            "• 🔐 Cybersecurity\n" +
            "• 🤖 AI & Machine Learning\n" +
            "• 📚 Study tips & motivation\n" +
            "• 😄 Jokes & general chat\n\n" +
            "What's your name? (or just start chatting!)"
        );
    }

    private Message botMessage(String text) {
        Message msg = new Message(text, Message.Sender.BOT);
        history.add(msg);
        return msg;
    }

    private String capitalise(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }

    public List<Message> getHistory() { return history; }
    public String getName()           { return name; }
}
