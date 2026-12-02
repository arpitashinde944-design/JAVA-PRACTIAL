import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class StudentResultApp extends JFrame {

    private static class StudentRecord {
        String rollNo;
        String name;
        double[] marks; // 5 subjects, each out of 100
        double total;
        double percentage;
        String grade;
        double cgpa;
        int rank;

        StudentRecord(String rollNo, String name, double[] marks) {
            this.rollNo = rollNo;
            this.name = name;
            this.marks = marks;
            calculateMetrics();
        }

        private void calculateMetrics() {
            double sum = 0;
            for (double m : marks) {
                sum += m;
            }
            this.total = sum;
            this.percentage = sum / marks.length;
            this.cgpa = Math.min(10.0, Math.round((this.percentage / 9.5) * 100.0) / 100.0);
            this.grade = determineGrade(this.percentage);
        }

        private String determineGrade(double pct) {
            if (pct >= 90) return "A+";
            if (pct >= 80) return "A";
            if (pct >= 70) return "B+";
            if (pct >= 60) return "B";
            if (pct >= 50) return "C";
            if (pct >= 40) return "D";
            return "F";
        }
    }

    private final JTextField rollField = new JTextField(12);
    private final JTextField nameField = new JTextField(18);
    private final JTextField[] subjectFields = new JTextField[5];
    private final String[] subjectNames = {
            "Mathematics", "Physics", "Chemistry", "Computer Science", "English"
    };

    private final List<StudentRecord> records = new ArrayList<>();
    private final DefaultTableModel tableModel;
    private static final String OUTPUT_FILE = "report_cards.txt";

    public StudentResultApp() {
        setTitle("Student Result Processing System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Input Panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Enter Student Marks (Out of 100 per subject)"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Roll No:"), gbc);
        gbc.gridx = 1;
        inputPanel.add(rollField, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 3;
        inputPanel.add(nameField, gbc);

        for (int i = 0; i < subjectNames.length; i++) {
            int row = 1 + (i / 2);
            int col = (i % 2) * 2;
            gbc.gridx = col; gbc.gridy = row;
            inputPanel.add(new JLabel(subjectNames[i] + ":"), gbc);

            subjectFields[i] = new JTextField(8);
            gbc.gridx = col + 1;
            inputPanel.add(subjectFields[i], gbc);
        }

        // Action Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        JButton addButton = new JButton("Add & Calculate");
        JButton clearButton = new JButton("Clear Fields");
        JButton saveButton = new JButton("Save Report Cards to File");

        addButton.addActionListener(e -> handleAddStudent());
        clearButton.addActionListener(e -> clearFields());
        saveButton.addActionListener(e -> saveReportCardsToFile());

        buttonPanel.add(addButton);
        buttonPanel.add(clearButton);
        buttonPanel.add(saveButton);

        JPanel topContainer = new JPanel(new BorderLayout());
        topContainer.add(inputPanel, BorderLayout.CENTER);
        topContainer.add(buttonPanel, BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Center Table Panel
        String[] columns = {
                "Rank", "Roll No", "Name", "Total (500)", "Percentage", "CGPA", "Grade"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable resultTable = new JTable(tableModel);
        resultTable.setRowHeight(24);
        resultTable.setAutoCreateRowSorter(false);
        add(new JScrollPane(resultTable), BorderLayout.CENTER);
    }

    private void handleAddStudent() {
        String roll = rollField.getText().trim();
        String name = nameField.getText().trim();

        if (roll.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Roll No and Student Name.",
                    "Missing Details", JOptionPane.WARNING_MESSAGE);
            return;
        }

        double[] marks = new double[subjectFields.length];
        for (int i = 0; i < subjectFields.length; i++) {
            String text = subjectFields[i].getText().trim();
            try {
                double val = Double.parseDouble(text);
                if (val < 0 || val > 100) {
                    JOptionPane.showMessageDialog(this,
                            subjectNames[i] + " marks must be between 0 and 100.",
                            "Invalid Marks", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                marks[i] = val;
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Enter a valid numeric mark for " + subjectNames[i] + ".",
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        records.add(new StudentRecord(roll, name, marks));
        recalculateRanksAndRefreshTable();
        clearFields();
    }

    private void recalculateRanksAndRefreshTable() {
        // Sort descending by total marks to assign standard competition ranks (1, 2, 2, 4...)
        records.sort(Comparator.comparingDouble((StudentRecord r) -> r.total).reversed());

        for (int i = 0; i < records.size(); i++) {
            if (i > 0 && Double.compare(records.get(i).total, records.get(i - 1).total) == 0) {
                records.get(i).rank = records.get(i - 1).rank;
            } else {
                records.get(i).rank = i + 1;
            }
        }

        tableModel.setRowCount(0);
        for (StudentRecord r : records) {
            tableModel.addRow(new Object[]{
                    r.rank,
                    r.rollNo,
                    r.name,
                    String.format("%.1f", r.total),
                    String.format("%.2f%%", r.percentage),
                    String.format("%.2f", r.cgpa),
                    r.grade
            });
        }
    }

    private void saveReportCardsToFile() {
        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No student records to save.",
                    "Empty List", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm:ss"));

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(OUTPUT_FILE))) {
            writer.write("=========================================================");
            writer.newLine();
            writer.write("               STUDENT REPORT CARDS");
            writer.newLine();
            writer.write("Generated On: " + timestamp);
            writer.newLine();
            writer.write("=========================================================");
            writer.newLine();
            writer.newLine();

            for (StudentRecord r : records) {
                writer.write("Rank       : #" + r.rank);
                writer.newLine();
                writer.write("Roll No    : " + r.rollNo);
                writer.newLine();
                writer.write("Name       : " + r.name);
                writer.newLine();
                writer.write("Subjects   :");
                writer.newLine();
                for (int i = 0; i < subjectNames.length; i++) {
                    writer.write(String.format("  - %-18s : %.1f / 100", subjectNames[i], r.marks[i]));
                    writer.newLine();
                }
                writer.write(String.format("Total Marks: %.1f / %.1f", r.total, subjectNames.length * 100.0));
                writer.newLine();
                writer.write(String.format("Percentage : %.2f%%", r.percentage));
                writer.newLine();
                writer.write(String.format("CGPA       : %.2f / 10.00", r.cgpa));
                writer.newLine();
                writer.write("Grade      : " + r.grade);
                writer.newLine();
                writer.write("---------------------------------------------------------");
                writer.newLine();
                writer.newLine();
            }

            JOptionPane.showMessageDialog(this,
                    "Report cards saved to " + OUTPUT_FILE,
                    "Export Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to write file: " + ex.getMessage(),
                    "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        rollField.setText("");
        nameField.setText("");
        for (JTextField field : subjectFields) {
            field.setText("");
        }
        rollField.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentResultApp().setVisible(true));
    }
}