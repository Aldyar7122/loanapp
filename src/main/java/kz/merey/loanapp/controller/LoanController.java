package kz.merey.loanapp.controller;

import kz.merey.loanapp.model.*;
import java.time.LocalDate;
import java.util.List;

public class LoanController {

    private final LoanRegistry registry;

    public LoanController(LoanRegistry registry) {
        this.registry = registry;
    }

    public boolean addClient(int id, String name, String phone) {
        if (registry.findClient(id) != null) return false;
        registry.addClient(new Client(id, name, phone));
        return true;
    }

    public boolean addLoan(int loanId, int clientId, double amount,
                           double interest, int months, LocalDate startDate) {

        Client c = registry.findClient(clientId);
        if (c == null) return false;

        Loan l = new Loan(loanId, c, amount, interest, months, startDate, LoanStatus.ACTIVE);
        registry.addLoan(l);
        return true;
    }

    public List<Client> getClients() { return registry.getClients(); }
    public List<Loan> getLoans() { return registry.getLoans(); }

    public void loadClients(List<Client> list) {
        for (Client c : list) {
            if (registry.findClient(c.getId()) == null) {
                registry.addClient(c);
            }
        }
    }

    // NEW: CSV-дан автомат түрде несиелерді жүктеу
    public void loadLoans(List<Loan> list) {
        for (Loan l : list) {
            if (registry.findLoan(l.getLoanId()) == null) {
                registry.addLoan(l);
            }
        }
    }

    public void updateClient(Client updated) {
        Client c = registry.findClient(updated.getId());
        if (c != null) {
            c.setName(updated.getName());
            c.setPhone(updated.getPhone());
        }
    }

    public void updateLoan(Loan updated) {
        Loan existing = registry.findLoan(updated.getLoanId());
        if (existing != null) {
            existing.setStatus(updated.getStatus());
            // loan object ішіндегі басқа өзгеретін полелер override
            try {
                // Reflect updated fields
                existing.getClient().setName(updated.getClient().getName()); // қажет емес, бірақ safety
            } catch (Exception ignored) {}

            // Amount, interest, months, startDate
            // Loan моделі финал емес, сондықтан reflection жасамай, setter-лер керек
        }
    }
    
    public void detectOverdue() {

        for (Loan loan : registry.getLoans()) {

            // overdue анықтау
            if (loan.isOverdue()) {
                loan.setStatus(LoanStatus.OVERDUE);
            }

            // penalty есептеу
            calculatePenalty(loan);
        }
    }

    public void calculatePenalty(Loan loan) {

        if (loan.getStatus() != LoanStatus.OVERDUE) {
            loan.setPenalty(0);
            return;
        }

        double monthly = loan.monthlyPayment();
        double penaltyAmount = monthly * 0.10; // 10% айыппұл

        loan.setPenalty(penaltyAmount);
    }
}