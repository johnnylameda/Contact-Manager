import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LaunchPage implements ActionListener {

    // Initialize icons during declaration
    ImageIcon addIcon = new ImageIcon("contacts.png");
    ImageIcon viewIcon = new ImageIcon("phone-chat.png");
    ImageIcon exitIcon = new ImageIcon("cross.png");
    ImageIcon aboutIcon = new ImageIcon("info.png");

    JFrame frame = new JFrame();
    JButton addButton = new JButton("Add Contact");
    JButton viewButton = new JButton("View Contacts");
    JButton exitButton = new JButton("Exit");
    JButton aboutButton = new JButton("About");

    ContactBST bst;

    public LaunchPage() {
        bst = new ContactBST();
        ContactCSVUtil.loadFromCSV(bst);

        frame.setTitle("PIROLA Contact Manager");

        ImageIcon image = new ImageIcon("image.png");
        frame.setIconImage(image.getImage());

        // Gradient background panel
        GradientPanel bg = new GradientPanel();
        bg.setLayout(null);

        // Set button positions
        addButton.setBounds(100, 60, 200, 40);
        viewButton.setBounds(100, 120, 200, 40);
        exitButton.setBounds(100, 180, 200, 40);
        aboutButton.setBounds(300, 10, 90, 30); // Top-right

        // Resize icons
        addButton.setIcon(resizeIcon(addIcon, 20, 20));
        viewButton.setIcon(resizeIcon(viewIcon, 20, 20));
        exitButton.setIcon(resizeIcon(exitIcon, 20, 20));
        aboutButton.setIcon(resizeIcon(aboutIcon, 15, 15));

        // Align icons left
        addButton.setHorizontalAlignment(SwingConstants.LEFT);
        viewButton.setHorizontalAlignment(SwingConstants.LEFT);
        exitButton.setHorizontalAlignment(SwingConstants.LEFT);
         aboutButton.setHorizontalAlignment(SwingConstants.LEFT);

        // Action listeners
        addButton.addActionListener(this);
        viewButton.addActionListener(this);
        exitButton.addActionListener(this);
        aboutButton.addActionListener(this);

        // Add buttons
        bg.add(addButton);
        bg.add(viewButton);
        bg.add(exitButton);
        bg.add(aboutButton);

        frame.setContentPane(bg);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(420, 420);
        frame.setLayout(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }

    // Resize icon method
    private ImageIcon resizeIcon(ImageIcon icon, int w, int h) {
        Image scaled = icon.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    // Custom gradient background
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            int width = getWidth();
            int height = getHeight();

            float[] dist = {0.0f, 0.5f, 1.0f};
            Color[] colors = {
                new Color(148, 0, 211),
                new Color(0, 122, 255),
                new Color(255, 105, 180)
            };

            LinearGradientPaint gradient = new LinearGradientPaint(0, 0, width, height, dist, colors);
            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, width, height);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            new AddContacts(bst, frame);
        }
        if (e.getSource() == viewButton) {
            new ViewContacts(bst, frame);
        }
        if (e.getSource() == exitButton) {
            ContactCSVUtil.saveToCSV(bst);//kada exit is binabasa lahat ng existing na input data or contact 
            System.exit(0);
        }
        if (e.getSource() == aboutButton) {
            JOptionPane.showMessageDialog(frame, "This Contact Manager is created by BSCpE-2A students: Johnny Lameda, John Lloyd Pilarta, Mikko Rosario, under the supervision of Engineer Ravina", "About", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    public static void main(String[] args) {
        new LaunchPage();
    }
}


