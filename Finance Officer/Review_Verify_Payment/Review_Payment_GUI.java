package Review_Verify_Payment;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.util.List;

public class Review_Payment_GUI extends JFrame {

    private Payment_Manager paymentManager;
    private JTable paymentTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JButton refreshButton;
    private JLabel countLabel;

    public Review_Payment_GUI(Payment_Manager paymentManager) {
        this.paymentManager = paymentManager;
        setTitle("Payment Review & Verification");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        buildFilterBar();
        buildTable();
        buildBottomBar();

        loadPayments();
    }

    private void buildFilterBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));

        top.add(new JLabel("Filter by Status:"));
        statusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "VERIFIED", "REJECTED"});
        statusFilter.addActionListener(e -> loadPayments());
        top.add(statusFilter);

        countLabel = new JLabel("   Showing: 0");
        countLabel.setFont(new Font("Arial", Font.BOLD, 13));
        top.add(countLabel);

        add(top, BorderLayout.NORTH);
    }

    private void buildTable() {
        String[] cols = {"Payment ID", "Event", "Payer", "Amount (RM)",
                "Date", "Method", "Status", "Action"};

        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) {
                return c == 7;
            }
        };

        paymentTable = new JTable(tableModel);
        paymentTable.setRowHeight(34);
        paymentTable.setFont(new Font("Arial", Font.PLAIN, 13));
        paymentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        paymentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        paymentTable.getColumnModel().getColumn(7).setCellRenderer(new ActionCellRenderer());
        paymentTable.getColumnModel().getColumn(7).setCellEditor(new ActionCellEditor());

        add(new JScrollPane(paymentTable), BorderLayout.CENTER);
    }

    private void buildBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> {paymentManager.reload(); loadPayments();});
        bottom.add(refreshButton);
        add(bottom, BorderLayout.SOUTH);
    }

    private void loadPayments() {
        tableModel.setRowCount(0);
        String filter = (String) statusFilter.getSelectedItem();

        List<Payment> all = paymentManager.getAllPayments();
        int shown = 0;

        for (Payment p : all) {
            String statusStr = p.getStatus().name();
            if ("ALL".equals(filter) || filter.equals(statusStr)) {
                tableModel.addRow(new Object[]{
                        p.getPaymentId(),
                        p.getEventName(),
                        p.getPayerName(),
                        p.getAmount(),
                        p.getDate().toString(),
                        p.getMethod(),
                        statusStr,
                        ""
                });
                shown++;
            }
        }
        countLabel.setText("   Showing: " + shown);
    }

    private void approvePayment(String paymentId) {
       try{
           paymentManager.verifyPayment(paymentId);
           loadPayments();
           JOptionPane.showMessageDialog(this, "Payment " + paymentId + " approved.");
       }catch (IllegalStateException | IllegalArgumentException ex){
           JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
       }
    }

    private void rejectPayment(String paymentId) {
        String reason = JOptionPane.showInputDialog(this, "Reason for rejecting " + paymentId + ":", "Reject Payment", JOptionPane.QUESTION_MESSAGE);
        if (reason == null) return;
        if (reason.trim().isEmpty()){
            JOptionPane.showMessageDialog(this, "Reason cannot  be empty.");
            return;
        }
        try{
            paymentManager.rejectPayment(paymentId, reason);
            loadPayments();
            JOptionPane.showMessageDialog(this, "Payment "+ paymentId + " rejected.\nReason: " + reason.trim());
        }catch (IllegalStateException | IllegalArgumentException ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewPayment(String paymentId) {
        Payment p = paymentManager.getPaymentByID(paymentId);
        if (p == null) return;
        showDetailDialog(p);
    }

    private void showDetailDialog(Payment p) {
        JDialog dialog = new JDialog(this, "Payment Record — " + p.getPaymentId(), true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        addField(form, "Payment ID:",  p.getPaymentId());
        addField(form, "Event:",       p.getEventName());
        addField(form, "Payer:",       p.getPayerName());
        addField(form, "Amount (RM):", String.format("%.2f", p.getAmount()));
        addField(form, "Date:",        p.getDate().toString());
        addField(form, "Method:",      p.getMethod());
        addField(form, "Status:",      p.getStatus().name());
        if (p.isRejected() && !p.getRejectReason().isEmpty()) {
            addField(form, "Reject Reason:", p.getRejectReason());
        }

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Close");
        close.addActionListener(e -> dialog.dispose());
        btnPanel.add(close);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.setVisible(true);
    }

    private void addField(JPanel form, String label, Object value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        JLabel v = new JLabel(String.valueOf(value));
        v.setFont(new Font("Arial", Font.PLAIN, 13));
        form.add(l);
        form.add(v);
    }

    private Payment findPayment(String paymentId) {
        return paymentManager.getPaymentByID(paymentId);
    }

    private String statusOf(String paymentId) {
        Payment p = paymentManager.getPaymentByID(paymentId);
        return p == null ? null : p.getStatus().name();
    }

    private class ActionPanel extends JPanel {
        ActionPanel(String paymentId) {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            setOpaque(true);

            String status = statusOf(paymentId);

            if ("PENDING".equals(status)) {
                JButton approve = smallButton("Approve");
                JButton reject  = smallButton("Reject");
                approve.addActionListener(e -> {
                    stopCellEditing();
                    approvePayment(paymentId);
                });
                reject.addActionListener(e -> {
                    stopCellEditing();
                    rejectPayment(paymentId);
                });
                add(approve);
                add(reject);
            } else {
                JButton view = smallButton("View");
                view.addActionListener(e -> {
                    stopCellEditing();
                    viewPayment(paymentId);
                });
                add(view);
            }
        }

        private JButton smallButton(String text) {
            JButton b = new JButton(text);
            b.setFont(new Font("Arial", Font.PLAIN, 12));
            b.setFocusPainted(false);
            b.setMargin(new Insets(2, 8, 2, 8));
            return b;
        }

        private void stopCellEditing() {
            if (paymentTable.isEditing()) {
                paymentTable.getCellEditor().stopCellEditing();
            }
        }
    }

    private class ActionCellRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            String paymentId = (String) table.getValueAt(row, 0);
            ActionPanel panel = new ActionPanel(paymentId);
            panel.setBackground(isSelected
                    ? table.getSelectionBackground()
                    : table.getBackground());
            return panel;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private ActionPanel panel;

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            String paymentId = (String) table.getValueAt(row, 0);
            panel = new ActionPanel(paymentId);
            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
    }

    public static void main(String[] args) {
        Payment_Manager manager = new Payment_Manager("src/txt_file/Payments.txt");
        SwingUtilities.invokeLater(() -> new Review_Payment_GUI(manager).setVisible(true));
    }
}