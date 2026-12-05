package expensetracker;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ExpenseTrackerGUI extends JFrame {
    private static final String FILE_NAME = "expenses.csv";
    private static final String BUDGET_FILE = "budget.txt";

    private List<Expense> expenses;
    private double monthlyBudget;

    private JTextField amountField;
    private JComboBox<String> categoryBox;
    private JTextField noteField;
    private DefaultTableModel tableModel;
    private JTable expenseTable;
    private JLabel summaryLabel;

    public ExpenseTrackerGUI() {
        expenses = loadExpenses();
        monthlyBudget = loadBudget();

        setTitle("Student Expense & Budget Tracker");
        setIconImage(new ImageIcon("icon.png").getImage());
        setIconImage(createCustomIcon());
        setSize(700, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- TOP PANEL: Add Expense Form ---
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add New Expense"));

        amountField = new JTextField(8);
        String[] categories = {"Food", "Transport", "Airtime", "Rent", "Other"};
        categoryBox = new JComboBox<>(categories);
        categoryBox.setEditable(true);
        noteField = new JTextField(14);
        JButton addButton = new JButton("Add Expense");

        inputPanel.add(new JLabel("Amount (KES):"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Note:"));
        inputPanel.add(noteField);
        inputPanel.add(addButton);

        add(inputPanel, BorderLayout.NORTH);

        // --- CENTER PANEL: Expense History Table ---
        String[] columns = {"Date", "Amount (KES)", "Category", "Note"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        expenseTable = new JTable(tableModel);
        expenseTable.setRowHeight(24);
        add(new JScrollPane(expenseTable), BorderLayout.CENTER);

        // --- BOTTOM PANEL: Budget Summary & Action Buttons ---
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));

        summaryLabel = new JLabel();
        summaryLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        bottomPanel.add(summaryLabel, BorderLayout.WEST);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton budgetButton = new JButton("Set Budget");
        JButton deleteButton = new JButton("Delete Selected");
        buttonPanel.add(budgetButton);
        buttonPanel.add(deleteButton);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);
       JButton categoryButton = new JButton("Category Summary");
buttonPanel.add(categoryButton);
categoryButton.addActionListener(e -> showCategorySummary());


        // --- BUTTON ACTIONS ---
        addButton.addActionListener(e -> addExpense());
        deleteButton.addActionListener(e -> deleteSelectedExpense());
        budgetButton.addActionListener(e -> updateBudget());

        refreshTableAndSummary();
    }

    private void addExpense() {
        try {
            double amount = Double.parseDouble(amountField.getText().trim());
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than 0.", "Invalid Input", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String category = categoryBox.getSelectedItem().toString().trim().replace(",", ";");
            String note = noteField.getText().trim().replace(",", ";");

            if (category.isEmpty() || note.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Category and Note cannot be empty.", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Expense newExpense = new Expense(LocalDate.now(), amount, category, note);
            expenses.add(newExpense);
            appendExpense(newExpense);

            amountField.setText("");
            noteField.setText("");
            refreshTableAndSummary();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number for Amount.", "Invalid Number", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedExpense() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Click a row in the table first to delete it.", "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        expenses.remove(selectedRow);
        rewriteAllExpenses(expenses);
        refreshTableAndSummary();
    }

    private void updateBudget() {
        String input = JOptionPane.showInputDialog(this, "Enter new monthly budget (KES):", monthlyBudget);
        if (input != null && !input.trim().isEmpty()) {
            try {
                double newBudget = Double.parseDouble(input.trim());
                if (newBudget > 0) {
                    monthlyBudget = newBudget;
                    saveBudget(monthlyBudget);
                    refreshTableAndSummary();
                } else {
                    JOptionPane.showMessageDialog(this, "Budget must be greater than 0.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid number entered.");
            }
        }
    }
    private void showCategorySummary() {
    Map<String, Double> totals = new LinkedHashMap<>();
    for (Expense item : expenses) {
        String key = item.getCategory().toUpperCase();
        totals.put(key, totals.getOrDefault(key, 0.0) + item.getAmount());
    }
    if (totals.isEmpty()) {
        JOptionPane.showMessageDialog(this, "No expenses recorded yet.");
        return;
    }
    StringBuilder sb = new StringBuilder("--- Spending by Category ---\n\n");
    for (Map.Entry<String, Double> entry : totals.entrySet()) {
        sb.append(String.format("%-12s : KES %.2f%n", entry.getKey(), entry.getValue()));
    }
    JOptionPane.showMessageDialog(this, sb.toString(), "Category Breakdown", JOptionPane.INFORMATION_MESSAGE);
}


    private void refreshTableAndSummary() {
        tableModel.setRowCount(0);
        double total = 0;

        for (Expense item : expenses) {
            total += item.getAmount();
            tableModel.addRow(new Object[]{
                item.getDate(),
                String.format("%.2f", item.getAmount()),
                item.getCategory(),
                item.getNote()
            });
        }

        double remaining = monthlyBudget - total;
        String status = String.format("Spent: KES %.2f / %.2f  |  Remaining: KES %.2f", total, monthlyBudget, remaining);

        if (total >= monthlyBudget * 0.8) {
            summaryLabel.setForeground(Color.RED);
            status += "  (80%+ ALERT!)";
        } else {
            summaryLabel.setForeground(new Color(0, 128, 0));
        }
        summaryLabel.setText(status);
    }

    private void appendExpense(Expense expense) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(expense.toCsv());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving file: " + e.getMessage());
        }
    }

    private void rewriteAllExpenses(List<Expense> list) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            for (Expense e : list) {
                out.println(e.toCsv());
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error updating file: " + e.getMessage());
        }
    }

    private List<Expense> loadExpenses() {
        List<Expense> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return list;

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",", 4);
                    if (parts.length == 4) {
                        list.add(new Expense(
                            LocalDate.parse(parts[0]),
                            Double.parseDouble(parts[1]),
                            parts[2],
                            parts[3]
                        ));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading expenses: " + e.getMessage());
        }
        return list;
    }

    private void saveBudget(double budget) {
        try (PrintWriter out = new PrintWriter(new FileWriter(BUDGET_FILE))) {
            out.println(budget);
        } catch (IOException e) {
            System.out.println("Error saving budget: " + e.getMessage());
        }
    }

    private double loadBudget() {
        File file = new File(BUDGET_FILE);
        if (!file.exists()) return 10000.0;
        try (Scanner sc = new Scanner(file)) {
            if (sc.hasNextLine()) {
                return Double.parseDouble(sc.nextLine().trim());
            }
        } catch (Exception ignored) {}
        return 10000.0;
    }

    private Image createCustomIcon() {
    BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = img.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(16, 185, 129)); // Emerald green rounded square
    g.fillRoundRect(2, 2, 28, 28, 8, 8);
    g.setColor(Color.WHITE);
    g.setFont(new Font("Segoe UI", Font.BOLD, 16));
    g.drawString("ET", 11, 22); // Letter "K" for KES
    g.dispose();
    return img;
}
    
    public static void main(String[] args) {
        try {
            // Makes the app match your native Windows look instead of default Java
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            new ExpenseTrackerGUI().setVisible(true);
        });
    }
}
