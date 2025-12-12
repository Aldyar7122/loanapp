package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.Client;

import javax.swing.*;
import java.awt.*;

public class EditClientForm extends JDialog {

    private final LoanController controller;
    private final Client client;

    private JTextField nameField;
    private JTextField phoneField;

    public EditClientForm(JFrame parent, LoanController controller, Client client) {
        super(parent, "Клиентті өңдеу", true);

        this.controller = controller;
        this.client = client;

        setSize(400, 350);
        setLayout(new GridLayout(6, 2, 10, 10));
        setLocationRelativeTo(parent);
        UIStyle.applyBackground(this);

        initFields();
        initButtons();

        setVisible(true);
    }

    private void initFields() {

        // ID — өзгертілмейді
        add(new JLabel("ID:"));
        JTextField idField = new JTextField(String.valueOf(client.getId()));
        idField.setEnabled(false);
        add(idField);

        // Name
        add(new JLabel("Аты-жөні:"));
        nameField = new JTextField(client.getName());
        add(nameField);

        // Phone
        add(new JLabel("Телефон:"));
        phoneField = new JTextField(client.getPhone());
        add(phoneField);
    }

    private void initButtons() {
        JButton saveBtn = UIStyle.roundedButton("Сақтау");
        JButton cancelBtn = UIStyle.roundedButton("Болдырмау");

        saveBtn.addActionListener(e -> saveChanges());
        cancelBtn.addActionListener(e -> dispose());

        add(saveBtn);
        add(cancelBtn);
    }

    private void saveChanges() {
        try {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "Барлық жолдарды толтырыңыз!",
                        "Қате", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Client updated = new Client(
                    client.getId(),
                    name,
                    phone
            );

            controller.updateClient(updated);

            JOptionPane.showMessageDialog(this, "Өзгерістер сақталды!");
            dispose();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Қате мәлімет!",
                    "Қате", JOptionPane.ERROR_MESSAGE);
        }
    }
}
