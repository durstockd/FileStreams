import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.io.RandomAccessFile;

public class RandProductSearch extends JFrame implements ActionListener {
    private JTextField searchField;
    private JButton searchButton;
    private JButton quitButton;
    private JTextArea resultsArea;

    public RandProductSearch() {
        super("RandProductSearch");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel top = new JPanel(new BorderLayout());
        searchField = new JTextField();
        searchButton = new JButton("Search");
        quitButton = new JButton("Quit");

        top.add(new JLabel("Partial Name:"), BorderLayout.WEST);
        top.add(searchField, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.add(searchButton);
        buttons.add(quitButton);
        top.add(buttons, BorderLayout.EAST);

        add(top, BorderLayout.NORTH);

        resultsArea = new JTextArea(15, 40);
        resultsArea.setEditable(false);
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);

        searchButton.addActionListener(this);
        quitButton.addActionListener(this);

        pack();
        setLocationRelativeTo(null);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();
        if (src == searchButton) {
            doSearch();
        } else if (src == quitButton) {
            System.exit(0);
        }
    }

    private void doSearch() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            return;
        }
        resultsArea.setText("");

        try (RandomAccessFile file = new RandomAccessFile("products.dat", "r")) {
            long records = file.length() / Product.RECORD_SIZE;
            for (int i = 0; i < records; i++) {
                file.seek((long) i * Product.RECORD_SIZE);
                Product p = Product.readRandom(file);
                if (p.getName().toLowerCase().contains(query)) {
                    resultsArea.append(p.toString());
                    resultsArea.append("\n");
                }
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error reading file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RandProductSearch().setVisible(true);
        });
    }
}