package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.Client;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;

public class AddLoanForm extends JDialog {

    private final LoanController controller;

    private JComboBox<Client> clientBox;
    private JTextField loanIdField;
    private JTextField amountField;
    private JTextField interestField;
    private JTextField monthsField;
    private JTextField dateField;
    private JLabel paymentLabel;  // ай сайынғы төлем

    public AddLoanForm(JFrame parent, LoanController controller) {
        super(parent, "Несие беру", true);

        this.controller = controller;

        setSize(450, 500);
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
        loanIdField = new JTextField();
        add(loanIdField);

        // Client dropdown
        add(new JLabel("Клиент:"));
        clientBox = new JComboBox<>();
        controller.getClients().forEach(clientBox::addItem);
        add(clientBox);

        // Amount
        add(new JLabel("Несие сомасы:"));
        amountField = new JTextField();
        add(amountField);

        // Interest
        add(new JLabel("Жылдық пайыз (%):"));
        interestField = new JTextField();
        add(interestField);

        // Months
        add(new JLabel("Мерзім (ай):"));
        monthsField = new JTextField();
        add(monthsField);

        // Start date
        add(new JLabel("Басталу күні (YYYY-MM-DD):"));
        dateField = new JTextField(LocalDate.now().toString());
        add(dateField);

        // Calculated monthly payment
        add(new JLabel("Ай сайынғы төлем:"));
        paymentLabel = new JLabel("—");
        paymentLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        paymentLabel.setForeground(Color.RED);
        add(paymentLabel);

        // Auto-calc when fields change
        amountField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePayment());
        interestField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePayment());
        monthsField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePayment());
    }

    private void initButtons() {

        JButton addBtn = UIStyle.roundedButton("Несие беру");
        JButton cancelBtn = UIStyle.roundedButton("Болдырмау");

        addBtn.addActionListener(e -> addLoan());
        cancelBtn.addActionListener(e -> dispose());

        add(addBtn);
        add(cancelBtn);
    }

    // ---------------- АЙЛЫҚ ТӨЛЕМ ЕСЕПТЕУ ----------------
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

    // ---------------- НЕСИЕ БЕРУ ----------------
    private void addLoan() {
        try {
            int loanId = Integer.parseInt(loanIdField.getText());
            Client client = (Client) clientBox.getSelectedItem();

            double amount = Double.parseDouble(amountField.getText());
            double interest = Double.parseDouble(interestField.getText());
            int months = Integer.parseInt(monthsField.getText());
            LocalDate startDate = LocalDate.parse(dateField.getText());

            boolean ok = controller.addLoan(
                    loanId,
                    client.getId(),
                    amount,
                    interest,
                    months,
                    startDate
            );

            if (ok) {
                JOptionPane.showMessageDialog(this, "Несие сәтті берілді!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Қате: клиент немесе ID дұрыс емес!",
                        "Қате",
                        JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Деректерді дұрыс енгізіңіз!",
                    "Қате",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------- Document Listener Simplifier ----------------
    private interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);

        @Override
        default void insertUpdate(javax.swing.event.DocumentEvent e) { update(e); }

        @Override
        default void removeUpdate(javax.swing.event.DocumentEvent e) { update(e); }

        @Override
        default void changedUpdate(javax.swing.event.DocumentEvent e) { update(e); }
    }
}