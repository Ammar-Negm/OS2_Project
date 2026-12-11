package os.pkg2_project;

import java.awt.*;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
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

            // Directory totals (updated in real time)
            final String EMPTY_SUMMARY = "Directory totals: -";
            JLabel summary = new JLabel(EMPTY_SUMMARY);
            summary.setFont(new Font("Arial", Font.BOLD, 13));
            summary.setForeground(new Color(45, 65, 90));

            // Status
            JLabel status = new JLabel("Ready");
            status.setFont(new Font("Arial", Font.PLAIN, 12));
            status.setForeground(Color.GRAY);

            JPanel bottom = new JPanel(new BorderLayout(0, 6));
            bottom.setOpaque(false);
            bottom.add(summary, BorderLayout.NORTH);
            bottom.add(status, BorderLayout.SOUTH);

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

                Path dir;
                try {
                    dir = Path.of(path);
                } catch (InvalidPathException ex) {
                    JOptionPane.showMessageDialog(frame, "Invalid path!");
                    return;
                }
                if (!Files.isDirectory(dir)) {
                    JOptionPane.showMessageDialog(
                        frame, "This is not a valid directory!"
                    );
                    return;
                }

                // Reset the UI for a new run
                model.setRowCount(0);
                summary.setText(EMPTY_SUMMARY);
                status.setText("Scanning...");
                startBtn.setEnabled(false);
                browseBtn.setEnabled(false);

                final long startTime = System.nanoTime();

                // file name -> table rows still waiting for their result
                // (a name can repeat in different subdirectories). Only touched on the EDT.
                final Map<String, Deque<Integer>> pendingRows = new HashMap<>();

                // The callbacks below run on the worker threads, so every GUI
                // change goes through SwingUtilities.invokeLater.
                StatsListener listener = new StatsListener() {

                    @Override
                    public void onFileDiscovered(String fileName) {
                        SwingUtilities.invokeLater(() -> {
                            int row = model.getRowCount();
                            model.addRow(new Object[]{
                                fileName, "...", "...", "...", "...", "...", "..."
                            });
                            pendingRows.computeIfAbsent(fileName, k -> new ArrayDeque<>()).add(row);
                            status.setText("Processing... (" + (row + 1) + " file(s) found)");
                        });
                    }

                    @Override
                    public void onFileDone(FileStats fs, DirectoryStats.Snapshot snap) {
                        SwingUtilities.invokeLater(() -> {
                            Deque<Integer> rows = pendingRows.get(fs.getFileName());
                            Integer row = (rows == null) ? null : rows.poll();
                            if (row == null) {
                                // should not happen, but never lose a result
                                row = model.getRowCount();
                                model.addRow(new Object[7]);
                            }
                            model.setValueAt(fs.getFileName(), row, 0);
                            model.setValueAt(fs.getWords(), row, 1);
                            model.setValueAt(fs.getIsCount(), row, 2);
                            model.setValueAt(fs.getAreCount(), row, 3);
                            model.setValueAt(fs.getYouCount(), row, 4);
                            model.setValueAt(fs.getLongest(), row, 5);
                            model.setValueAt(fs.getShortest(), row, 6);
                            summary.setText(formatSummary(snap));
                        });
                    }

                    @Override
                    public void onAllDone(DirectoryStats.Snapshot finalSnap) {
                        SwingUtilities.invokeLater(() -> {
                            // rows that never got a result (file could not be read)
                            for (Deque<Integer> rows : pendingRows.values()) {
                                for (int row : rows) {
                                    for (int col = 1; col < 7; col++) {
                                        model.setValueAt("failed", row, col);
                                    }
                                }
                            }
                            summary.setText(formatSummary(finalSnap));
                            long ms = (System.nanoTime() - startTime) / 1_000_000;
                            if (model.getRowCount() == 0) {
                                status.setText("No text files found (" + ms + " ms)");
                            } else {
                                status.setText("Done: " + finalSnap.getFilesProcessed()
                                        + " file(s) processed in " + ms + " ms");
                            }
                            startBtn.setEnabled(true);
                            browseBtn.setEnabled(true);
                        });
                    }

                    @Override
                    public void onError(String message) {
                        SwingUtilities.invokeLater(() -> status.setText("Error: " + message));
                    }
                };

                new ProcessingManager(dir, subdirsBox.isSelected(), listener).start();
            });

            // Add Components
            main.add(header, BorderLayout.NORTH);
            main.add(scrollPane, BorderLayout.CENTER);
            main.add(bottom, BorderLayout.SOUTH);

            frame.add(main);

            frame.setVisible(true);

        });
    }

    private static String formatSummary(DirectoryStats.Snapshot s) {
        return "Directory totals:  files " + s.getFilesProcessed()
                + "  |  words " + s.getTotalWords()
                + "  |  is " + s.getTotalIs()
                + "  |  are " + s.getTotalAre()
                + "  |  you " + s.getTotalYou()
                + "  |  longest \"" + s.getLongestWord() + "\""
                + "  |  shortest \"" + s.getShortestWord() + "\"";
    }
}