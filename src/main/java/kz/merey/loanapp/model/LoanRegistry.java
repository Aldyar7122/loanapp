package kz.merey.loanapp.model;

import java.util.ArrayList;
import java.util.List;

public class LoanRegistry {

    private final List<Client> clients = new ArrayList<>();
    private final List<Loan> loans = new ArrayList<>();

    public void addClient(Client c) {
        clients.add(c);
    }

    public Client findClient(int id) {
        return clients.stream()
                .filter(c -> c.getId() == id)
                .findFirst().orElse(null);
    }

    public List<Client> getClients() {
        return clients;
    }

    public void addLoan(Loan l) {
        loans.add(l);
    }

    public List<Loan> getLoans() {
        return loans;
    }

    public Loan findLoan(int loanId) {
        return loans.stream()
                .filter(l -> l.getLoanId() == loanId)
                .findFirst().orElse(null);
    }
}