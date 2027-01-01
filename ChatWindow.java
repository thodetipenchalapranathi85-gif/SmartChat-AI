
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class ChatWindow extends JFrame {

    private JPanel conversationPanel;
    private JTextField messageField;

    private JButton sendButton;
    private JButton newChatButton;
    private JButton clearButton;
    private JButton attachButton;
    private JButton removeImageButton;

    private JScrollPane scrollPanel;
    private JLabel attachmentLabel;

    private Path selectedImagePath = null;

    private DefaultListModel<ChatItem> historyModel =
            new DefaultListModel<>();

    private JList<ChatItem> historyList =
            new JList<>(historyModel);

    private Map<String, String> historyData =
            new LinkedHashMap<>();

    private String currentChatId =
            UUID.randomUUID().toString();

    private String currentChatTitle = "New Chat";

    private StringBuilder conversationText =
            new StringBuilder();

    private boolean refreshingHistory = false;

    private final Color background = Color.WHITE;
    private final Color sidebarColor = new Color(247, 247, 248);
    private final Color textColor = new Color(40, 40, 40);

    private static final String WELCOME =
            "Welcome to SmartChat AI! Your personal AI assistant is ready. Ask me anything!";

    public ChatWindow() {

        setTitle("SmartChat AI");
        setSize(1050, 700);
        setMinimumSize(new Dimension(750, 500));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // SIDEBAR

        JPanel sidebar = new JPanel();

        sidebar.setPreferredSize(new Dimension(230, 700));
        sidebar.setBackground(sidebarColor);
        sidebar.setLayout(
                new BoxLayout(sidebar, BoxLayout.Y_AXIS)
        );

        sidebar.setBorder(
                new EmptyBorder(20, 15, 20, 15)
        );

        JLabel logo = new JLabel("✦ SmartChat AI");

        logo.setFont(new Font("Arial", Font.BOLD, 20));
        logo.setForeground(textColor);

        newChatButton = new JButton("+ New Chat");
        clearButton = new JButton("Clear Chat");

        styleSidebarButton(newChatButton);
        styleSidebarButton(clearButton);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(35));
        sidebar.add(newChatButton);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(clearButton);
        sidebar.add(Box.createVerticalStrut(25));

        JLabel recentLabel =
                new JLabel("Recent conversations");

        recentLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        sidebar.add(recentLabel);
        sidebar.add(Box.createVerticalStrut(10));

        historyList.setBackground(sidebarColor);
        historyList.setForeground(textColor);
        historyList.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        historyList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane historyScroll =
                new JScrollPane(historyList);

        historyScroll.setPreferredSize(
                new Dimension(200, 250)
        );

        historyScroll.setMaximumSize(
                new Dimension(200, 250)
        );

        historyScroll.setBorder(null);

        historyScroll.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        sidebar.add(historyScroll);
        sidebar.add(Box.createVerticalGlue());

        JLabel bottomLabel =
                new JLabel("Your AI Assistant");

        bottomLabel.setForeground(Color.GRAY);
        sidebar.add(bottomLabel);

        // MAIN PANEL

        JPanel mainPanel =
                new JPanel(new BorderLayout());

        mainPanel.setBackground(background);

        JPanel header =
                new JPanel(new BorderLayout());

        header.setBackground(background);

        header.setBorder(
                new EmptyBorder(20, 30, 20, 30)
        );

        JLabel heading = new JLabel("SmartChat AI");

        heading.setFont(
                new Font("Arial", Font.BOLD, 19)
        );

        JLabel status = new JLabel("● Online");

        status.setForeground(
                new Color(30, 150, 90)
        );

        header.add(heading, BorderLayout.WEST);
        header.add(status, BorderLayout.EAST);

        // CONVERSATION PANEL

        conversationPanel = new JPanel();

        conversationPanel.setLayout(
                new BoxLayout(
                        conversationPanel,
                        BoxLayout.Y_AXIS
                )
        );

        conversationPanel.setBackground(background);

        conversationPanel.setBorder(
                new EmptyBorder(25, 35, 25, 35)
        );

        scrollPanel =
                new JScrollPane(conversationPanel);

        scrollPanel.setBorder(null);

        scrollPanel.getViewport()
                .setBackground(background);

        scrollPanel.getVerticalScrollBar()
                .setUnitIncrement(16);

        addBubble(WELCOME, false);

        // INPUT CONTAINER

        JPanel inputContainer =
                new JPanel(new BorderLayout(8, 8));

        inputContainer.setBackground(background);

        inputContainer.setBorder(
                new EmptyBorder(10, 30, 20, 30)
        );

        // IMAGE ATTACHMENT STATUS

        JPanel attachmentRow =
                new JPanel(new BorderLayout());

        attachmentRow.setBackground(background);

        attachmentLabel =
                new JLabel("No image attached");

        attachmentLabel.setForeground(Color.GRAY);

        attachmentLabel.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        removeImageButton =
                new JButton("Remove");

        removeImageButton.setEnabled(false);

        attachmentRow.add(
                attachmentLabel,
                BorderLayout.CENTER
        );

        attachmentRow.add(
                removeImageButton,
                BorderLayout.EAST
        );

        // MESSAGE INPUT ROW

        JPanel inputRow =
                new JPanel(new BorderLayout(8, 0));

        inputRow.setBackground(background);

        attachButton =
                new JButton("📎 Attach Image");

        attachButton.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        messageField = new JTextField();

        messageField.setFont(
                new Font("Arial", Font.PLAIN, 16)
        );

        messageField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 220, 220)
                        ),
                        new EmptyBorder(15, 15, 15, 15)
                )
        );

        messageField.setToolTipText(
                "Message SmartChat AI..."
        );

        sendButton = new JButton("Send ➤");

        sendButton.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        sendButton.setForeground(Color.WHITE);
        sendButton.setBackground(new Color(30, 30, 30));
        sendButton.setFocusPainted(false);

        sendButton.setBorder(
                new EmptyBorder(14, 20, 14, 20)
        );

        inputRow.add(attachButton, BorderLayout.WEST);
        inputRow.add(messageField, BorderLayout.CENTER);
        inputRow.add(sendButton, BorderLayout.EAST);

        inputContainer.add(
                attachmentRow,
                BorderLayout.NORTH
        );

        inputContainer.add(
                inputRow,
                BorderLayout.CENTER
        );

        // ADD COMPONENTS

        mainPanel.add(header, BorderLayout.NORTH);
        mainPanel.add(scrollPanel, BorderLayout.CENTER);
        mainPanel.add(inputContainer, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(mainPanel, BorderLayout.CENTER);

        // BUTTON ACTIONS

        sendButton.addActionListener(
                e -> sendMessage()
        );

        messageField.addActionListener(
                e -> sendMessage()
        );

        attachButton.addActionListener(
                e -> chooseImage()
        );

        removeImageButton.addActionListener(
                e -> clearSelectedImage()
        );

        newChatButton.addActionListener(e -> {

            saveCurrentChat();
            startNewChat();

        });

        clearButton.addActionListener(e -> {

            ChatHistory.delete(currentChatId);

            startNewChat();

            refreshHistoryList();

        });

        // LOAD PREVIOUS CONVERSATIONS

        historyList.addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()
                    && !refreshingHistory) {

                ChatItem selected =
                        historyList.getSelectedValue();

                if (selected != null
                        && !selected.id.equals(currentChatId)) {

                    loadChat(selected.id);
                }
            }
        });

        refreshHistoryList();

        setVisible(true);
    }

    // CHOOSE IMAGE

    private void chooseImage() {

        JFileChooser chooser =
                new JFileChooser();

        chooser.setDialogTitle(
                "Select an image for SmartChat AI"
        );

        FileNameExtensionFilter filter =
                new FileNameExtensionFilter(
                        "Images (PNG, JPG, JPEG, WEBP)",
                        "png", "jpg", "jpeg", "webp"
                );

        chooser.setFileFilter(filter);

        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {

            Path imagePath =
                    chooser.getSelectedFile().toPath();

            try {

                long size = Files.size(imagePath);

                if (size > 15L * 1024 * 1024) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Please select an image under 15 MB.",
                            "Image too large",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return;
                }

                selectedImagePath = imagePath;

                attachmentLabel.setText(
                        "Attached: " + imagePath.getFileName()
                );

                removeImageButton.setEnabled(true);

            } catch (IOException e) {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to read the selected image.",
                        "Image error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // REMOVE IMAGE

    private void clearSelectedImage() {

        selectedImagePath = null;

        attachmentLabel.setText("No image attached");

        removeImageButton.setEnabled(false);
    }

    // SIDEBAR BUTTON STYLE

    private void styleSidebarButton(JButton button) {

        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.setMaximumSize(
                new Dimension(200, 42)
        );

        button.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        button.setForeground(textColor);
        button.setBackground(sidebarColor);
        button.setFocusPainted(false);

        button.setBorder(
                new EmptyBorder(12, 10, 12, 10)
        );

        button.setHorizontalAlignment(
                SwingConstants.LEFT
        );

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
    }

    // CREATE MESSAGE BUBBLE

    private void addBubble(String message, boolean user) {

        JPanel row = new JPanel(
                new FlowLayout(
                        user ? FlowLayout.RIGHT
                                : FlowLayout.LEFT
                )
        );

        row.setBackground(background);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JTextArea text = new JTextArea(message);

        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);

        text.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        text.setForeground(textColor);
        text.setOpaque(false);
        text.setBorder(null);

        int width = Math.max(
                180,
                Math.min(560, getWidth() - 340)
        );

        text.setSize(
                new Dimension(width, Short.MAX_VALUE)
        );

        text.setPreferredSize(
                new Dimension(
                        width,
                        text.getPreferredSize().height
                )
        );

        JPanel bubble =
                new JPanel(new BorderLayout());

        bubble.setBackground(
                user
                        ? new Color(230, 230, 230)
                        : new Color(247, 247, 248)
        );

        bubble.setBorder(
                new EmptyBorder(14, 18, 14, 18)
        );

        bubble.add(text, BorderLayout.CENTER);

        row.add(bubble);

        conversationPanel.add(row);

        conversationPanel.add(
                Box.createVerticalStrut(12)
        );

        conversationPanel.revalidate();
        conversationPanel.repaint();

        SwingUtilities.invokeLater(() -> {

            JScrollBar bar =
                    scrollPanel.getVerticalScrollBar();

            bar.setValue(bar.getMaximum());
        });
    }

    // SEND TEXT OR IMAGE TO GEMINI

    private void sendMessage() {

        String message =
                messageField.getText().trim();

        if ((message.isEmpty()
                && selectedImagePath == null)
                || !sendButton.isEnabled()) {

            return;
        }

        final String prompt = message.isEmpty()
                ? "Please analyze this image. Identify visible mistakes or errors and explain how to correct them step by step."
                : message;

        final Path imageToSend = selectedImagePath;

        String displayMessage = message.isEmpty()
                ? "Please analyze this image."
                : message;

        if (imageToSend != null) {

            displayMessage += "\n📎 Image attached: "
                    + imageToSend.getFileName();
        }

        // SAVE USER MESSAGE

        appendToHistory("U", displayMessage);

        addBubble(displayMessage, true);

        messageField.setText("");

        clearSelectedImage();

        addBubble(
                "SmartChat AI is typing...",
                false
        );

        setControlsEnabled(false);

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() {

                return AIService.getResponse(
                        prompt,
                        imageToSend
                );
            }

            @Override
            protected void done() {

                removeTypingBubble();

                try {

                    String answer = get();

                    addBubble(answer, false);

                    appendToHistory("A", answer);

                } catch (Exception e) {

                    String error =
                            "Error: " + e.getMessage();

                    addBubble(error, false);

                    appendToHistory("A", error);

                } finally {

                    setControlsEnabled(true);

                    messageField.requestFocus();
                }
            }

        }.execute();
    }

    // ENABLE OR DISABLE CONTROLS

    private void setControlsEnabled(boolean enabled) {

        sendButton.setEnabled(enabled);
        attachButton.setEnabled(enabled);
        messageField.setEnabled(enabled);

        newChatButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        historyList.setEnabled(enabled);

        removeImageButton.setEnabled(
                enabled && selectedImagePath != null
        );
    }

    // REMOVE TYPING INDICATOR

    private void removeTypingBubble() {

        int count =
                conversationPanel.getComponentCount();

        if (count >= 2) {

            conversationPanel.remove(count - 1);
            conversationPanel.remove(count - 2);

            conversationPanel.revalidate();
            conversationPanel.repaint();
        }
    }

    // SAVE MESSAGE IN HISTORY

    private void appendToHistory(
            String role,
            String message
    ) {

        if (role.equals("U")
                && conversationText.length() == 0) {

            currentChatTitle = createTitle(message);
        }

        String encoded =
                Base64.getEncoder().encodeToString(
                        message.getBytes(
                                StandardCharsets.UTF_8
                        )
                );

        conversationText.append(role)
                .append(":")
                .append(encoded)
                .append("\n");

        saveCurrentChat();
    }

    // CREATE CHAT TITLE

    private String createTitle(String message) {

        String title =
                message.replaceAll("\\s+", " ").trim();

        if (title.length() > 30) {
            title = title.substring(0, 30) + "...";
        }

        return title;
    }

    // SAVE CURRENT CHAT

    private void saveCurrentChat() {

        if (conversationText.length() == 0) {
            return;
        }

        ChatHistory.save(
                currentChatId,
                currentChatTitle,
                conversationText.toString()
        );

        refreshHistoryList();
    }

    // REFRESH HISTORY

    private void refreshHistoryList() {

        refreshingHistory = true;

        try {

            historyData.clear();

            historyData.putAll(
                    ChatHistory.loadAll()
            );

            historyModel.clear();

            for (Map.Entry<String, String> entry :
                    historyData.entrySet()) {

                String title =
                        extractTitle(entry.getValue());

                historyModel.addElement(
                        new ChatItem(
                                entry.getKey(),
                                title
                        )
                );
            }

        } finally {

            refreshingHistory = false;
        }
    }

    // EXTRACT CHAT TITLE

    private String extractTitle(String data) {

        int position = data.indexOf('\n');

        if (position >= 0) {
            return data.substring(0, position);
        }

        return data;
    }

    // LOAD PREVIOUS CHAT

    private void loadChat(String id) {

        saveCurrentChat();

        String data = historyData.get(id);

        if (data == null) {
            return;
        }

        int position = data.indexOf('\n');

        if (position >= 0) {

            currentChatTitle =
                    data.substring(0, position);

            conversationText = new StringBuilder(
                    data.substring(position + 1)
            );

        } else {

            currentChatTitle = data;
            conversationText = new StringBuilder();
        }

        currentChatId = id;

        clearSelectedImage();

        conversationPanel.removeAll();

        boolean foundMessage = false;

        String[] messages =
                conversationText.toString().split("\\R");

        for (String line : messages) {

            if (line.length() < 3
                    || line.charAt(1) != ':') {
                continue;
            }

            String role = line.substring(0, 1);
            String encoded = line.substring(2);

            try {

                byte[] decoded =
                        Base64.getDecoder().decode(encoded);

                String message =
                        new String(
                                decoded,
                                StandardCharsets.UTF_8
                        );

                addBubble(message, role.equals("U"));

                foundMessage = true;

            } catch (IllegalArgumentException e) {

                System.out.println(
                        "Could not read a saved message."
                );
            }
        }

        if (!foundMessage) {
            addBubble(WELCOME, false);
        }

        conversationPanel.revalidate();
        conversationPanel.repaint();

        messageField.requestFocus();
    }

    // START NEW CHAT

    private void startNewChat() {

        currentChatId =
                UUID.randomUUID().toString();

        currentChatTitle = "New Chat";

        conversationText =
                new StringBuilder();

        clearSelectedImage();

        conversationPanel.removeAll();

        addBubble(WELCOME, false);

        conversationPanel.revalidate();
        conversationPanel.repaint();

        historyList.clearSelection();

        messageField.requestFocus();
    }

    // CHAT HISTORY ITEM

    private static class ChatItem {

        String id;
        String title;

        ChatItem(String id, String title) {
            this.id = id;
            this.title = title;
        }

        @Override
        public String toString() {
            return title;
        }
    }
}
