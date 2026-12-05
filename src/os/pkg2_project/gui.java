
package os.pkg2_project;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.*;

public class gui {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            JFrame frame = new JFrame("Word Statistics");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(850, 500);
            frame.setLocationRelativeTo(null);

            // Main Panel
            JPanel main = new JPanel(new BorderLayout(10, 10));
            main.setBackground(new Color(245, 247, 250));
            main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            // Title
            JLabel title = new JLabel("Word Statistics");
            title.setFont(new Font("Arial", Font.BOLD, 22));
            title.setForeground(new Color(45, 65, 90));

            // Input Components
            JTextField pathField = new JTextField(25);
            JButton browseBtn = new JButton("Browse");
            JCheckBox subdirsBox = new JCheckBox("Include subdirectories");
            JButton startBtn = new JButton("Start Processing");

            // Button Styling
            browseBtn.setBackground(new Color(220, 230, 245));
            startBtn.setBackground(new Color(55, 110, 180));

            startBtn.setForeground(Color.WHITE);
            startBtn.setFocusPainted(false);
            browseBtn.setFocusPainted(false);

            // Top Panel
            JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            top.setBackground(Color.WHITE);

            top.add(new JLabel("Directory:"));
            top.add(pathField);
            top.add(browseBtn);
            top.add(subdirsBox);
            top.add(startBtn);

            // Header Panel
            JPanel header = new JPanel(new BorderLayout(5, 10));
            header.setBackground(new Color(245, 247, 250));
            header.add(title, BorderLayout.NORTH);
            header.add(top, BorderLayout.CENTER);

            // Table
            String[] cols = {
                "File", "#words", "#is", "#are",
                "#you", "Longest", "Shortest"
            };

            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            JTable table = new JTable(model);

            table.setRowHeight(28);
            table.setFont(new Font("Arial", Font.PLAIN, 13));
            table.setGridColor(new Color(230, 230, 230));
            table.setSelectionBackground(new Color(210, 225, 245));

            // Table Header
            JTableHeader tableHeader = table.getTableHeader();
            tableHeader.setFont(new Font("Arial", Font.BOLD, 13));
            tableHeader.setBackground(new Color(220, 230, 245));
            tableHeader.setPreferredSize(new Dimension(0, 32));

            // Scroll Pane
            JScrollPane scrollPane = new JScrollPane(table);

            // Status
            JLabel status = new JLabel("Ready");
            status.setFont(new Font("Arial", Font.PLAIN, 12));
            status.setForeground(Color.GRAY);

            // Browse Button
            browseBtn.addActionListener(e -> {

                JFileChooser chooser = new JFileChooser();
                chooser.setFileSelectionMode(
                    JFileChooser.DIRECTORIES_ONLY
                );

                if (chooser.showOpenDialog(frame)
                        == JFileChooser.APPROVE_OPTION) {

                    pathField.setText(
                        chooser.getSelectedFile().getAbsolutePath()
                    );

                    status.setText("Directory selected");
                }
            });

            // Start Button
            startBtn.addActionListener(e -> {

                String path = pathField.getText().trim();

                if (path.isEmpty()) {
                    JOptionPane.showMessageDialog(
                        frame, "Please select a directory!"
                    );
                    return;
                }

                status.setText("Ready to process files");

                // Processing logic goes here
            });

            // Add Components
            main.add(header, BorderLayout.NORTH);
            main.add(scrollPane, BorderLayout.CENTER);
            main.add(status, BorderLayout.SOUTH);

            frame.add(main);

            frame.setVisible(true);

        });
    }
}
