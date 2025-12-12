package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.Loan;
import kz.merey.loanapp.model.LoanStatus;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class LoansListView extends JDialog {

    private final LoanController controller;
    private JTable table;

    public LoansListView(JFrame parent, LoanController controller) {
        super(parent, "Несие тізімі", true);

        this.controller = controller;

        setSize(900, 600);
        setLayout(new BorderLayout(15, 15));
        setLocationRelativeTo(parent);
        UIStyle.applyBackground(this);

        initStats();
        initTable();
        initButtons();

        setVisible(true);
    }

    // -------------------- DASHBOARD STATS --------------------
    private void initStats() {
        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 15));
        stats.setBackground(new Color(255, 245, 245));
        stats.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        long total = controller.getLoans().size();
        long active = controller.getLoans().stream().filter(l -> l.getStatus() == LoanStatus.ACTIVE).count();
        long overdue = controller.getLoans().stream().filter(l -> l.getStatus() == LoanStatus.OVERDUE).count();
        long closed = controller.getLoans().stream().filter(l -> l.getStatus() == LoanStatus.CLOSED).count();

        stats.add(UIStyle.card("Барлық несие", String.valueOf(total)));
        stats.add(UIStyle.card("Белсенді", String.valueOf(active)));
        stats.add(UIStyle.card("Өтіп кеткен", String.valueOf(overdue)));
        stats.add(UIStyle.card("Жабылған", String.valueOf(closed)));

        add(stats, BorderLayout.NORTH);
    }

    // -------------------- TABLE --------------------
    private void initTable() {
        String[] cols = {
                "Loan ID", "Клиент", "Сома", "Пайыз", "Ай", "Басталу күні", "Статус", "Айлық төлем", "Айыппұл"
        };

        DefaultTableModel model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        UIStyle.styleTable(table);

        refreshTable();

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<Loan> loans = controller.getLoans();

        for (Loan l : loans) {
            model.addRow(new Object[]{
                    l.getLoanId(),
                    l.getClient().getName(),
                    l.getAmount(),
                    l.getInterestRate(),
                    l.getTermMonths(),
                    l.getStartDate(),
                    l.getStatus(),
                    String.format("%.2f ₸", l.monthlyPayment()),
                    (l.getPenalty() > 0) ? String.format("%.2f ₸", l.getPenalty()) : "—"
            });
        }
    }

    // -------------------- BUTTON BAR --------------------
    private void initButtons() {
        JPanel bottom = new JPanel(new FlowLayout());
        bottom.setBackground(new Color(255, 245, 245));

        JButton refreshBtn = UIStyle.roundedButton("Жаңарту");
        JButton editBtn = UIStyle.roundedButton("Өңдеу");
        JButton closeLoanBtn = UIStyle.roundedButton("Несиені жабу");
        JButton deleteBtn = UIStyle.roundedButton("Өшіру");
        JButton exitBtn = UIStyle.roundedButton("Жабу");

        refreshBtn.addActionListener(e -> refreshTable());
        editBtn.addActionListener(e -> editLoan());
        closeLoanBtn.addActionListener(e -> closeLoan());
        deleteBtn.addActionListener(e -> deleteLoan());
        exitBtn.addActionListener(e -> dispose());

        bottom.add(refreshBtn);
        bottom.add(editBtn);
        bottom.add(closeLoanBtn);
        bottom.add(deleteBtn);
        bottom.add(exitBtn);

        JButton overdueBtn = UIStyle.roundedButton("Overdue тексеру");
        overdueBtn.addActionListener(e -> checkOverdue());
        bottom.add(overdueBtn);

        JButton scheduleBtn = UIStyle.roundedButton("Кесте");
        scheduleBtn.addActionListener(e -> openSchedule());
        bottom.add(scheduleBtn);



        add(bottom, BorderLayout.SOUTH);
    }

    // -------------------- CLOSE LOAN --------------------
    private void closeLoan() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Несие таңдалмады!");
            return;
        }

        int loanId = (int) table.getValueAt(row, 0);
        Loan loan = controller.getLoans().stream()
                .filter(l -> l.getLoanId() == loanId)
                .findFirst()
                .orElse(null);

        if (loan == null) {
            JOptionPane.showMessageDialog(this, "Несие табылмады!");
            return;
        }

        loan.setStatus(LoanStatus.CLOSED);
        JOptionPane.showMessageDialog(this, "Несие жабылды!");

        refreshTable();
    }

    // -------------------- DELETE LOAN --------------------
    private void deleteLoan() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Несие таңдалмады!");
            return;
        }

        int loanId = (int) table.getValueAt(row, 0);

        controller.getLoans().removeIf(l -> l.getLoanId() == loanId);

        JOptionPane.showMessageDialog(this, "Несие өшірілді!");

        refreshTable();
    }

    private void editLoan() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Несие таңдалмады!");
            return;
        }

        int loanId = (int) table.getValueAt(row, 0);

        Loan loan = controller.getLoans().stream()
                .filter(l -> l.getLoanId() == loanId)
                .findFirst()
                .orElse(null);

        if (loan != null) {
            new EditLoanForm((JFrame) getParent(), controller, loan);
            refreshTable();
        }
    }

    private void checkOverdue() {
        controller.detectOverdue();
        refreshTable();

        JOptionPane.showMessageDialog(this, "Мерзімі өткен несиелер жаңартылды!");
    }

    private void openSchedule() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Несие таңдалмады!");
            return;
        }

        int loanId = (int) table.getValueAt(row, 0);

        Loan loan = controller.getLoans().stream()
                .filter(l -> l.getLoanId() == loanId)
                .findFirst()
                .orElse(null);

        if (loan != null) {
            new PaymentScheduleWindow((JFrame) getParent(), loan);
        }
    }

}
