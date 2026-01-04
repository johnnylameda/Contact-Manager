import javax.swing.*;
import javax.swing.text.*; 

import java.awt.*;
    import java.awt.geom.*;

    class Contact {
        String name, phone, email;

        public Contact(String name, String phone, String email) {
            this.name = name;
            this.phone = phone;
            this.email = email;
        }
    }

    class ContactNode {
        Contact data;
        ContactNode left, right;

        public ContactNode(Contact data) {
            this.data = data;
            this.left = this.right = null;
        }
    }

    class ContactBST {
    ContactNode root;

    // Insert a new contact
    public void insert(Contact c) {
        root = insertRec(root, c);
    }

    private ContactNode insertRec(ContactNode node, Contact c) {
        if (node == null) return new ContactNode(c);

        if (c.name.compareToIgnoreCase(node.data.name) < 0) {
            node.left = insertRec(node.left, c);
        } else {
            node.right = insertRec(node.right, c);
        }

        return node;
    }

    // Delete a contact
    public void delete(String name) {
        root = deleteRec(root, name);
    }

    private ContactNode deleteRec(ContactNode node, String name) {
        if (node == null) return null;

        if (name.compareToIgnoreCase(node.data.name) < 0) {
            node.left = deleteRec(node.left, name);
        } else if (name.compareToIgnoreCase(node.data.name) > 0) {
            node.right = deleteRec(node.right, name);
        } else {
            // Node to delete found
            if (node.left == null) return node.right;
            if (node.right == null) return node.left;

            // Node with two children: get inorder successor
            ContactNode minNode = minValueNode(node.right);
            node.data = minNode.data;
            node.right = deleteRec(node.right, minNode.data.name);
        }

        return node;
    }

    private ContactNode minValueNode(ContactNode node) {
        ContactNode current = node;
        while (current.left != null) current = current.left;
        return current;
    }
}

    public class AddContacts {
        JFrame frame;
        JTextField nameField, phoneField, emailField;
        JButton saveButton, backButton;
        ContactBST bst;
        JFrame launchPage;

        public AddContacts(ContactBST bst, JFrame launchPage) {
            this.bst = bst;
            this.launchPage = launchPage;

            frame = new JFrame("Add Contact");
            frame.setSize(400, 350);
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setResizable(false);

            ImageIcon image = new ImageIcon("image.png");
            frame.setIconImage(image.getImage());

            BackgroundPanel bg = new BackgroundPanel();
            bg.setLayout(null);
            frame.setContentPane(bg);

            JLabel nameLabel = styledLabel("Name:");
            JLabel phoneLabel = styledLabel("Phone:");
            JLabel emailLabel = styledLabel("Email:");

            nameField = styledTextField();
            phoneField = styledTextField();
            emailField = styledTextField();

            setLettersOnly(nameField);
            setNumbersOnly(phoneField);

            saveButton = styledButton("Save");
            backButton = styledButton("Back");

            nameLabel.setBounds(40, 40, 100, 30);
            phoneLabel.setBounds(40, 90, 100, 30);
            emailLabel.setBounds(40, 140, 100, 30);

            nameField.setBounds(130, 40, 200, 32);
            phoneField.setBounds(130, 90, 200, 32);
            emailField.setBounds(130, 140, 200, 32);

            saveButton.setBounds(60, 220, 120, 40);
            backButton.setBounds(200, 220, 120, 40);

            frame.add(nameLabel);
            frame.add(phoneLabel);
            frame.add(emailLabel);
            frame.add(nameField);
            frame.add(phoneField);
            frame.add(emailField);
            frame.add(saveButton);
            frame.add(backButton);

            saveButton.addActionListener(e -> saveContact());
            backButton.addActionListener(e -> {
                frame.dispose();
                launchPage.setVisible(true);
            });

            frame.setVisible(true);
        }

        class BackgroundPanel extends JPanel {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;

                int w = getWidth();
                int h = getHeight();

                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(255, 120, 170),
                    w, h, new Color(90, 0, 160)
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, w, h);

                g2.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(new Color(255, 255, 255, 60));

                QuadCurve2D q1 = new QuadCurve2D.Float();
                q1.setCurve(-20, 50, w / 2, 0, w + 20, 80);
                g2.draw(q1);

                QuadCurve2D q2 = new QuadCurve2D.Float();
                q2.setCurve(-20, 140, w / 2, 80, w + 20, 160);
                g2.draw(q2);

                g2.setColor(new Color(255, 255, 255, 40));
                g2.fillOval(w - 120, 10, 100, 100);
                g2.fillOval(10, h - 120, 90, 90);
            }
        }

        private JLabel styledLabel(String text) {
            JLabel lbl = new JLabel(text);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
            lbl.setForeground(Color.WHITE);
            lbl.setOpaque(false);
            return lbl;
        }

        private JTextField styledTextField() {
            JTextField tf = new JTextField() {
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    setOpaque(false);
                }

                protected void paintBorder(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(new Color(255, 255, 255, 180));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                }
            };
            tf.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            tf.setOpaque(false);
            tf.setForeground(Color.WHITE);
            tf.setCaretColor(Color.WHITE);
            tf.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            return tf;
        }

        private JButton styledButton(String text) {
            JButton btn = new JButton(text) {
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g;

                    GradientPaint gp = new GradientPaint(
                        0, 0, new Color(255, 160, 190),
                        0, getHeight(), new Color(200, 80, 200)
                    );
                    g2.setPaint(gp);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                    super.paintComponent(g);
                }
            };

            btn.setFont(new Font("Segoe UI", Font.BOLD, 15));
            btn.setForeground(Color.WHITE);
            btn.setContentAreaFilled(false);
            btn.setFocusPainted(false);
            btn.setBorderPainted(false);

            return btn;
        }


private void setLettersOnly(JTextField tf) {
    ((AbstractDocument) tf.getDocument()).setDocumentFilter(new DocumentFilter() {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string.matches("[a-zA-Z ]+")) {
                super.insertString(fb, offset, string, attr);
            }
        }
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text.matches("[a-zA-Z ]+")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    });
}

//only digit input 
private void setNumbersOnly(JTextField tf) {
    ((AbstractDocument) tf.getDocument()).setDocumentFilter(new DocumentFilter() {
        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr) throws BadLocationException {
            if (string.matches("\\d+")) {
                super.insertString(fb, offset, string, attr);
            }
        }
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs) throws BadLocationException {
            if (text.matches("\\d+")) {
                super.replace(fb, offset, length, text, attrs);
            }
        }
    });
}


        public void saveContact() {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Name and Phone are required!",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Contact c = new Contact(name, phone, email);
            bst.insert(c);

            ContactCSVUtil.saveToCSV(bst);

            JOptionPane.showMessageDialog(frame, "Contact saved!");
            nameField.setText("");
            phoneField.setText("");
            emailField.setText("");
            
        }
    }
