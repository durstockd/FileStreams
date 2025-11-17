import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductMaker extends JFrame implements ActionListener {
    private JTextField nameField;
    private JTextField descField;
    private JTextField idField;
    private JTextField costField;
    private JTextField countField;
    private JButton addButton;
    private JButton quitButton;

    private RandomAccessFile file;
    private int count;

    public RandProductMaker() {
        super("RandProductMaker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 2));

        nameField = new JTextField();
        descField = new JTextField();
        idField = new JTextField();
        costField = new JTextField();
        countField = new JTextField();
        countField.setEditable(false);

        add(new JLabel("Name"));
        add(nameField);
        add(new JLabel("Description"));
        add(descField);
        add(new JLabel("ID"));
        add(idField);
        add(new JLabel("Cost"));
        add(costField);
        add(new JLabel("Record Count"));
        add(countField);

        addButton = new JButton("Add");
        quitButton = new JButton("Quit");
        add(addButton);
        add(quitButton);

        addButton.addActionListener(this);
        quitButton.addActionListener(this);

        try {
            file = new RandomAccessFile("products.dat", "rw");
            long length = file.length();
            count = (int) (length / Product.RECORD_SIZE);
            countField.setText(Integer.toString(count));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error opening file: " + e.getMessage());
            System.exit(1);
        }

        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == addButton) {
            addRecord();
        } else if (src == quitButton) {
            try {
                file.close();
            } catch (IOException ex) {
            }
            System.exit(0);
        }
    }

    private void addRecord() {
        String name = nameField.getText().trim();
        String desc = descField.getText().trim();
        String id = idField.getText().trim();
        String costText = costField.getText().trim();

        if (name.isEmpty() || id.isEmpty() || costText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name, ID, and Cost are required.");
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(costText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Cost must be a number.");
            return;
        }

        try {
            Product p = new Product(name, desc, id, cost);
            file.seek(file.length());
            p.writeRandom(file);
            count++;
            countField.setText(Integer.toString(count));
            nameField.setText("");
            descField.setText("");
            idField.setText("");
            costField.setText("");
            nameField.requestFocus();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error writing record: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RandProductMaker().setVisible(true);
        });
    }
}