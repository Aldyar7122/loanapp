package kz.merey.loanapp;

import kz.merey.loanapp.controller.LoanController;
import kz.merey.loanapp.model.LoanRegistry;
import kz.merey.loanapp.storage.StorageService;
import kz.merey.loanapp.ui.MainWindow;

import javax.swing.*;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Modern UI theme (optional)
        try {
            UIManager.setLookAndFeel(
                "javax.swing.plaf.nimbus.NimbusLookAndFeel"
            );
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {

            // Repository
            LoanRegistry registry = new LoanRegistry();

            // Controller
            LoanController controller = new LoanController(registry);

            // ---- AUTO-LOAD ----
            List clients = StorageService.loadClients();
            List loans = StorageService.loadLoans(clients);

            // Load into system
            controller.loadClients(clients);
            controller.loadLoans(loans);

            // Detect overdue + penalties
            controller.detectOverdue();

            // ---- START UI ----
            MainWindow window = new MainWindow(controller);

            // ---- AUTO-SAVE on close ----
            window.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    StorageService.saveClients(controller.getClients());
                    StorageService.saveLoans(controller.getLoans());
                    System.exit(0);
                }
            });
        });
    }
}