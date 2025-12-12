import java.util.HashMap;
import java.util.Random;
import java.util.Scanner;


class User {
    private String username;
    private String password;
    private String fullName;
    private String cardNumber;
    private String phoneNumber;
    private String email;
    private double balance;

    public User(String username, String password, String fullName,
                String cardNumber, String phoneNumber, String email, double balance) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.cardNumber = cardNumber;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.balance = balance;
    }


    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public String getCardNumber() { return cardNumber; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getEmail() { return email; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
}


public class BankSystem {
    private HashMap<String, User> usersByUsername = new HashMap<>();
    private HashMap<String, User> usersByCardNumber = new HashMap<>();
    private User currentUser = null;
    private Scanner scanner = new Scanner(System.in);
    private Random random = new Random();

    private String generateUniqueCardNumber() {
        String card;
        do {
            long num = Math.abs(random.nextLong()) % 1_000_000_000_000L; 
            card = "6037" + String.format("%012d", num);
        } while (usersByCardNumber.containsKey(card));
        return card;
    }

    private void register() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        if (usersByUsername.containsKey(username)) {
            System.out.println("Error: Username already exists!");
            return;
        }

        System.out.print("Password: ");
        String password = scanner.nextLine();

        System.out.print("Full Name: ");
        String fullName = scanner.nextLine();

        System.out.print("Phone Number (09xxxxxxxxx): ");
        String phone = scanner.nextLine();
        if (!phone.matches("09\\d{9}")) {
            System.out.println("Invalid phone number!");
            return;
        }

        System.out.print("Email (must end with aut.com): ");
        String email = scanner.nextLine();
        if (!email.matches(".+@aut\\.com")) {
            System.out.println("Invalid email! Must be like: ali@aut.com");
            return;
        }

        String cardNumber = generateUniqueCardNumber();
        User newUser = new User(username, password, fullName, cardNumber, phone, email, 50000.0);

        usersByUsername.put(username, newUser);
        usersByCardNumber.put(cardNumber, newUser);

        System.out.println("Registration successful!");
        System.out.println("Your card number: " + cardNumber);
    }

    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        User user = usersByUsername.get(username);

        if (user == null) {
            System.out.println("Username not found!");
            return;
        }

        System.out.print("Password: ");
        String password = scanner.nextLine();
        if (!user.getPassword().equals(password)) {
            System.out.println("Wrong password!");
            return;
        }

        currentUser = user;
        System.out.println("Welcome, " + user.getFullName() + "!");
    }

    private void transfer() {
        System.out.print("Destination Card Number: ");
        String destCard = scanner.nextLine();
        User destination = usersByCardNumber.get(destCard);

        if (destination == null) {
            System.out.println("Card number not found!");
            return;
        }
        if (destCard.equals(currentUser.getCardNumber())) {
            System.out.println("You cannot transfer to yourself!");
            return;
        }

        System.out.print("Amount: ");
        double amount;
        try {
            amount = Double.parseDouble(scanner.nextLine());
        } catch (Exception e) {
            System.out.println("Invalid amount!");
            return;
        }

        if (amount <= 0 || currentUser.getBalance() < amount) {
            System.out.println("Not enough balance or invalid amount!");
            return;
        }

        currentUser.setBalance(currentUser.getBalance() - amount);
        destination.setBalance(destination.getBalance() + amount);
        System.out.println("Transfer successful! New balance: " + currentUser.getBalance());
    }

    private void start() {
        while (true) {
            if (currentUser == null) {
                System.out.println("\n=== Bank System ===");
                System.out.println("1. Register");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Choose: ");
                String ch = scanner.nextLine();

                if (ch.equals("1")) register();
                else if (ch.equals("2")) login();
                else if (ch.equals("3")) { System.out.println("Goodbye!"); return; }
            } else {
                System.out.println("\n--- " + currentUser.getFullName() + " ---");
                System.out.println("Balance: " + currentUser.getBalance());
                System.out.println("1. Transfer Money");
                System.out.println("2. Logout");
                System.out.print("Choose: ");
                String ch = scanner.nextLine();

                if (ch.equals("1")) transfer();
                else if (ch.equals("2")) { currentUser = null; System.out.println("Logged out."); }
            }
        }
    }

    public static void main(String[] args) {
        new BankSystem().start();
    }
}
