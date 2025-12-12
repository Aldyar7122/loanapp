package kz.merey.loanapp.ui;

import kz.merey.loanapp.model.Loan;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PaymentScheduleWindow extends JDialog {

    private final Loan loan;
    private JTable table;

    public PaymentScheduleWindow(JFrame parent, Loan loan) {
        super(parent, "Төлем кестесі", true);

        this.loan = loan;

        setSize(700, 500);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(parent);
        UIStyle.applyBackground(this);

        initHeader();
        initTable();
        initCloseButton();

        setVisible(true);
    }

    private void initHeader() {
        JLabel lbl = new JLabel(
                "Несие төлем кестесі (Loan ID: " + loan.getLoanId() + ")",
                SwingConstants.CENTER
        );
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lbl.setForeground(new Color(200, 0, 0));

        add(lbl, BorderLayout.NORTH);
    }

    private void initTable() {

        String[] cols = {
                "Ай", "Айлық төлем", "Пайыз бөлімі", "Негізгі қарыз", "Қалған қарыз"
        };

        DefaultTableModel model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        UIStyle.styleTable(table);

        fillSchedule(model);

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void fillSchedule(DefaultTableModel model) {

        double amount = loan.getAmount();
        double monthly = loan.monthlyPayment();
        double rate = loan.getInterestRate() / 100 / 12;
        int months = loan.getTermMonths();

        for (int i = 1; i <= months; i++) {

            double interestPart = amount * rate;              // пайыз төлемі
            double principalPart = monthly - interestPart;    // негізгі қарыз
            amount -= principalPart;                         // қалған қарыз

            if (amount < 0) amount = 0;

            model.addRow(new Object[]{
                    i,
                    String.format("%.2f ₸", monthly),
                    String.format("%.2f ₸", interestPart),
                    String.format("%.2f ₸", principalPart),
                    String.format("%.2f ₸", amount)
            });
        }
    }

    private void initCloseButton() {
        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(255, 245, 245));

        JButton btn = UIStyle.roundedButton("Жабу");
        btn.addActionListener(e -> dispose());

        bottom.add(btn);

        add(bottom, BorderLayout.SOUTH);
    }
}