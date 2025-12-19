import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;

// ------------------ SERVER ------------------
class ChatServer {
    private ServerSocket serverSocket;
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private JTextPane chatPane;
    private JTextField inputField;
    private JButton sendButton;

    private JPanel panel; // use JPanel instead of JFrame

    public ChatServer() {
        setupGUI();
        startServer();
    }

    public JPanel getPanel() {
        return panel;
    }

   private void setupGUI() {
    panel = new JPanel(new BorderLayout(5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Server Chat"));

    chatPane = new JTextPane();
    chatPane.setEditable(false);
    chatPane.setBackground(new Color(230, 230, 250));

    // Center chat area with reduced width
    JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JScrollPane scrollPane = new JScrollPane(chatPane);
    scrollPane.setPreferredSize(new Dimension(570, 300)); // chat area width
    centerPanel.add(scrollPane);

    // Input field
    inputField = new JTextField();
    inputField.setBackground(new Color(200, 255, 255));
    inputField.setPreferredSize(new Dimension(370, 27)); // max width 400px

    sendButton = new JButton("Send");
    sendButton.setBackground(new Color(0, 0, 255));
    sendButton.setForeground(Color.WHITE);

    // Wrap input field and button in FlowLayout panel
    JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
    inputPanel.add(inputField);
    inputPanel.add(sendButton);

    panel.add(centerPanel, BorderLayout.CENTER);
    panel.add(inputPanel, BorderLayout.SOUTH);

    ActionListener sendAction = e -> sendMessage("Server", inputField.getText(), Color.WHITE, new Color(0, 128, 0), true);
    inputField.addActionListener(sendAction);
    sendButton.addActionListener(sendAction);
}



    private void sendMessage(String sender, String message, Color textColor, Color bubbleColor, boolean rightAlign) {
        if (message.trim().isEmpty() || out == null) return;
        appendMessage(sender + ": " + message, textColor, bubbleColor, rightAlign);
        out.println(message);
        inputField.setText("");
    }

    private void appendMessage(String msg, Color textColor, Color bubbleColor, boolean rightAlign) {
        try {
            StyledDocument doc = chatPane.getStyledDocument();
            SimpleAttributeSet attr = new SimpleAttributeSet();
            StyleConstants.setForeground(attr, textColor);
            StyleConstants.setBackground(attr, bubbleColor);
            StyleConstants.setAlignment(attr, rightAlign ? StyleConstants.ALIGN_RIGHT : StyleConstants.ALIGN_LEFT);
            int start = doc.getLength();
            doc.insertString(start, msg + "\n", attr);
            doc.setParagraphAttributes(start, msg.length(), attr, false);
            chatPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void startServer() {
        new Thread(() -> {
            try {
                serverSocket = new ServerSocket(5000);
                appendMessage("Server started... Waiting for client...", Color.BLACK, chatPane.getBackground(), true);

                socket = serverSocket.accept();
                appendMessage("Client connected!", Color.BLACK, chatPane.getBackground(), true);

                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                String msg;
                while ((msg = in.readLine()) != null) {
                    appendMessage("Client: " + msg, Color.WHITE, new Color(70, 130, 180), false);
                }
            } catch (Exception e) {
                appendMessage("Connection closed.", Color.RED, chatPane.getBackground(), true);
            }
        }).start();
    }
}

// ------------------ CLIENT ------------------
class ChatClient {
    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;

    private JTextPane chatPane;
    private JTextField inputField;
    private JButton sendButton;

    private JPanel panel;

    public ChatClient() {
        setupGUI();
        connectToServer();
    }

    public JPanel getPanel() {
        return panel;
    }
private void setupGUI() {
    panel = new JPanel(new BorderLayout(5, 5));
    panel.setBorder(BorderFactory.createTitledBorder("Client Chat"));

    chatPane = new JTextPane();
    chatPane.setEditable(false);
    chatPane.setBackground(new Color(230, 230, 250));


    // Center chat area with reduced width
    JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
    JScrollPane scrollPane = new JScrollPane(chatPane);
    scrollPane.setPreferredSize(new Dimension(570, 300)); // chat area width
    centerPanel.add(scrollPane);

    // Input field
    inputField = new JTextField();
    inputField.setBackground(new Color(200, 255, 255));
    inputField.setPreferredSize(new Dimension(370, 27)); // max width 400px

    sendButton = new JButton("Send");
    sendButton.setBackground(new Color(0, 0, 255));
    sendButton.setForeground(Color.WHITE);

    // Wrap input field and button in FlowLayout panel
    JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
    inputPanel.add(inputField);
    inputPanel.add(sendButton);

    panel.add(centerPanel, BorderLayout.CENTER);
    panel.add(inputPanel, BorderLayout.SOUTH);

    ActionListener sendAction = e -> sendMessage("Client", inputField.getText(), Color.WHITE, new Color(0, 102, 204), true);
    inputField.addActionListener(sendAction);
    sendButton.addActionListener(sendAction);
}


    private void sendMessage(String sender, String message, Color textColor, Color bubbleColor, boolean rightAlign) {
        if (message.trim().isEmpty() || out == null) return;
        appendMessage(sender + ": " + message, textColor, bubbleColor, rightAlign);
        out.println(message);
        inputField.setText("");
    }

    private void appendMessage(String msg, Color textColor, Color bubbleColor, boolean rightAlign) {
        try {
            StyledDocument doc = chatPane.getStyledDocument();
            SimpleAttributeSet attr = new SimpleAttributeSet();
            StyleConstants.setForeground(attr, textColor);
            StyleConstants.setBackground(attr, bubbleColor);
            StyleConstants.setAlignment(attr, rightAlign ? StyleConstants.ALIGN_RIGHT : StyleConstants.ALIGN_LEFT);
            int start = doc.getLength();
            doc.insertString(start, msg + "\n", attr);
            doc.setParagraphAttributes(start, msg.length(), attr, false);
            chatPane.setCaretPosition(doc.getLength());
        } catch (BadLocationException e) {
            e.printStackTrace();
        }
    }

    private void connectToServer() {
        new Thread(() -> {
            try {
                Thread.sleep(500); // wait a little for server to start
                socket = new Socket("localhost", 5000);
                appendMessage("Connected to server!", Color.BLACK, chatPane.getBackground(), true);

                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                String msg;
                while ((msg = in.readLine()) != null) {
                    appendMessage("Server: " + msg, Color.WHITE, new Color(34, 139, 34), false);
                }
            } catch (Exception e) {
                appendMessage("Unable to connect to server.", Color.RED, chatPane.getBackground(), true);
            }
        }).start();
    }
}

// ------------------ MAIN ------------------
public class ChatApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ChatServer server = new ChatServer();
            ChatClient client = new ChatClient();

            JFrame frame = new JFrame("Chat App - One Window");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 800);
            frame.setLayout(new GridLayout(2, 1, 10, 10)); // top and bottom

            frame.add(server.getPanel()); // server at top
            frame.add(client.getPanel()); // client at bottom

            frame.setVisible(true);
        });
    }
}