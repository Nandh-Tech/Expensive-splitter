package com.nandha.expensesplitter.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ExpenseService {

    public List<String> processExpense(String text) {

        Map<String, Double> balances = new HashMap<>();

        // Parse natural-language text into structured expenses
        List<Expense> expenses = parseExpenses(text);

        System.out.println("EXPENSES FOUND: " + expenses.size());

        // ==================================
        // STEP 1: CALCULATE NET BALANCES
        // ==================================

        for (Expense expense : expenses) {

            if (expense.participants.isEmpty()) {
                continue;
            }

            double share =
                    expense.amount / expense.participants.size();

            // Person who paid gets credit for the full amount
            balances.put(
                    expense.payer,
                    balances.getOrDefault(expense.payer, 0.0)
                            + expense.amount
            );

            // Participants are charged their share
            for (String participant : expense.participants) {

                balances.put(
                        participant,
                        balances.getOrDefault(participant, 0.0)
                                - share
                );
            }
        }

        System.out.println("BALANCES: " + balances);

        // ==================================
        // STEP 2: CREATE CREDITORS/DEBTORS
        // ==================================

        PriorityQueue<PersonBalance> creditors =
                new PriorityQueue<>(
                        (a, b) -> Double.compare(b.amount, a.amount)
                );

        PriorityQueue<PersonBalance> debtors =
                new PriorityQueue<>(
                        (a, b) -> Double.compare(b.amount, a.amount)
                );

        for (Map.Entry<String, Double> entry : balances.entrySet()) {

            String person = entry.getKey();
            double balance = entry.getValue();

            // Ignore very small floating-point differences
            if (Math.abs(balance) < 0.01) {
                continue;
            }

            if (balance > 0) {

                creditors.offer(
                        new PersonBalance(person, balance)
                );

            } else {

                debtors.offer(
                        new PersonBalance(person, -balance)
                );
            }
        }

        // ==================================
        // STEP 3: MINIMIZE TRANSACTIONS
        // ==================================

        List<String> settlements = new ArrayList<>();

        while (!creditors.isEmpty() && !debtors.isEmpty()) {

            PersonBalance creditor = creditors.poll();
            PersonBalance debtor = debtors.poll();

            double payment =
                    Math.min(creditor.amount, debtor.amount);

            settlements.add(
                    debtor.name
                            + " pays "
                            + creditor.name
                            + " ₹"
                            + String.format(
                                    Locale.US,
                                    "%.2f",
                                    payment
                            )
            );

            creditor.amount -= payment;
            debtor.amount -= payment;

            // Still needs to receive money
            if (creditor.amount > 0.01) {
                creditors.offer(creditor);
            }

            // Still owes money
            if (debtor.amount > 0.01) {
                debtors.offer(debtor);
            }
        }

        System.out.println("SETTLEMENTS: " + settlements);

        return settlements;
    }


    // ==================================
    // PARSE ALL EXPENSES
    // ==================================

    private List<Expense> parseExpenses(String text) {

        List<Expense> expenses = new ArrayList<>();

        /*
         Finds patterns like:

         Nandha paid ₹2000
         Arun paid 500
         Kumar paid ₹1200.50
        */

        Pattern paidPattern = Pattern.compile(
                "(?i)([A-Za-z]+)\\s+paid\\s+₹?\\s*(\\d+(?:\\.\\d+)?)"
        );

        Matcher matcher = paidPattern.matcher(text);

        List<MatchData> matches = new ArrayList<>();

        while (matcher.find()) {

            String payer = matcher.group(1).trim();

            double amount =
                    Double.parseDouble(matcher.group(2));

            matches.add(
                    new MatchData(
                            payer,
                            amount,
                            matcher.start(),
                            matcher.end()
                    )
            );
        }

        // No valid "X paid amount" found
        if (matches.isEmpty()) {
            return expenses;
        }

        // Build each expense using the text between
        // this "paid" match and the next "paid" match
        for (int i = 0; i < matches.size(); i++) {

            MatchData current = matches.get(i);

            int detailStart = current.end;

            int detailEnd;

            if (i + 1 < matches.size()) {
                detailEnd = matches.get(i + 1).start;
            } else {
                detailEnd = text.length();
            }

            String details =
                    text.substring(detailStart, detailEnd).trim();

            List<String> participants =
                    extractParticipants(
                            details,
                            current.payer,
                            expenses
                    );

            if (!participants.isEmpty()) {

                Expense expense =
                        new Expense(
                                current.payer,
                                current.amount,
                                participants
                        );

                expenses.add(expense);

                System.out.println(
                        "FOUND EXPENSE -> "
                                + current.payer
                                + " paid "
                                + current.amount
                                + " for "
                                + participants
                );
            }
        }

        return expenses;
    }


    // ==================================
    // EXTRACT PARTICIPANTS
    // ==================================

    private List<String> extractParticipants(
            String details,
            String payer,
            List<Expense> previousExpenses
    ) {

        Set<String> participants = new LinkedHashSet<>();

        String cleanDetails =
                details.trim();

        String lower =
                cleanDetails.toLowerCase();

        // ----------------------------------
        // CASE 1: "for everyone"
        // ----------------------------------

        if (lower.contains("everyone")) {

            // Add all people discovered in previous expenses
            for (Expense expense : previousExpenses) {

                addPerson(
                        participants,
                        expense.payer
                );

                for (String participant :
                        expense.participants) {

                    addPerson(
                            participants,
                            participant
                    );
                }
            }

            // Add current payer
            addPerson(participants, payer);

            return new ArrayList<>(participants);
        }

        /*
         CASE 2:

         "for Arun, Kumar, Rahul"
         "for dinner for Arun, Kumar, Rahul"

         We take everything after the LAST "for".
        */

        int lastFor =
                lower.lastIndexOf("for ");

        String memberText;

        if (lastFor != -1) {

            memberText =
                    cleanDetails.substring(lastFor + 4);

        } else {

            // If no "for" exists, cannot determine participants
            return new ArrayList<>();
        }

        // Remove unwanted sentences
        memberText =
                memberText
                        .replaceAll("(?i)then.*", "")
                        .replaceAll("(?i)\\b[A-Za-z]+\\s+didn't\\s+eat.*", "")
                        .replaceAll("\\.", "")
                        .trim();

        // Support commas and "and"
        memberText =
                memberText.replaceAll(
                        "(?i)\\s+and\\s+",
                        ","
                );

        String[] names =
                memberText.split(",");

        for (String name : names) {

            String person =
                    name.trim();

            // Only accept simple names
            if (person.matches("[A-Za-z]+")) {
                addPerson(participants, person);
            }
        }

        return new ArrayList<>(participants);
    }


    // ==================================
    // ADD PERSON WITHOUT DUPLICATES
    // ==================================

    private void addPerson(
            Set<String> people,
            String name
    ) {

        // Prevent duplicates ignoring uppercase/lowercase
        for (String person : people) {

            if (person.equalsIgnoreCase(name)) {
                return;
            }
        }

        people.add(name.trim());
    }


    // ==================================
    // EXPENSE DATA
    // ==================================

    private static class Expense {

        String payer;
        double amount;
        List<String> participants;

        Expense(
                String payer,
                double amount,
                List<String> participants
        ) {

            this.payer = payer;
            this.amount = amount;
            this.participants = participants;
        }
    }


    // ==================================
    // REGEX MATCH DATA
    // ==================================

    private static class MatchData {

        String payer;
        double amount;
        int start;
        int end;

        MatchData(
                String payer,
                double amount,
                int start,
                int end
        ) {

            this.payer = payer;
            this.amount = amount;
            this.start = start;
            this.end = end;
        }
    }


    // ==================================
    // PRIORITY QUEUE DATA
    // ==================================

    private static class PersonBalance {

        String name;
        double amount;

        PersonBalance(
                String name,
                double amount
        ) {

            this.name = name;
            this.amount = amount;
        }
    }
}