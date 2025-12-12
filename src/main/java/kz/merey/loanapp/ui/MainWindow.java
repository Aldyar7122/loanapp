package kz.merey.loanapp.ui;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.Client;
import kz.merey.loanapp.model.Loan;
import kz.merey.loanapp.storage.StorageService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainWindow extends JFrame {

    private final LoanController controller;

    public MainWindow(LoanController controller) {

        this.controller = controller;

        setTitle("Несие беру және есепке алу жүйесі");
        setSize(700, 500);
        setLayout(new BorderLayout());
        UIStyle.applyBackground(this);

        // Auto-save when exiting
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                autoSave();
                System.exit(0);
            }
        });

        initMenu();
        initButtons();

        setLocationRelativeTo(null);
        setVisible(true);
        controller.detectOverdue();

    }

    // ================= MENU =================
    private void initMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu fileMenu = new JMenu("Файл");
        JMenuItem saveItem = new JMenuItem("CSV-ға сақтау");
        JMenuItem loadItem = new JMenuItem("CSV-дан жүктеу");

        saveItem.addActionListener(e -> manualSave());
        loadItem.addActionListener(e -> manualLoad());

        fileMenu.add(saveItem);
        fileMenu.add(loadItem);

        JMenu helpMenu = new JMenu("Көмек");
        JMenuItem aboutItem = new JMenuItem("Жүйе туралы");
        aboutItem.addActionListener(e ->
                JOptionPane.showMessageDialog(
                        this,
                        "Несие беру және есепке алу жүйесі\nНұсқа: 1.0\nАвтор: Алдияр",
                        "About",
                        JOptionPane.INFORMATION_MESSAGE
                )
        );

        helpMenu.add(aboutItem);

        bar.add(fileMenu);
        bar.add(helpMenu);

        setJMenuBar(bar);
    }

    private void initSidebar() {

        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(255, 235, 235)); // light red
        sidebar.setLayout(new GridLayout(6, 1, 10, 10));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));

        JButton homeBtn = UIStyle.roundedButton("Басты бет");
        JButton addClientBtn = UIStyle.roundedButton("Клиент қосу");
        JButton addLoanBtn = UIStyle.roundedButton("Несие беру");
        JButton loansBtn = UIStyle.roundedButton("Несие тізімі");
        JButton saveBtn = UIStyle.roundedButton("Сақтау");
        JButton exitBtn = UIStyle.roundedButton("Шығу");

        homeBtn.addActionListener(e -> {});
        addClientBtn.addActionListener(e -> openAddClient());
        addLoanBtn.addActionListener(e -> openAddLoan());
        loansBtn.addActionListener(e -> openLoansList());
        saveBtn.addActionListener(e -> manualSave());
        exitBtn.addActionListener(e -> exitApp());

        sidebar.add(homeBtn);
        sidebar.add(addClientBtn);
        sidebar.add(addLoanBtn);
        sidebar.add(loansBtn);
        sidebar.add(saveBtn);
        sidebar.add(exitBtn);

        add(sidebar, BorderLayout.WEST);
    }


    // ================= MAIN BUTTONS =================
    private void initButtons() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 250, 240));
        panel.setLayout(new GridLayout(4, 1, 15, 15));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 150, 50, 150));

        JButton addClientBtn = UIStyle.button("Клиент қосу");
        JButton clientsBtn = UIStyle.roundedButton("Клиенттер тізімі");
        JButton addLoanBtn = UIStyle.button("Несие беру");
        JButton loanListBtn = UIStyle.button("Несие тізімі");
        JButton exitBtn = UIStyle.button("Шығу");

        addClientBtn.addActionListener(e -> openAddClient());
        clientsBtn.addActionListener(e -> openClientsList());
        addLoanBtn.addActionListener(e -> openAddLoan());
        loanListBtn.addActionListener(e -> openLoansList());
        exitBtn.addActionListener(e -> exitApp());

        panel.add(addClientBtn);
        panel.add(clientsBtn);
        panel.add(addLoanBtn);
        panel.add(loanListBtn);
        panel.add(exitBtn);

        add(panel, BorderLayout.CENTER);
    }

    // ================= LOGIC =================

    private void openAddClient() {
        new AddClientForm(this, controller);
    }

    private void openAddLoan() {
        new AddLoanForm(this, controller);
    }

    private void openLoansList() {
        new LoansListView(this, controller);
    }

    private void exitApp() {
        autoSave();
        System.exit(0);
    }

    private void openClientsList() {
        new ClientsListView(this, controller);
    }


    // Manual save
    private void manualSave() {
        boolean ok1 = StorageService.saveClients(controller.getClients());
        boolean ok2 = StorageService.saveLoans(controller.getLoans());

        JOptionPane.showMessageDialog(
                this,
                (ok1 && ok2)
                        ? "Деректер сақталды!"
                        : "Сақтау кезінде қате шықты!",
                "Сақтау",
                (ok1 && ok2) ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
        );
    }

    // Manual load
    private void manualLoad() {
        List<Client> clients = StorageService.loadClients();
        List<Loan> loans = StorageService.loadLoans(clients);

        controller.loadClients(clients);
        controller.loadLoans(loans);

        JOptionPane.showMessageDialog(this, "Деректер жүктелді!");
    }

    // Auto-save on exit
    private void autoSave() {
        StorageService.saveClients(controller.getClients());
        StorageService.saveLoans(controller.getLoans());
    }


}
