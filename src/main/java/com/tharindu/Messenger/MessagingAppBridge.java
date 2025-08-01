package com.tharindu.Messenger;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Bridge Pattern: Implementor interface for sending messages
interface MessageSender {
    void sendMessage(String content);
}

// Concrete Implementors
class EmailSender implements MessageSender {
    @Override
    public void sendMessage(String content) {
        System.out.println("Email sent: " + content);
    }
}

class WhatsAppSender implements MessageSender {
    @Override
    public void sendMessage(String content) {
        System.out.println("WhatsApp message sent: " + content);
    }
}

class SMSSender implements MessageSender {
    @Override
    public void sendMessage(String content) {
        System.out.println("SMS sent: " + content);
    }
}

// Abstraction for Message
abstract class Message {
    protected MessageSender sender;

    public Message(MessageSender sender) {
        this.sender = sender;
    }

    public abstract void send(String content);
}

// Refined Abstractions
class TextMessage extends Message {
    public TextMessage(MessageSender sender) {
        super(sender);
    }

    @Override
    public void send(String content) {
        sender.sendMessage("[Text] " + content);
    }
}

class ImageMessage extends Message {
    public ImageMessage(MessageSender sender) {
        super(sender);
    }

    @Override
    public void send(String content) {
        sender.sendMessage("[Image] " + content);
    }
}

class AudioMessage extends Message {
    public AudioMessage(MessageSender sender) {
        super(sender);
    }

    @Override
    public void send(String content) {
        sender.sendMessage("[Audio] " + content);
    }
}

class Ball {
    Image img;
    double x, y;
    double vx, vy;
    int size = 50;

    Ball(Image img, double startX, double startY) {
        this.img = img;
        this.x = startX;
        this.y = startY;
        this.vx = (Math.random() - 0.5) * 4;  // random horizontal speed
        this.vy = Math.random() * 2;          // small initial downward speed
    }
}

// GUI

public class MessagingAppBridge extends JFrame {
    private JComboBox<String> typeCombo;
    private JComboBox<String> channelCombo;
    private JTextField contentField;
    private JTextArea logArea;
    private final List<String> sendLog = new ArrayList<>();
    private final List<Ball> balls = new ArrayList<>();
    private BackgroundPanel bgPanel; // Reference to the background panel

    public MessagingAppBridge() {
        setTitle("Messaging Bridge");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        initComponents();

        Timer animationTimer = new Timer(16, e -> {
            updateBalls();
            bgPanel.repaint(); // repaint only the background panel where balls are drawn
        });
        animationTimer.start();
    }

    private void initComponents() {
        URL bgUrl = getClass().getClassLoader().getResource("whatsapp_bg.jpg");
        Image bgImg = (bgUrl != null) ? new ImageIcon(bgUrl).getImage() : null;
        bgPanel = new BackgroundPanel(bgImg, balls); // Pass balls to panel
        bgPanel.setLayout(new GridBagLayout());
        bgPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        setContentPane(bgPanel);

        Color waGreen = new Color(1, 45, 76);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.NORTH;

        // Title
        JLabel title = new JLabel("📱 WhatsApp Messaging Bridge");
        title.setFont(new Font("SansSerif", Font.BOLD, 36));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        bgPanel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel typeLabel = new JLabel("Message Type:");
        typeLabel.setFont(typeLabel.getFont().deriveFont(18f));
        typeLabel.setForeground(Color.WHITE);
        bgPanel.add(typeLabel, gbc);
        typeCombo = new JComboBox<>(new String[]{"Text", "Image", "Audio"});
        typeCombo.setFont(typeCombo.getFont().deriveFont(18f));
        gbc.gridx = 1;
        bgPanel.add(typeCombo, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel channelLabel = new JLabel("Channel Type:");
        channelLabel.setFont(channelLabel.getFont().deriveFont(18f));
        channelLabel.setForeground(Color.WHITE);
        bgPanel.add(channelLabel, gbc);
        channelCombo = new JComboBox<>(new String[]{"Email", "WhatsApp", "SMS"});
        channelCombo.setFont(channelCombo.getFont().deriveFont(18f));
        gbc.gridx = 1;
        bgPanel.add(channelCombo, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel contentLabel = new JLabel("Content Description:");
        contentLabel.setFont(contentLabel.getFont().deriveFont(18f));
        contentLabel.setForeground(Color.WHITE);
        bgPanel.add(contentLabel, gbc);
        contentField = new JTextField(30);
        contentField.setFont(contentField.getFont().deriveFont(18f));
        gbc.gridx = 1;
        bgPanel.add(contentField, gbc);

        JButton sendBtn = new JButton("🚀 Send Message");
        sendBtn.setFont(sendBtn.getFont().deriveFont(20f));
        sendBtn.setBackground(waGreen);
        sendBtn.setForeground(Color.WHITE);
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        bgPanel.add(sendBtn, gbc);
        sendBtn.addActionListener(this::onSend);

        // Report button
        JButton reportBtn = new JButton("📄 Generate Report");
        reportBtn.setFont(reportBtn.getFont().deriveFont(20f));
        reportBtn.setBackground(Color.DARK_GRAY);
        reportBtn.setForeground(Color.WHITE);
        gbc.gridy = 5;
        bgPanel.add(reportBtn, gbc);
        reportBtn.addActionListener(e -> showReport());

        logArea = new JTextArea(15, 70);
        logArea.setEditable(false);
        logArea.setOpaque(false); // allow transparent background
        logArea.setBackground(new Color(0, 0, 0, 194)); // translucent black
        logArea.setForeground(new Color(61, 255, 61));
        logArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));

        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setPreferredSize(new Dimension(800, 300));
        logScroll.setOpaque(false);
        logScroll.getViewport().setOpaque(false);

        gbc.gridy = 6;
        gbc.insets = new Insets(20, 10, 10, 10);
        bgPanel.add(logScroll, gbc);
    }

    private void onSend(ActionEvent e) {
        String type = (String) typeCombo.getSelectedItem();
        String channel = (String) channelCombo.getSelectedItem();
        String content = contentField.getText();
        Message message = getMessage(channel, type);

        message.send(content);
        String logEntry = String.format("[%s -> %s] %s", type, channel, content);
        sendLog.add(logEntry);
        logArea.append(logEntry + "\n");
        contentField.setText("");

        assert channel != null;
        Image img = loadLogoForChannel(channel);
        int startX = new Random().nextInt(getWidth() - 100) + 50;
        balls.add(new Ball(img, startX, 0));

        if (balls.size() > 20) {
            balls.subList(0, 5).clear();
        }
    }

    private void updateBalls() {
        int floor = getHeight() - 100;
        for (Ball b : balls) {
            b.vy += 0.5;
            b.x += b.vx;
            b.y += b.vy;
            if (b.y > floor) {
                b.y = floor;
                b.vy *= -0.6;
            }
        }
    }

    private Image loadLogoForChannel(String channel) {
        String path;
        switch (channel) {
            case "Email":
                path = "email_logo.png";
                break;
            case "SMS":
                path = "sms_logo.png";
                break;
            default:
                path = "whatsapp_logo.png";
                break;
        }
        URL url = getClass().getClassLoader().getResource(path);
        if (url == null) {
            System.out.println("⚠️ Could not load image for: " + path);
            return null;
        }
        return new ImageIcon(url).getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
    }

    private Message getMessage(String channel, String type) {
        MessageSender sender;
        if ("Email".equals(channel)) {
            sender = new EmailSender();
        } else if ("SMS".equals(channel)) {
            sender = new SMSSender();
        } else {
            sender = new WhatsAppSender();
        }

        Message message;
        if ("Image".equals(type)) {
            message = new ImageMessage(sender);
        } else if ("Audio".equals(type)) {
            message = new AudioMessage(sender);
        } else {
            message = new TextMessage(sender);
        }
        return message;
    }

    private void showReport() {
        JTextArea report = new JTextArea(15, 40);
        sendLog.forEach(entry -> report.append(entry + "\n"));
        report.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(report),
                "Message Transfer Report", JOptionPane.INFORMATION_MESSAGE);
    }

    // Updated BackgroundPanel class to render balls
    static class BackgroundPanel extends JPanel {
        private final Image background;
        private final List<Ball> balls;

        public BackgroundPanel(Image img, List<Ball> balls) {
            this.background = img;
            this.balls = balls;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (background != null)
                g.drawImage(background, 0, 0, getWidth(), getHeight(), this);

            if (balls != null) {
                for (Ball b : balls) {
                    if (b.img != null) {
                        g.drawImage(b.img, (int) b.x, (int) b.y, b.size, b.size, this);
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MessagingAppBridge app = new MessagingAppBridge();
            app.setVisible(true);
        });
    }
}
