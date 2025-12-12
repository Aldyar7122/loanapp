package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.Loan;
import kz.merey.loanapp.model.LoanStatus;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class EditLoanForm extends JDialog {

    private final LoanController controller;
    private final Loan loan;

    private JTextField amountField;
    private JTextField interestField;
    private JTextField monthsField;
    private JTextField dateField;
    private JComboBox<LoanStatus> statusBox;
    private JLabel paymentLabel;

    public EditLoanForm(JFrame parent, LoanController controller, Loan loan) {
        super(parent, "Несие өңдеу", true);

        this.controller = controller;
        this.loan = loan;

        setSize(450, 520);
        setLayout(new GridLayout(12, 2, 10, 10));
        setLocationRelativeTo(parent);
        UIStyle.applyBackground(this);

        initFields();
        initButtons();

        setVisible(true);
    }

    private void initFields() {

        // Loan ID
        add(new JLabel("Несие ID:"));
        JTextField idField = new JTextField(String.valueOf(loan.getLoanId()));
        idField.setEnabled(false);
        add(idField);

        // Amount
        add(new JLabel("Сома:"));
        amountField = new JTextField(String.valueOf(loan.getAmount()));
        add(amountField);

        // Interest rate
        add(new JLabel("Пайыздық мөлшерлеме (%):"));
        interestField = new JTextField(String.valueOf(loan.getInterestRate()));
        add(interestField);

        // Term (months)
        add(new JLabel("Мерзім (ай):"));
        monthsField = new JTextField(String.valueOf(loan.getTermMonths()));
        add(monthsField);

        // Start date
        add(new JLabel("Басталу күні:"));
        dateField = new JTextField(loan.getStartDate().toString());
        add(dateField);

        // Status dropdown
        add(new JLabel("Статус:"));
        statusBox = new JComboBox<>(LoanStatus.values());
        statusBox.setSelectedItem(loan.getStatus());
        add(statusBox);

        // Monthly payment
        add(new JLabel("Айлық төлем:"));
        paymentLabel = new JLabel(String.format("%.2f ₸", loan.monthlyPayment()));
        paymentLabel.setForeground(Color.RED);
        paymentLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        add(paymentLabel);

        // auto-update payment
        amountField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePayment());
        interestField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePayment());
        monthsField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePayment());
    }

    private void initButtons() {
        JButton saveBtn = UIStyle.roundedButton("Сақтау");
        JButton cancelBtn = UIStyle.roundedButton("Болдырмау");

        saveBtn.addActionListener(e -> saveChanges());
        cancelBtn.addActionListener(e -> dispose());

        add(saveBtn);
        add(cancelBtn);
    }

    // ---------------- MONTHLY PAYMENT RECALC ----------------
    private void updatePayment() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            double interest = Double.parseDouble(interestField.getText());
            int months = Integer.parseInt(monthsField.getText());

            double r = interest / 100 / 12;
            double payment = (amount * r) / (1 - Math.pow(1 + r, -months));

            paymentLabel.setText(String.format("%.2f ₸", payment));
        } catch (Exception ex) {
            paymentLabel.setText("—");
        }
    }

    // ---------------- SAVE ----------------
    private void saveChanges() {
        try {
            double amount = Double.parseDouble(amountField.getText());
            double interest = Double.parseDouble(interestField.getText());
            int months = Integer.parseInt(monthsField.getText());
            LocalDate date = LocalDate.parse(dateField.getText());
            LoanStatus status = (LoanStatus) statusBox.getSelectedItem();

            // update loan object
            loan.setAmount(amount);
            loan.setInterestRate(interest);
            loan.setTermMonths(months);
            loan.setStartDate(date);
            loan.setStatus(status);

            controller.updateLoan(loan);

            JOptionPane.showMessageDialog(this, "Өзгерістер сақталды!");
            dispose();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Мәліметтерді дұрыс енгізіңіз!",
                    "Қате", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Simplify document listener
    private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);
        default void insertUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        default void removeUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        default void changedUpdate(javax.swing.event.DocumentEvent e) { update(e); }
    }
}