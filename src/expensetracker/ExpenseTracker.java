package expensetracker;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

public class ExpenseTracker {
    static final String FILE_NAME = "expenses.csv";
    static final String BUDGET_FILE = "budget.txt";
    static double monthlyBudget = loadBudget();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Expense> expenses = loadExpenses();

        while (true) {
            System.out.println("\n=== STUDENT EXPENSE TRACKER ===");
            System.out.println("1. Add Expense");
            System.out.println("2. View Summary");
            System.out.println("3. Set Monthly Budget");
            System.out.println("4. Delete Expense");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    double amount = readValidAmount(scanner, "Enter amount (KES): ");
                    String category = readCleanText(scanner, "Category (Food, Transport, Airtime, Other): ");
                    String note = readCleanText(scanner, "Note: ");

                    Expense newExpense = new Expense(LocalDate.now(), amount, category, note);
                    expenses.add(newExpense);
                    appendExpense(newExpense);
                    System.out.println("Saved!");
                    break;

                case "2":
                    double total = 0;
                    Map<String, Double> categoryTotals = new LinkedHashMap<>();

                    System.out.println("\n--- Expense History ---");
                    for (Expense item : expenses) {
                        total += item.getAmount();
                        System.out.println(item);

                        String catKey = item.getCategory().toUpperCase();
                        categoryTotals.put(catKey, categoryTotals.getOrDefault(catKey, 0.0) + item.getAmount());
                    }

                    System.out.println("\n--- Spending by Category ---");
                    for (Map.Entry<String, Double> entry : categoryTotals.entrySet()) {
                        System.out.printf("%-12s : KES %.2f%n", entry.getKey(), entry.getValue());
                    }

                    double remaining = monthlyBudget - total;
                    System.out.printf("\nTotal Spent: KES %.2f / %.2f%n", total, monthlyBudget);
                    System.out.printf("Remaining:   KES %.2f%n", remaining);
                    if (total >= monthlyBudget * 0.8) {
                        System.out.println("ALERT: You have used 80% or more of your budget!");
                    }
                    break;

                case "3":
                    monthlyBudget = readValidAmount(scanner, "Enter new monthly budget (KES): ");
                    saveBudget(monthlyBudget);
                    System.out.println("Budget updated and saved!");
                    break;

                case "4":
                    if (expenses.isEmpty()) {
                        System.out.println("No expenses to delete.");
                        break;
                    }
                    System.out.println("\n--- Select Expense to Delete ---");
                    for (int i = 0; i < expenses.size(); i++) {
                        System.out.println((i + 1) + ". " + expenses.get(i));
                    }
                    int index = readValidIndex(scanner, "Enter number to delete (or 0 to cancel): ", expenses.size());
                    if (index == 0) {
                        System.out.println("Cancelled.");
                    } else {
                        Expense removed = expenses.remove(index - 1);
                        rewriteAllExpenses(expenses);
                        System.out.println("Deleted: " + removed.getNote());
                    }
                    break;

                case "5":
                    System.out.println("Goodbye!");
                    return;

                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }

    static double readValidAmount(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim());
                if (val > 0) return val;
                System.out.println("Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Invalid number. Please enter digits only (e.g., 250).");
            }
        }
    }

    static int readValidIndex(Scanner scanner, String prompt, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= 0 && val <= max) return val;
                System.out.println("Enter a number between 0 and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Enter a valid item number.");
            }
        }
    }

    static String readCleanText(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input.replace(",", ";");
            }
            System.out.println("This field cannot be empty.");
        }
    }

    static void appendExpense(Expense expense) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, true))) {
            out.println(expense.toCsv());
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }

    static void rewriteAllExpenses(List<Expense> expenses) {
        try (PrintWriter out = new PrintWriter(new FileWriter(FILE_NAME, false))) {
            for (Expense e : expenses) {
                out.println(e.toCsv());
            }
        } catch (IOException e) {
            System.out.println("Error updating file: " + e.getMessage());
        }
    }

    static List<Expense> loadExpenses() {
        List<Expense> list = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) return list;

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine();
                if (!line.trim().isEmpty()) {
                    String[] parts = line.split(",", 4);
                    if (parts.length == 4) {
                        LocalDate date = LocalDate.parse(parts[0]);
                        double amount = Double.parseDouble(parts[1]);
                        list.add(new Expense(date, amount, parts[2], parts[3]));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error loading file: " + e.getMessage());
        }
        return list;
    }

    static void saveBudget(double budget) {
        try (PrintWriter out = new PrintWriter(new FileWriter(BUDGET_FILE))) {
            out.println(budget);
        } catch (IOException e) {
            System.out.println("Error saving budget: " + e.getMessage());
        }
    }

    static double loadBudget() {
        File file = new File(BUDGET_FILE);
        if (!file.exists()) return 10000.0;
        try (Scanner sc = new Scanner(file)) {
            if (sc.hasNextLine()) {
                return Double.parseDouble(sc.nextLine().trim());
            }
        } catch (Exception e) {
            System.out.println("Could not read saved budget, using default.");
        }
        return 10000.0;
    }
}
