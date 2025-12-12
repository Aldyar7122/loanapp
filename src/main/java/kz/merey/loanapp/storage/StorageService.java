package kz.merey.loanapp.storage;

import kz.merey.loanapp.model.*;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StorageService {

    private static final String CLIENTS_FILE = "clients.csv";
    private static final String LOANS_FILE = "loans.csv";

    // ============ CLIENTS SAVE ============

    public static boolean saveClients(List<Client> clients) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(CLIENTS_FILE))) {

            bw.write("id,name,phone");
            bw.newLine();

            for (Client c : clients) {
                bw.write(c.getId() + "," +
                        escape(c.getName()) + "," +
                        c.getPhone());
                bw.newLine();
            }

            return true;

        } catch (Exception ex) {
            System.err.println("Client save error: " + ex.getMessage());
            return false;
        }
    }

    // ============ CLIENTS LOAD ============

    public static List<Client> loadClients() {
        List<Client> list = new ArrayList<>();
        File file = new File(CLIENTS_FILE);

        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(CLIENTS_FILE))) {

            String line = br.readLine(); // skip header

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = parseLine(line);
                if (p.length < 3) continue;

                int id = Integer.parseInt(p[0]);
                String name = p[1];
                String phone = p[2];

                list.add(new Client(id, name, phone));
            }

        } catch (Exception ex) {
            System.err.println("Client load error: " + ex.getMessage());
        }

        return list;
    }

    // ============ LOANS SAVE ============

    public static boolean saveLoans(List<Loan> loans) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(LOANS_FILE))) {

            bw.write("loanId,clientId,amount,interestRate,termMonths,startDate,status");
            bw.newLine();

            for (Loan l : loans) {
                bw.write(
                        l.getLoanId() + "," +
                        l.getClient().getId() + "," +
                        l.getAmount() + "," +
                        l.getInterestRate() + "," +
                        l.getTermMonths() + "," +
                        l.getStartDate() + "," +
                        l.getStatus().name()
                );
                bw.newLine();
            }

            return true;

        } catch (Exception ex) {
            System.err.println("Loan save error: " + ex.getMessage());
            return false;
        }
    }

    // ============ LOANS LOAD ============

    public static List<Loan> loadLoans(List<Client> existingClients) {
        List<Loan> list = new ArrayList<>();
        File file = new File(LOANS_FILE);

        if (!file.exists()) return list;

        try (BufferedReader br = new BufferedReader(new FileReader(LOANS_FILE))) {

            String line = br.readLine(); // skip header

            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;

                String[] p = parseLine(line);
                if (p.length < 7) continue;

                int loanId = Integer.parseInt(p[0]);
                int clientId = Integer.parseInt(p[1]);

                Client c = existingClients.stream()
                        .filter(cl -> cl.getId() == clientId)
                        .findFirst()
                        .orElse(null);

                if (c == null) continue;

                double amount = Double.parseDouble(p[2]);
                double interest = Double.parseDouble(p[3]);
                int months = Integer.parseInt(p[4]);
                LocalDate startDate = LocalDate.parse(p[5]);
                LoanStatus status = LoanStatus.valueOf(p[6]);

                list.add(new Loan(
                        loanId, c, amount, interest, months, startDate, status
                ));
            }

        } catch (Exception ex) {
            System.err.println("Loan load error: " + ex.getMessage());
        }

        return list;
    }

    // ============ HELPERS ============

    private static String escape(String s) {
        if (s.contains(",")) {
            return "\"" + s + "\"";
        }
        return s;
    }

    private static String[] parseLine(String line) {
        List<String> out = new ArrayList<>();
        boolean quote = false;
        StringBuilder sb = new StringBuilder();

        for (char c : line.toCharArray()) {
            if (c == '"') {
                quote = !quote;
                continue;
            }
            if (c == ',' && !quote) {
                out.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }

        out.add(sb.toString());
        return out.toArray(new String[0]);
    }
}