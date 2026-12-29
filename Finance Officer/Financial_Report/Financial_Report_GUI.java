package Financial_Report;

import Manage_Event_Fees.Event_Fee_Manager;
import Manage_Event_Fees.Event_Fees;
import Review_Verify_Payment.Payment;
import Review_Verify_Payment.Payment_Manager;
import Process_Refunds.Refund;
import Process_Refunds.Refund_Manager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public class Financial_Report_GUI extends JFrame {

    private final Payment_Manager paymentManager;
    private final Refund_Manager  refundManager;
    private final Event_Fee_Manager feeManager;

    private JTabbedPane tabbedPane;

    private JTable paymentTable;
    private DefaultTableModel paymentModel;
    private JLabel paymentTotalLabel;

    private JTable refundTable;
    private DefaultTableModel refundModel;
    private JLabel refundTotalLabel;

    private JTable outstandingTable;
    private DefaultTableModel outstandingModel;
    private JLabel outstandingTotalLabel;

    private JButton refreshButton;
    private JButton exportButton;

    public Financial_Report_GUI(Payment_Manager paymentManager,
                                Refund_Manager refundManager,
                                Event_Fee_Manager feeManager) {
        this.paymentManager = paymentManager;
        this.refundManager  = refundManager;
        this.feeManager     = feeManager;

        setTitle("Financial Report");
        setSize(1000, 620);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        buildTabs();
        buildButtonPanel();
        loadAllReports();
    }

    private void buildTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 13));

        tabbedPane.addTab("Payment Summary",     buildPaymentTab());
        tabbedPane.addTab("Refund Summary",      buildRefundTab());
        tabbedPane.addTab("Outstanding Balance", buildOutstandingTab());

        add(tabbedPane, BorderLayout.CENTER);
    }

    private JPanel buildPaymentTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        String[] cols = {"Event ID", "Event Name", "No. of Payments", "Total Paid (RM)"};
        paymentModel = readOnlyModel(cols);
        paymentTable = styleTable(new JTable(paymentModel));
        paymentTotalLabel = styleTotalLabel("Total Payments: RM 0.00");

        panel.add(new JScrollPane(paymentTable), BorderLayout.CENTER);
        panel.add(paymentTotalLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildRefundTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        String[] cols = {"Event ID", "Event Name", "No. of Refunds", "Total Refunded (RM)"};
        refundModel = readOnlyModel(cols);
        refundTable = styleTable(new JTable(refundModel));
        refundTotalLabel = styleTotalLabel("Total Refunds: RM 0.00");

        panel.add(new JScrollPane(refundTable), BorderLayout.CENTER);
        panel.add(refundTotalLabel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildOutstandingTab() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        String[] cols = {"Event ID", "Event Name", "Expected (RM)",
                "Paid (RM)", "Refunded (RM)", "Outstanding (RM)"};
        outstandingModel = readOnlyModel(cols);
        outstandingTable = styleTable(new JTable(outstandingModel));
        outstandingTotalLabel = styleTotalLabel("Total Outstanding: RM 0.00");

        panel.add(new JScrollPane(outstandingTable), BorderLayout.CENTER);
        panel.add(outstandingTotalLabel, BorderLayout.SOUTH);
        return panel;
    }

    private DefaultTableModel readOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.setFillsViewportHeight(true);
        return table;
    }

    private JLabel styleTotalLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 14));
        label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        return label;
    }


    private void buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        exportButton  = new JButton("Export CSV");
        refreshButton = new JButton("Refresh");

        exportButton.addActionListener(e -> handleExport());
        refreshButton.addActionListener(e -> {
            paymentManager.reload();
            refundManager.reload();
            loadAllReports();
        });

        panel.add(exportButton);
        panel.add(refreshButton);
        add(panel, BorderLayout.SOUTH);
    }


    private void loadAllReports() {
        loadPaymentReport();
        loadRefundReport();
        loadOutstandingReport();
    }

    private void loadPaymentReport() {
        paymentModel.setRowCount(0);
        BigDecimal grandTotal = BigDecimal.ZERO;

        Map<String, BigDecimal> totals = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        Map<String, String> names = new HashMap<>();

        for (Payment p : paymentManager.getAllPayments()) {
            if (!p.isVerified()) continue;
            String eventId = p.getEventId();
            totals.merge(eventId, p.getAmount(), BigDecimal::add);
            counts.merge(eventId, 1, Integer::sum);
            names.putIfAbsent(eventId, p.getEventName());
        }

        for (String eventId : totals.keySet()) {
            BigDecimal total = totals.get(eventId);
            paymentModel.addRow(new Object[]{
                    eventId,
                    names.get(eventId),
                    counts.get(eventId),
                    total.toPlainString()
            });
            grandTotal = grandTotal.add(total);
        }
        paymentTotalLabel.setText("Total Payments: RM " + fmt(grandTotal));
    }

    private void loadRefundReport() {
        refundModel.setRowCount(0);
        BigDecimal grandTotal = BigDecimal.ZERO;

        Map<String, BigDecimal> totals = new HashMap<>();
        Map<String, Integer> counts = new HashMap<>();
        Map<String, String> names = new HashMap<>();

        for (Refund r : refundManager.getAllRefunds()) {
            if (!r.isApproved()) continue;
            String eventId = r.getEventId();
            totals.merge(eventId, r.getAmount(), BigDecimal::add);
            counts.merge(eventId, 1, Integer::sum);
            names.putIfAbsent(eventId, r.getEventName());
        }

        for (String eventId : totals.keySet()) {
            BigDecimal total = totals.get(eventId);
            refundModel.addRow(new Object[]{
                    eventId,
                    names.get(eventId),
                    counts.get(eventId),
                    total.toPlainString()
            });
            grandTotal = grandTotal.add(total);
        }
        refundTotalLabel.setText("Total Refunds: RM " + fmt(grandTotal));
    }

    private void loadOutstandingReport() {
        outstandingModel.setRowCount(0);
        BigDecimal grandOutstanding = BigDecimal.ZERO;

        // Union of event IDs across payments, refunds, and fees
        Map<String, String> eventNames = new HashMap<>();
        Set<String> eventIds = new LinkedHashSet<>();

        for (Payment p : paymentManager.getAllPayments()) {
            eventIds.add(p.getEventId());
            eventNames.putIfAbsent(p.getEventId(), p.getEventName());
        }
        for (Refund r : refundManager.getAllRefunds()) {
            eventIds.add(r.getEventId());
            eventNames.putIfAbsent(r.getEventId(), r.getEventName());
        }

        for (Event_Fees fee : feeManager.getEventFeeList()) {
            String id = fee.getEventId();
            if (id != null && !id.isEmpty()) {
                eventIds.add(id);
                eventNames.putIfAbsent(id, fee.getEventName());
            }
        }

        for (String eventId : eventIds) {
            BigDecimal paid     = paymentManager.getTotalVerifiedAmountForEvent(eventId);
            BigDecimal refunded = refundManager.getTotalApprovedAmountForEvent(eventId);
            BigDecimal netPaid  = paid.subtract(refunded);
            BigDecimal expected = getExpectedForEvent(eventId);
            BigDecimal outstanding = expected.subtract(netPaid);

            outstandingModel.addRow(new Object[]{
                    eventId,
                    eventNames.get(eventId),
                    expected.toPlainString(),
                    paid.toPlainString(),
                    refunded.toPlainString(),
                    outstanding.toPlainString()
            });
            grandOutstanding = grandOutstanding.add(outstanding);
        }
        outstandingTotalLabel.setText("Total Outstanding: RM " + fmt(grandOutstanding));
    }

    private BigDecimal getExpectedForEvent(String eventId) {
        return feeManager.getFeeAmountByEventId(eventId);
    }


    private String fmt(BigDecimal b) {
        return b.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }


    private void handleExport() {
        int tab = tabbedPane.getSelectedIndex();
        String[] names = {"Payment Summary", "Refund Summary", "Outstanding Balance"};
        JOptionPane.showMessageDialog(this,
                "Will export: " + names[tab] + "\n(CSV export to be implemented later)",
                "Export", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        Payment_Manager    pm = new Payment_Manager("src/txt_file/Payments.txt");
        Refund_Manager     rm = new Refund_Manager("src/txt_file/refunds.txt", pm);
        Event_Fee_Manager  fm = new Event_Fee_Manager();

        SwingUtilities.invokeLater(() ->
                new Financial_Report_GUI(pm, rm, fm).setVisible(true));
    }
}
