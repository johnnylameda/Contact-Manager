    import javax.swing.*;
    import java.awt.*;
    import java.awt.event.*;
    import java.awt.geom.RoundRectangle2D;
    import java.util.*;

    public class ViewContacts {
        JFrame frame;
        JScrollPane scrollPane;
        JPanel contentPanel;
        JPanel navPanel;  // container for A–Z navigation
        ContactBST bst;
        JFrame launchPage;
        Map<Character, Component> letterToComponent = new HashMap<>();
        JButton lastSelectedLetterButton = null;

        public ViewContacts(ContactBST bst, JFrame launchPage) {
            this.bst = bst;
            this.launchPage = launchPage;

            frame = new JFrame("View Contacts");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            BackgroundPanel bg = new BackgroundPanel();
            bg.setLayout(new BorderLayout());
            frame.setContentPane(bg);

            // Back button at top
            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.setOpaque(false);
            JButton backButton = createStyledButton("Back");
            backButton.addActionListener(e -> {
                frame.dispose();
                launchPage.setVisible(true);
            });
            topPanel.add(backButton, BorderLayout.LINE_END);
            bg.add(topPanel, BorderLayout.NORTH);

            // Navigation container panel for A–Z
           // Navigation container panel for A–Z
navPanel = new JPanel(new GridLayout(26, 1, 0, 0)); // no gaps
navPanel.setOpaque(true);
navPanel.setBackground(new Color(241, 241, 238)); // solid dark gray
navPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

// Create flat letter buttons
for (char c = 'A'; c <= 'Z'; c++) {
    final char letter = c;
    JButton btn = new JButton(String.valueOf(letter));
    btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
    btn.setForeground(Color.BLACK);
    btn.setFocusPainted(false);
    btn.setContentAreaFilled(false);
    btn.setBorderPainted(false);
    btn.setOpaque(false);

    // Action only — no hover effect
    btn.addActionListener(ev -> {
        scrollToLetter(letter);
        highlightSelectedLetter(btn); // keeps selected letter highlighted
    });

    navPanel.add(btn);
}
            bg.add(navPanel, BorderLayout.WEST);

            // Content panel
            contentPanel = new JPanel();
            contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
            contentPanel.setOpaque(false);
            contentPanel.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

            populatePanel(bst.root);

            scrollPane = new JScrollPane(contentPanel);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setBorder(null);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);

            bg.add(scrollPane, BorderLayout.CENTER);

            frame.setSize(600, 550);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        }

        private void highlightSelectedLetter(JButton btn) {
            if (lastSelectedLetterButton != null && lastSelectedLetterButton != btn) {
                lastSelectedLetterButton.setOpaque(false);
                lastSelectedLetterButton.setBackground(null);
                lastSelectedLetterButton.repaint();
            }
            lastSelectedLetterButton = btn;
            btn.setOpaque(true);
            btn.setBackground(new Color(255, 200, 200, 120));
            btn.repaint();
        }

        private void populatePanel(ContactNode node) {
            if (node == null) return;
            populatePanel(node.left);
            addContactEntry(node.data);
            populatePanel(node.right);
        }

       private void addContactEntry(Contact data) {
    // Container panel for the contact
    JPanel entry = new JPanel(new GridBagLayout());
    entry.setBackground(new Color(255, 255, 255, 200)); // container color
    entry.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
    entry.setAlignmentX(Component.LEFT_ALIGNMENT);

    GridBagConstraints gbc = new GridBagConstraints();
    gbc.anchor = GridBagConstraints.WEST;
    gbc.insets = new Insets(5, 10, 5, 10);

    // Contact info label
    gbc.gridx = 0;
    gbc.gridy = 0;
    JLabel lbl = new JLabel(
        data.name
        + " | " + data.phone
        + (data.email != null && !data.email.isEmpty() ? " | " + data.email : "")
    );
    lbl.setForeground(Color.BLACK);
    lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    entry.add(lbl, gbc);

    // Delete button
    gbc.gridx = 1;
    gbc.anchor = GridBagConstraints.EAST;
    JButton deleteBtn = new JButton("Delete");
    deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    deleteBtn.setForeground(Color.WHITE);
    deleteBtn.setBackground(new Color(200, 50, 50));
    deleteBtn.setFocusPainted(false);
    deleteBtn.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
    deleteBtn.setOpaque(true);

    deleteBtn.addActionListener(e -> {
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Are you sure you want to delete this contact?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            bst.delete(data.name); // <-- remove from BST

            ContactCSVUtil.saveToCSV(bst); //kada delete is nasasave na agad yung contact para maensure na encrypted  sa file lahat ng changes 

            contentPanel.remove(entry); // reremove sa GUI
            contentPanel.revalidate();
            contentPanel.repaint();
        }
    });

    entry.add(deleteBtn, gbc);

    // Container size & spacing
    entry.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
    entry.setPreferredSize(new Dimension(0, 50));

    contentPanel.add(entry);
    contentPanel.add(Box.createRigidArea(new Dimension(0, 8)));

    // Map first letter for scrolling
    if (data.name != null && !data.name.isEmpty()) {
        char first = Character.toUpperCase(data.name.charAt(0));
        letterToComponent.putIfAbsent(first, entry);
    }
}


        private void scrollToLetter(char letter) {
            Component comp = letterToComponent.get(letter);
            if (comp != null) {
                ((JComponent) comp).scrollRectToVisible(comp.getBounds());
            } else {
                // Optionally find next letter, or show message
                JOptionPane.showMessageDialog(frame,
                    "No contacts starting with " + letter);
            }
        }

        private JButton createStyledButton(String text) {
            JButton btn = new JButton(text) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                        RenderingHints.VALUE_ANTIALIAS_ON);
                    GradientPaint gp = new GradientPaint(
                        0, 0, new Color(255, 160, 190),
                        0, getHeight(), new Color(200, 80, 200)
                    );
                    g2.setPaint(gp);
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                    super.paintComponent(g);
                }
            };
            btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
            btn.setForeground(Color.WHITE);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);
            btn.setOpaque(false);
            btn.setPreferredSize(new Dimension(100, 35));
            return btn;
        }

        class BackgroundPanel extends JPanel {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                int w = getWidth(), h = getHeight();
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(255, 120, 170),
                    w, h, new Color(90, 0, 160)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);
            }
        }
    }
