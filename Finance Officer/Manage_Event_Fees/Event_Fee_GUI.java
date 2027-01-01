package Manage_Event_Fees;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class Event_Fee_GUI extends JPanel {

    private final Event_Fee_Manager feeManager;
    private final DefaultTableModel tableModel;
    private final JTable table;

    public Event_Fee_GUI(Event_Fee_Manager feeManager) {
        this.feeManager = feeManager;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columns = {"Event ID", "Event Name", "Amount", "Status", "Action "};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return col == 4;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(30);
        table.getColumnModel().getColumn(4).setCellRenderer(new EditButtonRenderer());
        table.getColumnModel().getColumn(4).setCellEditor(new EditButtonEditor());

        add(new JScrollPane(table), BorderLayout.CENTER);

        refreshTable();
    }

    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Event_Fees> fees = feeManager.getEventFeeList();
        for (Event_Fees fee : fees) {

            tableModel.addRow(new Object[]{
                    fee.getEventId(),
                    fee.getEventName(),
                    fee.getRegistrationFee(),
                    fee.getEventType(),
                    "Edit"
            });
        }
    }

    private void editFeeAt(int row) {
        String eventId = (String) tableModel.getValueAt(row, 0);
        String currentAmount = (String) tableModel.getValueAt(row, 2);

        String input = JOptionPane.showInputDialog(
                this,
                "New fee amount for event " + eventId + " (enter 0 for Free):",
                currentAmount);

        if (input == null) {
            return;
        }

        BigDecimal newAmount;
        try {
            newAmount = new BigDecimal(input.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this, "Invalid number: " + input,
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            feeManager.updateEventFee(eventId, newAmount);
            refreshTable();
            JOptionPane.showMessageDialog(
                    this, "Fee updated for event " + eventId);
        } catch (IllegalArgumentException ex) {
            // e.g. negative amount, or no fee found
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(),
                    "Update Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private class EditButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public EditButtonRenderer() {
            setText("Edit");
            setOpaque(true);
        }

        @Override
        public Component getTableCellRendererComponent(
                JTable table, Object value, boolean isSelected,
                boolean hasFocus, int row, int column) {
            return this;
        }
    }

    private class EditButtonEditor extends AbstractCellEditor
            implements javax.swing.table.TableCellEditor {

        private final JButton button = new JButton("Edit");
        private int editingRow;

        public EditButtonEditor() {
            button.addActionListener(e -> {
                fireEditingStopped();
                SwingUtilities.invokeLater(() -> editFeeAt(editingRow));
            });
        }

        @Override
        public Component getTableCellEditorComponent(
                JTable table, Object value, boolean isSelected,
                int row, int column) {
            editingRow = row;
            return button;
        }

        @Override
        public Object getCellEditorValue() {
            return "Edit";
        }
    }

    // --- Quick test harness ---
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Event_Fee_Manager manager = new Event_Fee_Manager();
            // Add some sample data — remove once setEventFee works
            // manager.setEventFee(...) is still commented out, so use a test helper:
            // For now, if your manager has no public add, temporarily uncomment setEventFee
            // or add a package-private addForTest(Event_Fees) method.

            JFrame frame = new JFrame("Manage Event Fee");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new Event_Fee_GUI(manager));
            frame.setSize(700, 400);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}