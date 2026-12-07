import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;


public class ExpenseApp extends JFrame {


    private final ExpenseRepository repo = new ExpenseRepository();

    private final JTextField amountField = new JTextField(8);
    private final JComboBox<String> categoryBox = new JComboBox<>(
            new String[] {"Lebensmittel", "Miete", "Transport", "Freizeit", "Frisur","Sonstiges"});
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField descriptionField = new JTextField(15);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "Datum", "Kategorie", "Betrag", "Beschreibung"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; 
        }
    };
    private final JTable table = new JTable(tableModel);

    private final JSpinner yearSpinner = new JSpinner(
            new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
    private final JComboBox<Integer> monthBox = new JComboBox<>(
            new Integer[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12});

    public ExpenseApp() {
        super("Expense Tracker");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null); // Fenster in der Bildschirmmitte

        categoryBox.setEditable(true); // eigene Kategorien sind erlaubt
        monthBox.setSelectedItem(LocalDate.now().getMonthValue());
        yearSpinner.setEditor(new JSpinner.NumberEditor(yearSpinner, "#")); // 2026 statt 2.026

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(buildInputPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        loadExpenses();
    }


    private JPanel buildInputPanel() {
        JPanel fields = new JPanel(new GridLayout(2, 4, 8, 2));
        fields.add(new JLabel("Betrag (€)"));
        fields.add(new JLabel("Kategorie"));
        fields.add(new JLabel("Datum (JJJJ-MM-TT)"));
        fields.add(new JLabel("Beschreibung"));
        fields.add(amountField);
        fields.add(categoryBox);
        fields.add(dateField);
        fields.add(descriptionField);

        JButton addButton = new JButton("Hinzufügen");
        addButton.addActionListener(e -> addExpense());

        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setBorder(BorderFactory.createTitledBorder("Neue Ausgabe"));
        panel.add(fields, BorderLayout.CENTER);
        panel.add(addButton, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildBottomPanel() {
        JButton deleteButton = new JButton("Ausgewählte löschen");
        deleteButton.addActionListener(e -> deleteSelected());

        JButton summaryButton = new JButton("Monatsübersicht");
        summaryButton.addActionListener(e -> showSummary());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(deleteButton);
        panel.add(new JLabel("   Monat:"));
        panel.add(monthBox);
        panel.add(new JLabel("Jahr:"));
        panel.add(yearSpinner);
        panel.add(summaryButton);
        return panel;
    }

    private void loadExpenses() {
        try {
            List<Expense> expenses = repo.findAll();
            tableModel.setRowCount(0); // alte Zeilen entfernen
            for (Expense e : expenses) {
                tableModel.addRow(new Object[] {
                        e.getId(), e.getDate(), e.getCategory(),
                        formatEuro(e.getAmount()), e.getDescription()});
            }
        } catch (SQLException ex) {
            showError("Ausgaben konnten nicht geladen werden:\n" + ex.getMessage());
        }
    }

    private void addExpense() {
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim().replace(",", "."));
        } catch (NumberFormatException ex) {
            showError("Bitte einen gültigen Betrag eingeben, z. B. 12,50");
            return;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2) {
            showError("Der Betrag muss größer als 0 sein und darf höchstens 2 Nachkommastellen haben.");
            return;
        }


        Object selected = categoryBox.getSelectedItem();
        String category = selected == null ? "" : selected.toString().trim();
        if (category.isEmpty()) {
            showError("Bitte eine Kategorie angeben.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateField.getText().trim());
        } catch (DateTimeParseException ex) {
            showError("Bitte das Datum im Format JJJJ-MM-TT eingeben, z. B. 2026-12-07");
            return;
        }

        String description = descriptionField.getText().trim();

        try {
            repo.save(new Expense(amount, category, date, description));
        } catch (SQLException ex) {
            showError("Speichern fehlgeschlagen:\n" + ex.getMessage());
            return;
        }

        amountField.setText("");
        descriptionField.setText("");
        loadExpenses();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            showError("Bitte zuerst eine Zeile in der Tabelle auswählen.");
            return;
        }
        int id = (Integer) tableModel.getValueAt(row, 0); // Spalte 0 = ID

        int answer = JOptionPane.showConfirmDialog(this,
                "Ausgabe mit ID " + id + " wirklich löschen?",
                "Löschen bestätigen", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean deleted = repo.deleteById(id);
            if (!deleted) {
                showError("Die Ausgabe wurde nicht gefunden (evtl. schon gelöscht).");
            }
        } catch (SQLException ex) {
            showError("Löschen fehlgeschlagen:\n" + ex.getMessage());
        }
        loadExpenses();
    }

    private void showSummary() {
        int year = (Integer) yearSpinner.getValue();
        int month = (Integer) monthBox.getSelectedItem();

        try {
            Map<String, BigDecimal> summary = repo.monthlySummary(year, month);
            if (summary.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Keine Ausgaben im " + month + "/" + year + ".");
                return;
            }

            StringBuilder text = new StringBuilder();
            BigDecimal total = BigDecimal.ZERO;
            for (Map.Entry<String, BigDecimal> entry : summary.entrySet()) {
                text.append(entry.getKey()).append(": ")
                    .append(formatEuro(entry.getValue())).append("\n");
                total = total.add(entry.getValue()); // BigDecimal: add() statt +
            }
            text.append("\nGesamt: ").append(formatEuro(total));

            JOptionPane.showMessageDialog(this, text.toString(),
                    "Monatsübersicht " + month + "/" + year,
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError("Übersicht konnte nicht geladen werden:\n" + ex.getMessage());
        }
    }


    /** 364.75 -> "364,75 €" */
    private String formatEuro(BigDecimal amount) {
        return String.format(Locale.GERMANY, "%.2f €", amount);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Fehler", JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ExpenseApp().setVisible(true));
    }
}
