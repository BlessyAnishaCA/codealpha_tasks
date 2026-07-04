import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Message.java
 * Represents a single chat message with sender, text, and timestamp.
 */
public class Message {

    public enum Sender { USER, BOT }

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("HH:mm");

    private String    text;
    private Sender    sender;
    private String    timestamp;

    public Message(String text, Sender sender) {
        this.text      = text;
        this.sender    = sender;
        this.timestamp = LocalDateTime.now().format(FMT);
    }

    public String getText()      { return text; }
    public Sender getSender()    { return sender; }
    public String getTimestamp() { return timestamp; }
    public boolean isBot()       { return sender == Sender.BOT; }
}
