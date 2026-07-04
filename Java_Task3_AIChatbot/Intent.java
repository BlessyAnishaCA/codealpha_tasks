import java.util.*;

/**
 * Intent.java
 * Defines a single conversational intent with:
 *   - A name/category
 *   - Training patterns (phrases that trigger this intent)
 *   - Multiple possible responses (randomly chosen for variety)
 */
public class Intent {

    private String       name;
    private List<String> patterns;
    private List<String> responses;
    private Random       random = new Random();

    public Intent(String name, List<String> patterns, List<String> responses) {
        this.name      = name;
        this.patterns  = patterns;
        this.responses = responses;
    }

    public String getName()          { return name; }
    public List<String> getPatterns(){ return patterns; }

    // Pick a random response so the bot doesn't sound repetitive
    public String getRandomResponse() {
        return responses.get(random.nextInt(responses.size()));
    }

    // ── Factory method — builds all intents ───────────────────────────
    public static List<Intent> buildIntents() {
        List<Intent> intents = new ArrayList<>();

        // ── Greetings ─────────────────────────────────────────────────
        intents.add(new Intent("greeting",
            Arrays.asList("hello", "hi", "hey", "good morning", "good afternoon",
                          "good evening", "howdy", "greetings", "sup", "what's up"),
            Arrays.asList(
                "Hello! 👋 I'm JavaBot. How can I help you today?",
                "Hi there! 😊 What can I do for you?",
                "Hey! Great to see you. What's on your mind?",
                "Greetings! I'm here and ready to chat. What do you need?"
            )
        ));

        // ── Farewell ──────────────────────────────────────────────────
        intents.add(new Intent("farewell",
            Arrays.asList("bye", "goodbye", "see you", "later", "quit", "exit",
                          "take care", "good night", "farewell", "cya"),
            Arrays.asList(
                "Goodbye! 👋 Have a wonderful day!",
                "See you later! Come back anytime. 😊",
                "Bye! It was great chatting with you!",
                "Take care! Feel free to return whenever you need help. 🌟"
            )
        ));

        // ── How are you ───────────────────────────────────────────────
        intents.add(new Intent("how_are_you",
            Arrays.asList("how are you", "how do you do", "how are things",
                          "are you okay", "you good", "how is it going",
                          "what's up", "how you doing"),
            Arrays.asList(
                "I'm doing great, thanks for asking! 😄 How about you?",
                "Running at 100% efficiency! How can I help you today?",
                "Fantastic! I love chatting. What's on your mind?",
                "All systems go! ⚡ How are you doing?"
            )
        ));

        // ── Bot identity ──────────────────────────────────────────────
        intents.add(new Intent("identity",
            Arrays.asList("who are you", "what are you", "your name", "tell me about yourself",
                          "what is your name", "are you a bot", "are you human",
                          "what can you do", "your capabilities"),
            Arrays.asList(
                "I'm JavaBot 🤖 — an AI chatbot built with Java and NLP techniques for the CodeAlpha internship!",
                "I'm JavaBot, a rule-based NLP chatbot. I can answer questions, tell jokes, give advice, and more!",
                "My name is JavaBot. I was created using Java, NLP pattern matching, and intent classification. 💻"
            )
        ));

        // ── Java programming ──────────────────────────────────────────
        intents.add(new Intent("java_help",
            Arrays.asList("java", "arraylist", "hashmap", "inheritance", "polymorphism",
                          "oop", "object oriented", "class", "interface", "exception",
                          "jvm", "compile", "javac", "spring", "loop", "array",
                          "string", "integer", "method", "constructor", "static"),
            Arrays.asList(
                "Java is a powerful OOP language! 💻 Key concepts: Classes, Objects, Inheritance, Polymorphism, and Encapsulation. What specifically do you want to know?",
                "Great Java question! The JVM (Java Virtual Machine) compiles your .java files into bytecode (.class) that runs on any platform. ☕",
                "In Java, use ArrayList for dynamic arrays: `ArrayList<String> list = new ArrayList<>();` and add items with `list.add(\"item\");`",
                "Java tip: Always use try-catch for exceptions and close resources with try-with-resources! Want a specific example?"
            )
        ));

        // ── Cybersecurity ─────────────────────────────────────────────
        intents.add(new Intent("cybersecurity",
            Arrays.asList("cybersecurity", "hacking", "phishing", "malware", "virus",
                          "password", "encryption", "firewall", "vpn", "sql injection",
                          "xss", "vulnerability", "security", "cyber", "attack", "threat"),
            Arrays.asList(
                "Cybersecurity tip 🔐: Always use strong, unique passwords and enable 2FA on all accounts!",
                "Phishing attacks trick users into revealing credentials. Always verify the sender's email domain before clicking links!",
                "SQL Injection occurs when user input is directly inserted into SQL queries. Always use parameterised queries to prevent it!",
                "A strong cybersecurity posture includes: strong passwords, 2FA, software updates, and awareness of social engineering. 🛡️"
            )
        ));

        // ── Machine learning / AI ─────────────────────────────────────
        intents.add(new Intent("ai_ml",
            Arrays.asList("machine learning", "artificial intelligence", "ai", "ml",
                          "neural network", "deep learning", "nlp", "natural language",
                          "chatbot", "model", "training", "dataset", "algorithm",
                          "classification", "regression", "python", "tensorflow"),
            Arrays.asList(
                "AI & ML are fascinating! 🤖 Machine learning lets computers learn from data without being explicitly programmed.",
                "NLP (Natural Language Processing) is what powers me! It involves tokenization, stemming, intent classification, and response generation.",
                "Deep learning uses neural networks with many layers to learn complex patterns. Libraries like TensorFlow and PyTorch make it accessible!",
                "I'm a rule-based NLP chatbot — I classify your intent using pattern matching and keyword similarity, then pick the best response! 🧠"
            )
        ));

        // ── Mathematics ───────────────────────────────────────────────
        intents.add(new Intent("math",
            Arrays.asList("math", "mathematics", "calculate", "sum", "add", "multiply",
                          "divide", "subtract", "algebra", "calculus", "geometry",
                          "equation", "formula", "number", "percentage", "fraction"),
            Arrays.asList(
                "I love maths! 🔢 For quick calculations, try the Windows Calculator or Python's interactive shell.",
                "Maths tip: Remember BODMAS/PEMDAS — Brackets, Orders, Division, Multiplication, Addition, Subtraction!",
                "Need help with a formula? Tell me what you're calculating and I'll do my best to help! 📐"
            )
        ));

        // ── Jokes ─────────────────────────────────────────────────────
        intents.add(new Intent("joke",
            Arrays.asList("joke", "funny", "laugh", "humor", "tell me a joke",
                          "make me laugh", "something funny", "comedy"),
            Arrays.asList(
                "Why do Java developers wear glasses? Because they don't C#! 😄",
                "Why was the computer cold? Because it left its Windows open! 🪟",
                "How many programmers does it take to change a light bulb? None — that's a hardware problem! 💡",
                "I tried to come up with a joke about null... but there was nothing there. 😂",
                "Why do programmers prefer dark mode? Because light attracts bugs! 🐛"
            )
        ));

        // ── Weather ───────────────────────────────────────────────────
        intents.add(new Intent("weather",
            Arrays.asList("weather", "temperature", "rain", "sunny", "cloudy",
                          "forecast", "hot", "cold", "humid", "wind", "storm"),
            Arrays.asList(
                "I don't have real-time weather access, but you can check weather.com or Google 'weather in [your city]'! ☀️",
                "For accurate weather forecasts, I'd recommend the IMD website (mausam.imd.gov.in) for India! 🌧️",
                "I wish I could check the weather for you! Try asking Google Assistant or Alexa for real-time updates. 🌤️"
            )
        ));

        // ── Time & Date ───────────────────────────────────────────────
        intents.add(new Intent("time_date",
            Arrays.asList("time", "date", "today", "day", "month", "year",
                          "what time", "current time", "what day"),
            Arrays.asList(
                "The current time is shown in each message timestamp! ⏰ Check the top-right of your screen for the system clock.",
                "I know it's " + new java.util.Date().toString().substring(0,10) + " on your system! 📅",
                "For the exact time, check your system clock in the bottom-right of your screen! ⌚"
            )
        ));

        // ── Study tips ────────────────────────────────────────────────
        intents.add(new Intent("study_tips",
            Arrays.asList("study", "learn", "exam", "tips", "how to study",
                          "focus", "memory", "revise", "revision", "concentration",
                          "marks", "grade", "university", "college", "internship"),
            Arrays.asList(
                "Study tip 📚: Use the Pomodoro technique — 25 minutes focused study, 5 min break. Repeat 4 times, then take a long break!",
                "For better memory retention, try active recall — close your notes and write down everything you remember. Then check! 🧠",
                "For your internship: build projects, push to GitHub daily, and document your work. Practical experience matters most! 💪",
                "Learning tip: Teach what you've learned to someone else. If you can explain it simply, you truly understand it! 🎓"
            )
        ));

        // ── Thanks ────────────────────────────────────────────────────
        intents.add(new Intent("thanks",
            Arrays.asList("thank you", "thanks", "thank", "appreciate", "helpful",
                          "great", "awesome", "amazing", "nice", "good job", "well done"),
            Arrays.asList(
                "You're welcome! 😊 Happy to help!",
                "Glad I could help! Is there anything else you need?",
                "My pleasure! That's what I'm here for. 🌟",
                "Anytime! Feel free to ask me anything else. 😄"
            )
        ));

        // ── Help ──────────────────────────────────────────────────────
        intents.add(new Intent("help",
            Arrays.asList("help", "what can you do", "menu", "options", "commands",
                          "features", "capabilities", "list", "topics"),
            Arrays.asList(
                "I can help with:\n• 💻 Java programming questions\n• 🔐 Cybersecurity topics\n• 🤖 AI & Machine Learning\n• 📚 Study tips\n• 😄 Jokes\n• 🌤️ Weather info\n• And general conversation!\n\nJust type naturally — I'll understand!",
                "Topics I know about: Java, Cybersecurity, AI/ML, Maths, Weather, Study Tips, Jokes, and general chat! Ask me anything. 🌟"
            )
        ));

        // ── Motivation ────────────────────────────────────────────────
        intents.add(new Intent("motivation",
            Arrays.asList("motivate", "motivation", "sad", "depressed", "stressed",
                          "tired", "give up", "can't do", "struggling", "hard",
                          "difficult", "encourage", "inspire", "quote"),
            Arrays.asList(
                "You've got this! 💪 Every expert was once a beginner. Keep going!",
                "\"The secret of getting ahead is getting started.\" — Mark Twain. One step at a time! 🌟",
                "Struggling means you're learning something new. That discomfort is growth! Keep pushing. 🚀",
                "\"It always seems impossible until it's done.\" — Nelson Mandela. Believe in yourself! ✨"
            )
        ));

        // ── Default / Unknown ─────────────────────────────────────────
        intents.add(new Intent("unknown",
            Collections.emptyList(),
            Arrays.asList(
                "I'm not sure I understood that. Could you rephrase? Type 'help' to see what I can do! 🤔",
                "Hmm, that's a tough one! Try asking me about Java, cybersecurity, AI, or just say 'help'. 😊",
                "I didn't quite get that. I'm still learning! Type 'help' to see my capabilities. 🤖",
                "Interesting question! I don't have an answer for that yet. Try asking about Java, security, or study tips!"
            )
        ));

        return intents;
    }
}
