import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * Java Expense Tracker
 * A console application to add, view, search and delete daily expenses.
 * Expenses are saved in a CSV file so they stay after the program closes.
 */
class Expense {
    String title;
    String category;
    double amount;

    Expense(String title, String category, double amount) {
        this.title = title;
        this.category = category;
        this.amount = amount;
    }

    @Override
    public String toString() {
        return title + " | " + category + " | Rs. " + amount;
    }
}

public class ExpenseTracker {
    private static final String FILE_NAME = "expenses.csv";
    private static final ArrayList<Expense> expenses = new ArrayList<>();
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        loadExpenses();
        System.out.println("===== Java Expense Tracker =====");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> addExpense();
                case 2 -> viewExpenses();
                case 3 -> showTotal();
                case 4 -> searchByCategory();
                case 5 -> deleteExpense();
                case 6 -> {
                    saveExpenses();
                    running = false;
                    System.out.println("Expenses saved. Bye!");
                }
                default -> System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Add expense");
        System.out.println("2. View all expenses");
        System.out.println("3. Show total spending");
        System.out.println("4. Search by category");
        System.out.println("5. Delete an expense");
        System.out.println("6. Save and exit");
    }

    private static void addExpense() {
        System.out.print("Title (e.g. Lunch): ");
        String title = scanner.nextLine().trim();

        System.out.print("Category (e.g. Food, Travel, Study): ");
        String category = scanner.nextLine().trim();

        double amount = readDouble("Amount in Rs.: ");

        if (title.isEmpty() || category.isEmpty() || amount <= 0) {
            System.out.println("Please enter a valid title, category and amount.");
            return;
        }

        expenses.add(new Expense(title, category, amount));
        System.out.println("Added: " + title + " (Rs. " + amount + ")");
    }

    private static void viewExpenses() {
        if (expenses.isEmpty()) {
            System.out.println("No expenses yet. Add your first one!");
            return;
        }

        System.out.println("\n--- Your Expenses ---");
        for (int i = 0; i < expenses.size(); i++) {
            System.out.println((i + 1) + ". " + expenses.get(i));
        }
    }

    private static void showTotal() {
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.amount;
        }
        System.out.println("Total spending: Rs. " + total);
    }

    private static void searchByCategory() {
        System.out.print("Enter category to search: ");
        String category = scanner.nextLine().trim();

        boolean found = false;
        double categoryTotal = 0;

        for (Expense expense : expenses) {
            if (expense.category.equalsIgnoreCase(category)) {
                System.out.println(expense);
                categoryTotal += expense.amount;
                found = true;
            }
        }

        if (!found) {
            System.out.println("No expenses found in category: " + category);
        } else {
            System.out.println("Total for " + category + ": Rs. " + categoryTotal);
        }
    }

    private static void deleteExpense() {
        viewExpenses();
        if (expenses.isEmpty()) {
            return;
        }

        int number = readInt("Enter expense number to delete: ");
        if (number < 1 || number > expenses.size()) {
            System.out.println("Invalid number.");
            return;
        }

        Expense removed = expenses.remove(number - 1);
        System.out.println("Deleted: " + removed.title);
    }

    private static void loadExpenses() {
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_NAME))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    expenses.add(new Expense(
                            parts[0].trim(),
                            parts[1].trim(),
                            Double.parseDouble(parts[2].trim())));
                }
            }
        } catch (IOException | NumberFormatException e) {
            // First run: the file does not exist yet, so start with an empty list.
        }
    }

    private static void saveExpenses() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME))) {
            for (Expense expense : expenses) {
                writer.write(expense.title + "," + expense.category + "," + expense.amount);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Could not save expenses: " + e.getMessage());
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
    }

    private static double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }
}
