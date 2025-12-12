package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.Client;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClientsListView extends JDialog {

    private final LoanController controller;
    private JTable table;

    public ClientsListView(JFrame parent, LoanController controller) {
        super(parent, "Клиенттер тізімі", true);

        this.controller = controller;

        setSize(700, 500);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(parent);
        UIStyle.applyBackground(this);

        initTable();
        initButtons();

        setVisible(true);
    }

    // ---------------- TABLE ----------------
    private void initTable() {
        String[] cols = {"ID", "Аты-жөні", "Телефон"};

        DefaultTableModel model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        UIStyle.styleTable(table);

        refreshTable();

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private void refreshTable() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);

        List<Client> clients = controller.getClients();

        for (Client c : clients) {
            model.addRow(new Object[]{
                    c.getId(),
                    c.getName(),
                    c.getPhone()
            });
        }
    }

    // ---------------- BUTTONS ----------------
    private void initButtons() {
        JPanel bottom = new JPanel(new FlowLayout());
        bottom.setBackground(new Color(255, 245, 245));

        JButton refreshBtn = UIStyle.roundedButton("Жаңарту");
        JButton editBtn = UIStyle.roundedButton("Өңдеу");
        JButton deleteBtn = UIStyle.roundedButton("Өшіру");
        JButton exitBtn = UIStyle.roundedButton("Жабу");

        refreshBtn.addActionListener(e -> refreshTable());
        editBtn.addActionListener(e -> editClient());
        deleteBtn.addActionListener(e -> deleteClient());
        exitBtn.addActionListener(e -> dispose());

        bottom.add(refreshBtn);
        bottom.add(editBtn);
        bottom.add(deleteBtn);
        bottom.add(exitBtn);

        add(bottom, BorderLayout.SOUTH);
    }

    // ---------------- DELETE CLIENT ----------------
    private void deleteClient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Клиент таңдалмады!");
            return;
        }

        int clientId = (int) table.getValueAt(row, 0);

        // Before deleting, check: does client have loans?
        boolean hasLoans = controller.getLoans().stream()
                .anyMatch(l -> l.getClient().getId() == clientId);

        if (hasLoans) {
            JOptionPane.showMessageDialog(this,
                    "Қате: Клиентте несие бар! Алдымен несиелерін жабыңыз.",
                    "Қате",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        controller.getClients().removeIf(c -> c.getId() == clientId);

        JOptionPane.showMessageDialog(this, "Клиент өшірілді!");

        refreshTable();
    }

    private void editClient() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Клиент таңдалмады!");
            return;
        }

        int id = (int) table.getValueAt(row, 0);
        Client client = controller.getClients().stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);

        if (client != null) {
            new EditClientForm((JFrame) getParent(), controller, client);
            refreshTable();
        }
    }

}