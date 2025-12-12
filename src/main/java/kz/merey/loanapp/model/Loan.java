package kz.merey.loanapp.model;

import java.time.LocalDate;

public class Loan {

    private int loanId;
    private Client client;
    private double amount;
    private double interestRate; // жылдық %
    private int termMonths;
    private LocalDate startDate;
    private LoanStatus status;
    private double penalty = 0;


    public Loan(int loanId, Client client, double amount,
                double interestRate, int termMonths,
                LocalDate startDate, LoanStatus status) {

        this.loanId = loanId;
        this.client = client;
        this.amount = amount;
        this.interestRate = interestRate;
        this.termMonths = termMonths;
        this.startDate = startDate;
        this.status = status;
    }

    public int getLoanId() { return loanId; }
    public Client getClient() { return client; }
    public double getAmount() { return amount; }
    public double getInterestRate() { return interestRate; }
    public int getTermMonths() { return termMonths; }
    public LocalDate getStartDate() { return startDate; }
    public LoanStatus getStatus() { return status; }

    public void setStatus(LoanStatus status) { this.status = status; }

    public double monthlyPayment() {
        // Annuitet formula:
        double r = interestRate / 100 / 12;
        return (amount * r) / (1 - Math.pow(1 + r, -termMonths));
    }

    public void setAmount(double amount) { this.amount = amount; }
    public void setInterestRate(double rate) { this.interestRate = rate; }
    public void setTermMonths(int months) { this.termMonths = months; }
    public void setStartDate(LocalDate date) { this.startDate = date; }

    public boolean isOverdue() {
        LocalDate today = LocalDate.now();
        // overdue шарты: басталған күннің үстіне 1 ай қойып, салыстыру
        LocalDate dueDate = startDate.plusMonths(1);

        return status == LoanStatus.ACTIVE && today.isAfter(dueDate);
    }

    public double getPenalty() { return penalty; }
    public void setPenalty(double penalty) { this.penalty = penalty; }

}