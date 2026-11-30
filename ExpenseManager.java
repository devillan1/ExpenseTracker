
import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class ExpenseManager {

    private final List<Expense> expenses = new ArrayList<>();
    private final Path file = Paths.get("expenses.csv");

    public ExpenseManager() {
        loadExpenses();
    }

    public void addExpense(Expense expense) {
        expenses.add(expense);
        saveExpenses();
    }

    public void deleteExpense(int index) {
        if (index >= 0 && index < expenses.size()) {
            expenses.remove(index);
            saveExpenses();
        }
    }

    public List<Expense> getExpenses() {
        return new ArrayList<>(expenses);
    }

    public double getTotalSpending() {
        double total = 0;

        for (Expense expense : expenses) {
            total += expense.getAmount();
        }

        return total;
    }

    public double getMonthlySpending() {
        double total = 0;
        YearMonth currentMonth = YearMonth.now();

        for (Expense expense : expenses) {
            YearMonth expenseMonth =
                YearMonth.from(expense.getDate());

            if (expenseMonth.equals(currentMonth)) {
                total += expense.getAmount();
            }
        }

        return total;
    }

    public Map<YearMonth, Double> getMonthlySummaries() {
        Map<YearMonth, Double> summaries = new HashMap<>();

        for (Expense expense : expenses) {
            YearMonth month = YearMonth.from(expense.getDate());

            summaries.merge(
                month,
                expense.getAmount(),
                Double::sum
            );
        }

        return summaries;
    }

    public int getExpenseCount() {
        return expenses.size();
    }

    // Save expenses to CSV
    private void saveExpenses() {
        try (BufferedWriter writer =
                 Files.newBufferedWriter(file)) {

            writer.write("Date,Description,Category,Amount");
            writer.newLine();

            for (Expense expense : expenses) {
                writer.write(
                    csvValue(expense.getDate().toString()) + "," +
                    csvValue(expense.getDescription()) + "," +
                    csvValue(expense.getCategory()) + "," +
                    csvValue(String.valueOf(expense.getAmount()))
                );

                writer.newLine();
            }

        } catch (IOException e) {
            System.err.println("Could not save expenses: " +
                e.getMessage());
        }
    }

    // Load expenses from CSV
    private void loadExpenses() {
        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader =
                 Files.newBufferedReader(file)) {

            String line;
            reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {
                try {
                    List<String> values = parseCSV(line);

                    if (values.size() != 4) {
                        continue;
                    }

                    LocalDate date =
                        LocalDate.parse(values.get(0));

                    String description = values.get(1);
                    String category = values.get(2);

                    double amount =
                        Double.parseDouble(values.get(3));

                    if (description.isBlank() ||
                        !Double.isFinite(amount) ||
                        amount <= 0) {
                        continue;
                    }

                    expenses.add(new Expense(
                        date, description, category, amount
                    ));

                } catch (RuntimeException e) {
                    System.err.println(
                        "Skipping invalid expense record."
                    );
                }
            }

        } catch (IOException e) {
            System.err.println("Could not load expenses: " +
                e.getMessage());
        }
    }

    // Escape CSV values
    private String csvValue(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Parse CSV while supporting commas inside quotes
    private List<String> parseCSV(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (insideQuotes &&
                    i + 1 < line.length() &&
                    line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (c == ',' && !insideQuotes) {
                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(c);
            }
        }

        if (insideQuotes) {
            throw new IllegalArgumentException("Invalid CSV record");
        }

        values.add(current.toString());
        return values;
    }
}
