import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import java.io.BufferedReader;
import java.io.PrintWriter;

public class DataHandler {
    private static final Path file = Path.of("data", "transactions.csv");

    private static final String header = "transaction_id,user_id,amount,description,category";
    
    public static void save(ArrayList<Transaction> transactions) throws IOException {

        Files.createDirectories(file.getParent());

        try (PrintWriter pw = new PrintWriter(Files.newBufferedWriter(file))) {
            pw.println(header);

            for (Transaction transaction : transactions) {
                pw.println(transaction.toCsv());
            }
        }
    }

    public static ArrayList<Transaction> load() throws IOException {
        ArrayList<Transaction> transactions = new ArrayList<>();

        if (Files.notExists(file)) {
            return transactions;
        }

        try (BufferedReader reader = Files.newBufferedReader(file)) {
            if (!header.equals(reader.readLine())) {
                throw new IOException("Invalid CSV header.");
            }

            String line;
            while ((line = reader.readLine()) != null) {
                ArrayList<String> fields = splitCsv(line);

                if (fields.size() != 5) {
                    throw new IOException("Invalid transaction row.");
                }

                try {
                    transactions.add(new Transaction(
                            Integer.parseInt(fields.get(0)),
                            Integer.parseInt(fields.get(1)),
                            Double.parseDouble(fields.get(2)),
                            fields.get(3),
                            fields.get(4)
                    ));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid number in CSV.", e);
                }
            }
        }

        return transactions;
    }

    private static ArrayList<String> splitCsv(String line) {
        ArrayList<String> fields = new ArrayList<>();
        String field = "";
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);

            if (c == '"') {
                if (insideQuotes && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field += '"';
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (c == ',' && !insideQuotes) {
                fields.add(field);
                field = "";
            } else {
                field += c;
            }
        }

        fields.add(field);
        return fields;
    }

    private static final Path usersFile = Path.of("data", "users.csv");

    private static final String usersHeader = "user_id,username,password";

    public static void saveUsers(ArrayList<User> users) throws IOException {
        Files.createDirectories(usersFile.getParent());

        try (PrintWriter pw =
                new PrintWriter(Files.newBufferedWriter(usersFile))) {

            pw.println(usersHeader);

            for (User user : users) {
                pw.println(user.toCsv());
            }
        }
    }

    public static ArrayList<User> loadUsers() throws IOException {
        ArrayList<User> users = new ArrayList<>();

        if (Files.notExists(usersFile)) {
            return users;
        }

        try (BufferedReader reader = Files.newBufferedReader(usersFile)) {
            if (!usersHeader.equals(reader.readLine())) {
                throw new IOException("Invalid users CSV header.");
            }

            String line;

            while ((line = reader.readLine()) != null) {
                ArrayList<String> fields = splitCsv(line);

                if (fields.size() != 3) {
                    throw new IOException("Invalid user row.");
                }

                try {
                    users.add(new User(
                            Integer.parseInt(fields.get(0)),
                            fields.get(1),
                            fields.get(2)
                    ));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid user ID.", e);
                }
            }
        }

        return users;
    }

}