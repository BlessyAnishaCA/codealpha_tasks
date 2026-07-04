import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * ChatBotGUI.java  — CodeAlpha Task 3: AI Chatbot
 * ─────────────────────────────────────────────────
 * Beautiful Swing-based GUI chatbot featuring:
 *   • Dark-themed chat interface
 *   • Colour-coded message bubbles (user vs bot)
 *   • Timestamps on each message
 *   • Typing indicator animation
 *   • Send via button or Enter key
 *   • Auto-scroll to latest message
 *
 * Usage:  javac *.java && java ChatBotGUI
 */
public class ChatBotGUI extends JFrame {

    // ── Colour palette ────────────────────────────────────────────────
    static final Color BG_DARK     = new Color(15,  17,  27);
    static final Color BG_SURFACE  = new Color(22,  27,  42);
    static final Color BG_SURFACE2 = new Color(30,  37,  55);
    static final Color BOT_BUBBLE  = new Color(37,  48,  75);
    static final Color USER_BUBBLE = new Color(59,  130, 246);
    static final Color ACCENT      = new Color(99,  102, 241);
    static final Color TEXT_PRIMARY= new Color(241, 245, 249);
    static final Color TEXT_MUTED  = new Color(100, 116, 139);
    static final Color INPUT_BG    = new Color(30,  37,  55);
    static final Color SEND_BTN    = new Color(59,  130, 246);
    static final Color GREEN       = new Color(16,  185, 129);
    static final Color BORDER_CLR  = new Color(40,  50,  75);

    static final Font FONT_MAIN = new Font("Segoe UI", Font.PLAIN, 14);
    static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD,  14);
    static final Font FONT_SMALL= new Font("Segoe UI", Font.PLAIN, 11);
    static final Font FONT_TITLE= new Font("Segoe UI", Font.BOLD,  16);

    // ── State ─────────────────────────────────────────────────────────
    private ChatBot    bot;
    private JPanel     chatPanel;
    private JScrollPane scrollPane;
    private JTextField inputField;
    private JButton    sendButton;
    private JLabel     statusLabel;

    // ─────────────────────────────────────────────────────────────────
    public ChatBotGUI() {
        bot = new ChatBot();
        setupFrame();
        buildUI();
        showWelcome();
    }

    // ══════════════════════════════════════════════════════════════════
    // FRAME SETUP
    // ══════════════════════════════════════════════════════════════════

    void setupFrame() {
        setTitle("JavaBot — AI Chatbot | CodeAlpha");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 620);
        setMinimumSize(new Dimension(500, 450));
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout());
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
    }

    // ══════════════════════════════════════════════════════════════════
    // BUILD UI
    // ══════════════════════════════════════════════════════════════════

    void buildUI() {
        // ── Top Header ────────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_SURFACE);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR),
            new EmptyBorder(12, 16, 12, 16)
        ));

        JPanel headerLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        headerLeft.setOpaque(false);

        // Avatar circle
        JLabel avatar = new JLabel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ACCENT);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 16));
                FontMetrics fm = g2.getFontMetrics();
                String t = "🤖";
                g2.drawString(t, (getWidth()-fm.stringWidth(t))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        avatar.setPreferredSize(new Dimension(40, 40));

        JPanel botInfo = new JPanel();
        botInfo.setLayout(new BoxLayout(botInfo, BoxLayout.Y_AXIS));
        botInfo.setOpaque(false);
        JLabel botName = new JLabel("JavaBot");
        botName.setFont(FONT_BOLD);
        botName.setForeground(TEXT_PRIMARY);
        statusLabel = new JLabel("● Online");
        statusLabel.setFont(FONT_SMALL);
        statusLabel.setForeground(GREEN);
        botInfo.add(botName);
        botInfo.add(statusLabel);

        headerLeft.add(avatar);
        headerLeft.add(botInfo);

        JLabel badge = new JLabel("CodeAlpha AI");
        badge.setFont(FONT_SMALL);
        badge.setForeground(TEXT_MUTED);
        badge.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(3, 8, 3, 8)
        ));

        header.add(headerLeft, BorderLayout.WEST);
        header.add(badge, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ── Chat Area ─────────────────────────────────────────────────
        chatPanel = new JPanel();
        chatPanel.setLayout(new BoxLayout(chatPanel, BoxLayout.Y_AXIS));
        chatPanel.setBackground(BG_DARK);
        chatPanel.setBorder(new EmptyBorder(12, 8, 12, 8));

        scrollPane = new JScrollPane(chatPanel);
        scrollPane.setBorder(null);
        scrollPane.setBackground(BG_DARK);
        scrollPane.getViewport().setBackground(BG_DARK);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        add(scrollPane, BorderLayout.CENTER);

        // ── Input Area ────────────────────────────────────────────────
        JPanel inputArea = new JPanel(new BorderLayout(8, 0));
        inputArea.setBackground(BG_SURFACE);
        inputArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER_CLR),
            new EmptyBorder(12, 16, 12, 16)
        ));

        inputField = new JTextField();
        inputField.setFont(FONT_MAIN);
        inputField.setBackground(INPUT_BG);
        inputField.setForeground(TEXT_PRIMARY);
        inputField.setCaretColor(TEXT_PRIMARY);
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_CLR, 1, true),
            new EmptyBorder(10, 14, 10, 14)
        ));
        inputField.putClientProperty("caretWidth", 2);

        // Placeholder text
        inputField.setText("Type a message...");
        inputField.setForeground(TEXT_MUTED);
        inputField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (inputField.getText().equals("Type a message...")) {
                    inputField.setText("");
                    inputField.setForeground(TEXT_PRIMARY);
                }
            }
            public void focusLost(FocusEvent e) {
                if (inputField.getText().isEmpty()) {
                    inputField.setText("Type a message...");
                    inputField.setForeground(TEXT_MUTED);
                }
            }
        });

        sendButton = new JButton("Send ➤") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? SEND_BTN.darker() :
                            getModel().isRollover() ? SEND_BTN.brighter() : SEND_BTN);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(FONT_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),
                        (getWidth() - fm.stringWidth(getText())) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        sendButton.setPreferredSize(new Dimension(95, 42));
        sendButton.setContentAreaFilled(false);
        sendButton.setBorderPainted(false);
        sendButton.setFocusPainted(false);
        sendButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Enter key sends message
        inputField.addActionListener(e -> sendMessage());
        sendButton.addActionListener(e -> sendMessage());

        inputArea.add(inputField, BorderLayout.CENTER);
        inputArea.add(sendButton, BorderLayout.EAST);
        add(inputArea, BorderLayout.SOUTH);
    }

    // ══════════════════════════════════════════════════════════════════
    // SEND MESSAGE FLOW
    // ══════════════════════════════════════════════════════════════════

    void sendMessage() {
        String text = inputField.getText().trim();
        if (text.isEmpty() || text.equals("Type a message...")) return;

        // Show user message
        addBubble(new Message(text, Message.Sender.USER));
        inputField.setText("");
        inputField.setForeground(TEXT_PRIMARY);
        sendButton.setEnabled(false);
        statusLabel.setText("● Typing...");
        statusLabel.setForeground(new Color(251, 191, 36));

        // Simulate bot "thinking" with a short delay
        Timer timer = new Timer(600, e -> {
            Message response = bot.respond(text);
            addBubble(response);
            sendButton.setEnabled(true);
            statusLabel.setText("● Online");
            statusLabel.setForeground(GREEN);
        });
        timer.setRepeats(false);
        timer.start();
    }

    // ══════════════════════════════════════════════════════════════════
    // ADD MESSAGE BUBBLE
    // ══════════════════════════════════════════════════════════════════

    void addBubble(Message msg) {
        boolean isBot = msg.isBot();

        // Outer row panel
        JPanel row = new JPanel(new FlowLayout(
                isBot ? FlowLayout.LEFT : FlowLayout.RIGHT, 8, 4));
        row.setOpaque(false);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // Bubble panel
        JPanel bubble = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isBot ? BOT_BUBBLE : USER_BUBBLE);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 18, 18));
            }
        };
        bubble.setLayout(new BorderLayout());
        bubble.setOpaque(false);
        bubble.setBorder(new EmptyBorder(10, 14, 10, 14));

        // Message text — supports multi-line via HTML
        String htmlText = "<html><body style='width: 320px; font-family: Segoe UI; font-size: 13pt;'>"
                + msg.getText().replace("\n", "<br>") + "</body></html>";
        JLabel textLabel = new JLabel(htmlText);
        textLabel.setForeground(TEXT_PRIMARY);

        // Timestamp
        JLabel timeLabel = new JLabel(msg.getTimestamp());
        timeLabel.setFont(FONT_SMALL);
        timeLabel.setForeground(new Color(148, 163, 184));
        timeLabel.setHorizontalAlignment(isBot ? SwingConstants.LEFT : SwingConstants.RIGHT);

        bubble.add(textLabel, BorderLayout.CENTER);
        bubble.add(timeLabel, BorderLayout.SOUTH);
        bubble.setMaximumSize(new Dimension(480, Integer.MAX_VALUE));

        // Bot avatar dot
        if (isBot) {
            JLabel dot = new JLabel("🤖");
            dot.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
            dot.setVerticalAlignment(SwingConstants.BOTTOM);
            row.add(dot);
        }

        row.add(bubble);

        if (!isBot) {
            JLabel dot = new JLabel("👤");
            dot.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
            dot.setVerticalAlignment(SwingConstants.BOTTOM);
            row.add(dot);
        }

        chatPanel.add(row);
        chatPanel.add(Box.createVerticalStrut(4));
        chatPanel.revalidate();
        chatPanel.repaint();

        // Auto-scroll to bottom
        SwingUtilities.invokeLater(() -> {
            JScrollBar sb = scrollPane.getVerticalScrollBar();
            sb.setValue(sb.getMaximum());
        });
    }

    // ══════════════════════════════════════════════════════════════════
    // WELCOME MESSAGE
    // ══════════════════════════════════════════════════════════════════

    void showWelcome() {
        addBubble(bot.getWelcomeMessage());
    }

    // ══════════════════════════════════════════════════════════════════
    // MAIN
    // ══════════════════════════════════════════════════════════════════

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatBotGUI gui = new ChatBotGUI();
            gui.setVisible(true);
        });
    }
}
