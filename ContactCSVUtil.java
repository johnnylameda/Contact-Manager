import java.io.*;
import java.util.*;

public class ContactCSVUtil {
// define where the data is stored so dyan nasasave yung contact naten 
    private static final String FILE_NAME = "contacts.csv";

    // Dito viceversa, yung laman ng csv is binabasa niya para malagay sa mismong bst naten
    public static void loadFromCSV(ContactBST bst) {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;
// kung di existing yung  csv, ignore niya yung case 
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            br.readLine(); 
// skip header, since sa taas ng csv file merong declaration ng name,phone at email ang trabaho nito is iignore yon at di itreat as data 

            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length >= 2) {
                    String name = parts[0].trim();
                    String phone = parts[1].trim();
                    String email = parts.length > 2 ? parts[2].trim() : "";
                    bst.insert(new Contact(name, phone, email)); // dito ilalagay yung data sa csv papunta sa bst naten and since auto sort ang bst kahit iclose and open ang program, nakasort na agad yung mga data 
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Save BST to CSV
    public static void saveToCSV(ContactBST bst) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            pw.println("name,phone,email");
            writeInOrder(bst.root, pw);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void writeInOrder(ContactNode node, PrintWriter pw) {
        if (node == null) return;
        writeInOrder(node.left, pw);
        Contact c = node.data;
        pw.println(c.name + "," + c.phone + "," + c.email);
        writeInOrder(node.right, pw);
    }
}
