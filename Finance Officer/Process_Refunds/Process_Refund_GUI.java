package Process_Refunds;

import Review_Verify_Payment.Payment;
import Review_Verify_Payment.Payment_Manager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class Process_Refund_GUI extends JFrame {

    private final Refund_Manager refundManager;
    private final Payment_Manager paymentManager;

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> statusFilter;
    private JLabel countLabel;

    private static final int COL_ACTION = 9;
    private static final int COL_ELIGIBILITY = 7;

    public Process_Refund_GUI(Refund_Manager refundManager,
                                 Payment_Manager paymentManager) {
        this.refundManager = refundManager;
        this.paymentManager = paymentManager;

        setTitle("Process Refund");
        setSize(1150, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        buildFilterBar();
        buildTable();
        buildBottomBar();
        loadRefunds();
    }

    private void buildFilterBar() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Filter by Status:"));
        statusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "APPROVED", "REJECTED"});
        statusFilter.addActionListener(e -> loadRefunds());
        top.add(statusFilter);

        countLabel = new JLabel("   Showing: 0");
        countLabel.setFont(new Font("Arial", Font.BOLD, 13));
        top.add(countLabel);
        add(top, BorderLayout.NORTH);
    }


    private void buildTable() {
        String[] cols = {
                "Refund ID", "Payment ID", "Event", "Payer",
                "Amount (RM)", "Request Date", "Reason",
                "Eligibility", "Status", "Action"
        };

        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) {
                return c == COL_ACTION;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(34);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        table.getColumnModel().getColumn(COL_ACTION).setCellRenderer(new ActionCellRenderer());
        table.getColumnModel().getColumn(COL_ACTION).setCellEditor(new ActionCellEditor());

        table.getColumnModel().getColumn(2).setPreferredWidth(160);
        table.getColumnModel().getColumn(COL_ELIGIBILITY).setPreferredWidth(110);
        table.getColumnModel().getColumn(COL_ACTION).setPreferredWidth(180);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void buildBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> {
            refundManager.reload();
            paymentManager.reload();
            loadRefunds();
        });
        bottom.add(refresh);
        add(bottom, BorderLayout.SOUTH);
    }


    private void loadRefunds() {
        tableModel.setRowCount(0);
        String filter = (String) statusFilter.getSelectedItem();

        List<Refund> all = refundManager.getAllRefunds();
        int shown = 0;

        for (Refund r : all) {
            String statusStr = r.getStatus().name();
            if (!"ALL".equals(filter) && !filter.equals(statusStr)) continue;

            String eligibility;
            if (r.isPending()) {
                String reason = refundManager.checkEligibility(r);
                eligibility = (reason == null) ? "Eligible" : "Not eligible";
            } else {
                eligibility = "—";
            }

            tableModel.addRow(new Object[]{
                    r.getRefundId(),
                    r.getPaymentId(),
                    r.getEventName(),
                    r.getPayerName(),
                    r.getAmount().toPlainString(),
                    r.getRequestDate().toString(),
                    r.getReason(),
                    eligibility,
                    statusStr,
                    ""
            });
            shown++;
        }
        countLabel.setText("   Showing: " + shown);
    }

    private void approveRefund(String refundId) {
        Refund r = refundManager.getRefundById(refundId);
        if (r == null) return;

        String ineligible = refundManager.checkEligibility(r);
        if (ineligible != null) {
            JOptionPane.showMessageDialog(this,
                    "Not eligible for refund:\n" + ineligible,
                    "Cannot Approve", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String input = JOptionPane.showInputDialog(this,
                "Confirm refund amount for " + refundId
                        + "\nRequested: RM " + r.getAmount().toPlainString(),
                "Approve Refund", JOptionPane.QUESTION_MESSAGE);
        if (input == null) return;

        BigDecimal approvedAmount;
        try {
            approvedAmount = new BigDecimal(input.trim());
            if (approvedAmount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be > 0");
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid amount: " + input);
            return;
        }

        try {
            refundManager.approveRefund(refundId, approvedAmount);
            loadRefunds();
            JOptionPane.showMessageDialog(this,
                    "Refund " + refundId + " approved for RM "
                            + approvedAmount.toPlainString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void rejectRefund(String refundId) {
        String reason = JOptionPane.showInputDialog(this,
                "Reason for rejecting refund " + refundId + ":",
                "Reject Refund", JOptionPane.QUESTION_MESSAGE);
        if (reason == null) return;
        if (reason.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Reason cannot be empty.");
            return;
        }
        try {
            refundManager.rejectRefund(refundId, reason);
            loadRefunds();
            JOptionPane.showMessageDialog(this,
                    "Refund " + refundId + " rejected.\nReason: " + reason.trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void viewRefund(String refundId) {
        Refund r = refundManager.getRefundById(refundId);
        if (r != null) showDetailDialog(r);
    }

    private void showDetailDialog(Refund r) {
        JDialog dlg = new JDialog(this, "Refund Record — " + r.getRefundId(), true);
        dlg.setSize(600, 640);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 25, 10, 25));

        addSectionHeader(form, "Refund Request");
        addField(form, "Refund ID:",      r.getRefundId());
        addField(form, "Payment ID:",     r.getPaymentId());
        addField(form, "Event:",          r.getEventName());
        addField(form, "Payer:",          r.getPayerName());
        addField(form, "Requested (RM):", r.getAmount().toPlainString());
        addField(form, "Request Date:",   r.getRequestDate().toString());
        addField(form, "Reason:",         r.getReason());
        addField(form, "Status:",         r.getStatus().name());
        if (r.isRejected() && !r.getRejectReason().isEmpty()) {
            addField(form, "Reject Reason:", r.getRejectReason());
        }

        Payment p = paymentManager.getPaymentByID(r.getPaymentId());
        addSectionHeader(form, "Original Payment");
        if (p == null) {
            addField(form, "Payment:", "NOT FOUND");
        } else {
            addField(form, "Payment Status:",  p.getStatus().name());
            addField(form, "Paid Amount (RM):", p.getAmount().toPlainString());
            addField(form, "Paid Date:",       p.getDate().toString());
            addField(form, "Method:",          p.getMethod());
        }

        addSectionHeader(form, "Eligibility Check");
        if (r.isPending()) {
            String ineligible = refundManager.checkEligibility(r);
            if (ineligible == null) {
                addField(form, "Result:", "Eligible for refund");
            } else {
                addField(form, "Result:", "Not eligible");
                addField(form, "Reason:", ineligible);
            }
        } else {
            addField(form, "Result:",
                    "Already processed — " + r.getStatus().name());
        }

        dlg.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Close");
        close.addActionListener(e -> dlg.dispose());
        btnPanel.add(close);
        dlg.add(btnPanel, BorderLayout.SOUTH);

        dlg.setVisible(true);
    }

    private void addSectionHeader(JPanel form, String text) {
        JLabel h = new JLabel(text);
        h.setFont(new Font("Arial", Font.BOLD, 14));
        h.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        form.add(h);
        form.add(new JLabel(""));
    }

    private void addField(JPanel form, String label, Object value) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        JLabel v = new JLabel(String.valueOf(value));
        v.setFont(new Font("Arial", Font.PLAIN, 13));
        form.add(l);
        form.add(v);
    }

    private class ActionPanel extends JPanel {
        ActionPanel(String refundId) {
            setLayout(new FlowLayout(FlowLayout.CENTER, 4, 2));
            setOpaque(true);

            Refund r = refundManager.getRefundById(refundId);
            String status = r == null ? "" : r.getStatus().name();

            JButton view = smallButton("View");
            view.addActionListener(e -> {
                stopEditing();
                viewRefund(refundId);
            });
            add(view);

            if ("PENDING".equals(status)) {
                String ineligible = refundManager.checkEligibility(r);

                JButton approve = smallButton("Approve");
                if (ineligible != null) {
                    approve.setEnabled(false);
                    approve.setToolTipText("Not eligible: " + ineligible);
                }
                approve.addActionListener(e -> {
                    stopEditing();
                    approveRefund(refundId);
                });

                JButton reject = smallButton("Reject");
                reject.addActionListener(e -> {
                    stopEditing();
                    rejectRefund(refundId);
                });

                add(approve);
                add(reject);
            }
        }

        private JButton smallButton(String text) {
            JButton b = new JButton(text);
            b.setFont(new Font("Arial", Font.PLAIN, 12));
            b.setFocusPainted(false);
            b.setMargin(new Insets(2, 8, 2, 8));
            return b;
        }

        private void stopEditing() {
            if (table.isEditing()) table.getCellEditor().stopCellEditing();
        }
    }

    private class ActionCellRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object val,
                                                       boolean sel, boolean focus,
                                                       int row, int col) {
            String refundId = (String) t.getValueAt(row, 0);
            ActionPanel p = new ActionPanel(refundId);
            p.setBackground(sel ? t.getSelectionBackground() : t.getBackground());
            return p;
        }
    }

    private class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private ActionPanel panel;

        @Override
        public Component getTableCellEditorComponent(JTable t, Object val,
                                                     boolean sel, int row, int col) {
            String refundId = (String) t.getValueAt(row, 0);
            panel = new ActionPanel(refundId);
            return panel;
        }

        @Override
        public Object getCellEditorValue() { return ""; }
    }

    public static void main(String[] args) {
        Payment_Manager pm = new Payment_Manager("src/txt_file/Payments.txt");
        Refund_Manager  rm = new Refund_Manager("src/txt_file/refunds.txt", pm);
        SwingUtilities.invokeLater(() ->
                new Process_Refund_GUI(rm, pm).setVisible(true));
    }
}