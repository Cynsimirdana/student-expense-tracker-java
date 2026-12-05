package expensetracker;

import java.time.LocalDate;

public class Expense {
    private LocalDate date;
    private double amount;
    private String category;
    private String note;

    public Expense(LocalDate date, double amount, String category, String note) {
        this.date = date;
        this.amount = amount;
        this.category = category;
        this.note = note;
    }

    public LocalDate getDate() { return date; }
    public double getAmount() { return amount; }
    public String getCategory() { return category; }
    public String getNote() { return note; }

    public String toCsv() {
        return date + "," + amount + "," + category + "," + note;
    }

    @Override
    public String toString() {
        return String.format("%s | KES %8.2f | %-10s | %s", date, amount, category, note);
    }
}
