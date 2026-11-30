import java.awt.*;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class ExpenseTrackerGUI extends JFrame {

    private final Color NAVY = new Color(30, 41, 59);
    private final Color BLUE = new Color(59, 130, 246);
    private final Color BACKGROUND = new Color(245, 247, 250);

    private final String[] categories = {
        "Food", "Transportation", "Travel",
        "Supplies", "Entertainment", "Other"
    };

    private ExpenseManager manager;

    private JTextField descriptionField;
    private JTextField amountField;
    private JTextField searchField;

    private JComboBox<String> categoryBox;
    private JComboBox<String> filterBox;

    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    private JLabel totalLabel;
    private JLabel monthlyLabel;
    private JLabel countLabel;

    private MonthlyChartPanel chartPanel;

    public ExpenseTrackerGUI() {

        manager = new ExpenseManager();

        setTitle("ExpenseTracker");
        setSize(1100, 720);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        buildInterface();
        refreshTable();
        updateDashboard();
    }

    private void buildInterface() {

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(20, 25, 20, 25));

        JLabel title = new JLabel("ExpenseTracker");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 26));

        JLabel subtitle = new JLabel(
            "Manage and monitor your expenses"
        );
        subtitle.setForeground(new Color(203, 213, 225));

        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(subtitle);

        header.add(headerText, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Main content
        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(BACKGROUND);
        main.setBorder(new EmptyBorder(20, 25, 20, 25));

        // Summary cards
        JPanel summaryPanel = new JPanel(
            new GridLayout(1, 3, 15, 0)
        );
        summaryPanel.setOpaque(false);

        totalLabel = new JLabel("$0.00");
        monthlyLabel = new JLabel("$0.00");
        countLabel = new JLabel("0");

        summaryPanel.add(
            createSummaryCard("Total Spending", totalLabel)
        );
        summaryPanel.add(
            createSummaryCard("This Month", monthlyLabel)
        );
        summaryPanel.add(
            createSummaryCard("Total Expenses", countLabel)
        );

        // Expense input
        JPanel inputPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 10)
        );
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(new EmptyBorder(8, 10, 8, 10));

        descriptionField = new JTextField(12);
        amountField = new JTextField(7);
        categoryBox = new JComboBox<>(categories);

        JButton addButton = createButton("Add Expense", BLUE);

        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(descriptionField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Amount ($):"));
        inputPanel.add(amountField);
        inputPanel.add(addButton);

        // Search and category filters
        JPanel filterPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 10, 8)
        );
        filterPanel.setBackground(Color.WHITE);

        searchField = new JTextField(15);
        filterBox = new JComboBox<>();

        filterBox.addItem("All Categories");

        for (String category : categories) {
            filterBox.addItem(category);
        }

        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(new JLabel("Category:"));
        filterPanel.add(filterBox);

        // Expense table
        String[] columns = {
            "Date", "Description", "Category", "Amount ($)"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return column == 3 ? Double.class : String.class;
            }
        };

        JTable expenseTable = new JTable(tableModel);
        expenseTable.setRowHeight(32);
        expenseTable.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );
        expenseTable.setShowVerticalLines(false);
        expenseTable.setGridColor(new Color(226, 232, 240));
        expenseTable.setSelectionBackground(
            new Color(219, 234, 254)
        );

        expenseTable.getTableHeader().setFont(
            new Font("SansSerif", Font.BOLD, 13)
        );
        expenseTable.getTableHeader().setBackground(
            new Color(241, 245, 249)
        );

        sorter = new TableRowSorter<>(tableModel);
        expenseTable.setRowSorter(sorter);

        expenseTable.getColumnModel().getColumn(0)
            .setPreferredWidth(100);
        expenseTable.getColumnModel().getColumn(1)
            .setPreferredWidth(180);
        expenseTable.getColumnModel().getColumn(2)
            .setPreferredWidth(120);
        expenseTable.getColumnModel().getColumn(3)
            .setPreferredWidth(100);

        expenseTable.getColumnModel().getColumn(3)
            .setCellRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public Component getTableCellRendererComponent(
                        JTable table, Object value,
                        boolean selected, boolean focused,
                        int row, int column) {

                        super.getTableCellRendererComponent(
                            table, value, selected,
                            focused, row, column
                        );

                        setHorizontalAlignment(
                            SwingConstants.RIGHT
                        );

                        if (value instanceof Double) {
                            setText(String.format(
                                "$%.2f", (Double) value
                            ));
                        }

                        return this;
                    }
                }
            );

        JScrollPane scrollPane = new JScrollPane(expenseTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(
            new Color(226, 232, 240)
        ));

        // Monthly chart
        chartPanel = new MonthlyChartPanel();
        chartPanel.setPreferredSize(
            new Dimension(270, 250)
        );

        JPanel chartContainer = new JPanel(
            new BorderLayout(5, 10)
        );
        chartContainer.setBackground(Color.WHITE);
        chartContainer.setBorder(
            new EmptyBorder(15, 15, 15, 15)
        );

        JLabel chartTitle = new JLabel("Monthly Spending");
        chartTitle.setFont(
            new Font("SansSerif", Font.BOLD, 16)
        );

        chartContainer.add(chartTitle, BorderLayout.NORTH);
        chartContainer.add(chartPanel, BorderLayout.CENTER);

        // Table and chart layout
        JPanel tablePanel = new JPanel(
            new BorderLayout(0, 10)
        );
        tablePanel.setOpaque(false);
        tablePanel.add(filterPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        JPanel dataPanel = new JPanel(
            new BorderLayout(15, 0)
        );
        dataPanel.setOpaque(false);
        dataPanel.add(tablePanel, BorderLayout.CENTER);
        dataPanel.add(chartContainer, BorderLayout.EAST);

        // Bottom buttons
        JPanel bottomPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 10, 5)
        );
        bottomPanel.setOpaque(false);

        JButton deleteButton = createButton(
            "Delete Selected", NAVY
        );

        JButton exportButton = createButton(
            "Export CSV", BLUE
        );

        bottomPanel.add(deleteButton);
        bottomPanel.add(exportButton);

        // Organize main layout
        JPanel topContent = new JPanel(
            new BorderLayout(0, 15)
        );
        topContent.setOpaque(false);
        topContent.add(summaryPanel, BorderLayout.NORTH);
        topContent.add(inputPanel, BorderLayout.CENTER);

        main.add(topContent, BorderLayout.NORTH);
        main.add(dataPanel, BorderLayout.CENTER);
        main.add(bottomPanel, BorderLayout.SOUTH);

        add(main, BorderLayout.CENTER);

        // Button actions
        addButton.addActionListener(e -> addExpense());

        amountField.addActionListener(e -> addExpense());

        deleteButton.addActionListener(e -> {
            int selectedRow = expenseTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(
                    this, "Please select an expense first."
                );
                return;
            }

            int modelRow =
                expenseTable.convertRowIndexToModel(selectedRow);

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this expense?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                manager.deleteExpense(modelRow);
                refreshTable();
                updateDashboard();
            }
        });

        exportButton.addActionListener(e -> exportCSV());

        // Search listener
        searchField.getDocument().addDocumentListener(
            new DocumentListener() {

                public void insertUpdate(DocumentEvent e) {
                    applyFilters();
                }

                public void removeUpdate(DocumentEvent e) {
                    applyFilters();
                }

                public void changedUpdate(DocumentEvent e) {
                    applyFilters();
                }
            }
        );

        filterBox.addActionListener(e -> applyFilters());
    }

    private JPanel createSummaryCard(
        String heading, JLabel valueLabel
    ) {

        JPanel card = new JPanel(new BorderLayout(5, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(
                new Color(226, 232, 240)
            ),
            new EmptyBorder(18, 18, 18, 18)
        ));

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setForeground(
            new Color(100, 116, 139)
        );

        headingLabel.setFont(
            new Font("SansSerif", Font.PLAIN, 13)
        );

        valueLabel.setForeground(NAVY);
        valueLabel.setFont(
            new Font("SansSerif", Font.BOLD, 24)
        );

        card.add(headingLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);

        return card;
    }

    private JButton createButton(String text, Color color) {

        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setFont(
            new Font("SansSerif", Font.BOLD, 12)
        );
        button.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );
        button.setBorder(
            new EmptyBorder(10, 15, 10, 15)
        );

        return button;
    }

    // Add a new expense
    private void addExpense() {

        String description =
            descriptionField.getText().trim();

        String amountText =
            amountField.getText().trim();

        String category =
            (String) categoryBox.getSelectedItem();

        if (description.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(
                this, "Please fill in all fields."
            );
            return;
        }

        try {
            double amount = Double.parseDouble(amountText);

            if (!Double.isFinite(amount) || amount <= 0) {
                throw new NumberFormatException();
            }

            Expense expense = new Expense(
                LocalDate.now(),
                description,
                category,
                amount
            );

            manager.addExpense(expense);

            descriptionField.setText("");
            amountField.setText("");

            refreshTable();
            updateDashboard();

            JOptionPane.showMessageDialog(
                this,
                "Expense added successfully!",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                this, "Please enter a valid positive amount."
            );
        }
    }

    // Refresh table from manager
    private void refreshTable() {

        tableModel.setRowCount(0);

        for (Expense expense : manager.getExpenses()) {

            tableModel.addRow(new Object[] {
                expense.getDate().toString(),
                expense.getDescription(),
                expense.getCategory(),
                expense.getAmount()
            });
        }

        applyFilters();
    }

    // Search and category filtering
    private void applyFilters() {

        List<RowFilter<DefaultTableModel, Integer>> filters =
            new ArrayList<>();

        String search = searchField.getText().trim();

        if (!search.isEmpty()) {
            filters.add(RowFilter.regexFilter(
                "(?i)" + Pattern.quote(search)
            ));
        }

        String category =
            (String) filterBox.getSelectedItem();

        if (category != null &&
            !category.equals("All Categories")) {

            filters.add(RowFilter.regexFilter(
                "^" + Pattern.quote(category) + "$", 2
            ));
        }

        sorter.setRowFilter(
            filters.isEmpty()
                ? null
                : RowFilter.andFilter(filters)
        );
    }

    // Update dashboard totals
    private void updateDashboard() {

        totalLabel.setText(String.format(
            "$%.2f", manager.getTotalSpending()
        ));

        monthlyLabel.setText(String.format(
            "$%.2f", manager.getMonthlySpending()
        ));

        countLabel.setText(
            String.valueOf(manager.getExpenseCount())
        );

        chartPanel.setMonthlyData(
            manager.getMonthlySummaries()
        );
    }

    // Export expenses to CSV
    private void exportCSV() {

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(
            new java.io.File("expense-report.csv")
        );

        if (chooser.showSaveDialog(this) !=
            JFileChooser.APPROVE_OPTION) {
            return;
        }

        try (BufferedWriter writer = Files.newBufferedWriter(
            chooser.getSelectedFile().toPath()
        )) {

            writer.write(
                "Date,Description,Category,Amount"
            );
            writer.newLine();

            for (Expense expense : manager.getExpenses()) {

                writer.write(
                    csvValue(expense.getDate().toString()) + "," +
                    csvValue(expense.getDescription()) + "," +
                    csvValue(expense.getCategory()) + "," +
                    csvValue(String.valueOf(expense.getAmount()))
                );

                writer.newLine();
            }

            JOptionPane.showMessageDialog(
                this,
                "Report exported successfully!",
                "Export Complete",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (IOException e) {
            JOptionPane.showMessageDialog(
                this, "Export failed: " + e.getMessage()
            );
        }
    }

    private String csvValue(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    // Monthly spending chart
    private class MonthlyChartPanel extends JPanel {

        private Map<YearMonth, Double> data = new HashMap<>();

        public MonthlyChartPanel() {
            setBackground(Color.WHITE);
        }

        public void setMonthlyData(
            Map<YearMonth, Double> data
        ) {
            this.data = new HashMap<>(data);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int width = getWidth();
            int height = getHeight();

            int left = 30;
            int bottom = height - 30;
            int top = 20;

            YearMonth current = YearMonth.now();

            List<YearMonth> months = new ArrayList<>();

            for (int i = 5; i >= 0; i--) {
                months.add(current.minusMonths(i));
            }

            double max = 0;

            for (YearMonth month : months) {
                max = Math.max(
                    max,
                    data.getOrDefault(month, 0.0)
                );
            }

            max = max == 0 ? 1 : max;

            int chartHeight = Math.max(1, bottom - top);
            int chartWidth = Math.max(1, width - left - 10);
            int slotWidth = chartWidth / 6;
            int barWidth = Math.max(8, slotWidth / 2);

            g2.setColor(new Color(226, 232, 240));
            g2.drawLine(left, bottom, width - 10, bottom);

            for (int i = 0; i < months.size(); i++) {

                YearMonth month = months.get(i);

                double amount =
                    data.getOrDefault(month, 0.0);

                int barHeight =
                    (int) ((amount / max) * chartHeight);

                int x = left + i * slotWidth +
                    (slotWidth - barWidth) / 2;

                int y = bottom - barHeight;

                g2.setColor(BLUE);
                g2.fillRoundRect(
                    x, y, barWidth,
                    Math.max(0, barHeight),
                    8, 8
                );

                g2.setColor(Color.DARK_GRAY);
                g2.setFont(
                    new Font("SansSerif", Font.PLAIN, 10)
                );

                String label = month.format(
                    DateTimeFormatter.ofPattern("MMM")
                );

                g2.drawString(
                    label,
                    x + (barWidth -
                    g2.getFontMetrics().stringWidth(label)) / 2,
                    bottom + 17
                );
            }

            g2.dispose();
        }
    }
}
