package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;

import javax.swing.*;
import java.awt.*;

public class AddClientForm extends JDialog {

    private final LoanController controller;

    private JTextField idField;
    private JTextField nameField;
    private JTextField phoneField;

    public AddClientForm(JFrame parent, LoanController controller) {
        super(parent, "Клиент қосу", true);

        this.controller = controller;

        setSize(400, 350);
        setLayout(new GridLayout(7, 2, 10, 10));
        setLocationRelativeTo(parent);
        UIStyle.applyBackground(this);

        initFields();
        initButtons();

        setVisible(true);
    }

    private void initFields() {
        add(new JLabel("ID:"));
        idField = new JTextField();
        add(idField);

        add(new JLabel("Аты-жөні:"));
        nameField = new JTextField();
        add(nameField);

        add(new JLabel("Телефон:"));
        phoneField = new JTextField();
        add(phoneField);
    }

    private void initButtons() {
        JButton addBtn = UIStyle.roundedButton("Қосу");
        JButton cancelBtn = UIStyle.roundedButton("Болдырмау");

        addBtn.addActionListener(e -> addClient());
        cancelBtn.addActionListener(e -> dispose());

        add(addBtn);
        add(cancelBtn);
    }

    private void addClient() {
        try {
            int id = Integer.parseInt(idField.getText());
            String name = nameField.getText();
            String phone = phoneField.getText();

            boolean ok = controller.addClient(id, name, phone);

            if (ok) {
                JOptionPane.showMessageDialog(this, "Клиент сәтті қосылды!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Қате: ID бұрын қолданылған!", "Қате",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
        catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Деректерді дұрыс енгізіңіз!",
                    "Қате", JOptionPane.ERROR_MESSAGE);
        }
    }
}