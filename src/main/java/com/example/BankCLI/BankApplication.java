package com.example.BankCLI;

import java.math.BigDecimal;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.boot.autoconfigure.security.SecurityProperties.User;

import com.example.BankCLI.services.AccountService;
import com.example.BankCLI.services.TransactionService;
import com.example.BankCLI.services.UserService;

import com.example.BankCLI.models.AccountModel;
import com.example.BankCLI.models.TransactionModel;
import com.example.BankCLI.models.UserModel;

import com.example.BankCLI.repositories.AccountRepository;
import com.example.BankCLI.repositories.UserRepository;

import java.util.List;

// spring init --build=maven --java-version=17 --dependencies=web BankCLI - to set spring environment
// mvn spring-boot:run

@SpringBootApplication
public class BankApplication implements CommandLineRunner {

	@Autowired
	private UserService userService;

	@Autowired
	private AccountService accountService;

	@Autowired
	private TransactionService transactionService;

	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private UserModel loggedInUser = null;

	public static void main(String[] args) {
		SpringApplication.run(BankApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		Scanner scanner = new Scanner(System.in);
		System.out.println("=== Welcome to Bank CLI ===");

		boolean running = true;

		while (running) {
			if (loggedInUser == null) {
				// Main Menu
				System.out.println("\n Choose an option to continue");
				System.out.println("1. Create an account");
				System.out.println("2. Login");
				System.out.println("3. Exit");
				System.out.print("Enter choice: ");
				int choice = scanner.nextInt();
				scanner.nextLine();

				switch (choice) {
					case 1:
						handleUserRegistration(scanner);
						break;

					case 2:
						handleLogin(scanner);
						break;

					case 3:
						System.out.println("Exiting Bank ClI, See you Soon!");
						running = false;
						break;

					default:
						System.out.println("Invalid Choice. Try again!");

				}
				// Loggin Menu
			} else {
				System.out.println("\n=== Logged in as " + loggedInUser.getUsername() + " === ");
				System.out.println("Ensure to set your pin in the SETTINGS before making a transaction ");
				System.out.println("1. View Account Info");
				System.out.println("2. Transfer");
				System.out.println("3. Withdraw");
				System.out.println("4. Transactions");
				System.out.println("5. settings");
				System.out.println("6. Logout");
				System.out.println("7. Exit");
				System.out.print("Enter choice: ");

				int choice = scanner.nextInt();
				scanner.nextLine();

				switch (choice) {
					// account details
					case 1 -> userService.viewAccountDetails(loggedInUser);

					// Transfer
					case 2 -> {
						String fromAccountNumber = loggedInUser.getAccount().getAccountNumber();

						System.out.print("Enter recipient account number: ");
						String toAccountNumber = scanner.nextLine();

						System.out.print("Enter amount to transfer: ");
						BigDecimal amount;
						try {
							amount = new BigDecimal(scanner.nextLine().trim());
						} catch (NumberFormatException e) {
							System.out.println("Invalid amount. Please enter a valid number.");
							return;
						}

						AccountModel recipientAccount = accountRepository.findByAccountNumber(toAccountNumber)
								.orElseThrow(() -> new RuntimeException("Receiver account not found"));

						if (loggedInUser.getPin() == null) {
							System.out.println("You have not set a PIN yet. Please go to Settings first.");
							return;
						}

						String pinInput = readMaskedInput("Enter your 4-digit PIN to confirm: ");

						if (!passwordEncoder.matches(pinInput, loggedInUser.getPin())) {
							System.out.println("Incorrect PIN. Transaction cancelled.");
							return;
						}

						String client = recipientAccount.getUser().getUsername();

						try {
							accountService.transfer(fromAccountNumber, toAccountNumber, amount);
							System.out.println("Transfer to " + client + " Successful!");
						} catch (Exception e) {
							System.out.println("Transfer failed: " + e.getMessage());
						}
					}

					// Withdraw
					case 3 -> {
						String accountNumber = loggedInUser.getAccount().getAccountNumber();

						System.out.print("Enter amount to withdraw: ");
						BigDecimal amount = scanner.nextBigDecimal();
						scanner.nextLine();

						if (loggedInUser.getPin() == null) {
							System.out.println("You have not set a PIN yet. Please go to Settings first.");
							return;
						}

						String pinInput = readMaskedInput("Enter your 4-digit PIN to confirm: ");

						if (!passwordEncoder.matches(pinInput, loggedInUser.getPin())) {
							System.out.println("Incorrect PIN. Transaction cancelled.");
							return;
						}

						try {
							accountService.withdraw(accountNumber, amount);
							System.out.println("Withdrawal successful!");
						} catch (Exception e) {
							System.out.println("Withdrawal failed: " + e.getMessage());
						}
					}
					// view transactions
					case 4 -> {
						AccountModel account = loggedInUser.getAccount();
						List<TransactionModel> transactions = transactionService.getTransactionsByAccount(account);

						if (transactions.isEmpty()) {
							System.out.println("No transactions found.");
						} else {
							System.out.println("\n=== Transaction History ===");
							for (TransactionModel txn : transactions) {
								System.out.println(
										txn.getType() + " | ₦" + txn.getAmount() + " | "
												+ txn.getTimestamp());
							}
						}
					}

					// settings
					case 5 -> {
						settingsMenu(loggedInUser);
					}

					case 6 -> {
						loggedInUser = null;
						System.out.println("Logged out successfully");
					}

					case 7 -> {
						System.out.println("Exiting Bank CLI...");
						running = false;
					}

					default -> System.out.println("Invalid Choice. Try Again!");
				}

			}

		}
		scanner.close();
	}

	private void handleUserRegistration(Scanner scanner) {
		System.out.println("Enter email: ");
		String email = scanner.nextLine();

		System.out.println("Enter username: ");
		String username = scanner.nextLine();

		String password = readMaskedInput("Enter password: ");

		try {
			var newUser = userService.registerUser(email, password, username);
			System.out.println("\n Your Account has been created successfully");
			System.out.println("Username " + newUser.getUsername());
			System.out.println("Account number " + newUser.getAccount().getAccountNumber());
			System.out.println("Balance: ₦" + newUser.getAccount().getBalance());

		} catch (Exception e) {
			System.out.println("Error creating user " + e.getMessage());
		}
	}

	private void handleLogin(Scanner scanner) {
		System.out.println("Enter email: ");
		String email = scanner.nextLine();

		String password = readMaskedInput("Enter password: ");

		var user = userService.login(email, password);
		if (user != null) {
			loggedInUser = user;
			System.out.println("\n Login successful! Welcome, " + user.getUsername());
		} else {
			System.out.println("Login failed. Invalid Credentials, Try again!");
		}
	}

	private void settingsMenu(UserModel user) {
		while (true) {
			System.out.println("\n === SETTINGS ===");
			System.out.println("1. set pin");
			System.out.println("2. change pin");
			System.out.println("3. Reset Pin");
			System.out.println("4. change password");
			System.out.println("5. Back");

			System.out.println("Enter choice ");
			Scanner scanner = new Scanner(System.in);
			int choice = scanner.nextInt();
			scanner.nextLine();

			switch (choice) {
				case 1:
					if (user.getPin() != null) {
						System.out.println("Pin already set, use change pin instead");
					} else {
						String newPin = readMaskedInput("Enter pin 4-digit PIN: ");

						if (!newPin.matches("\\d{4}")) {
							System.out.println("PIN must be exactly 4 digits.");
							return;
						}

						user.setPin(passwordEncoder.encode(newPin));
						userRepository.save(user);
						System.out.println("Pin set successfully!");
					}
					break;
				case 2:
					// change
					String oldPin = readMaskedInput("Enter old 4-digit PIN: ");

					if (!oldPin.matches("\\d{4}")) {
						System.out.println("PIN must be exactly 4 digits.");
						return;
					}

					if (user.getPin() != null && passwordEncoder.matches(oldPin, user.getPin())) {
						String newPin = readMaskedInput("Enter new 4-digit PIN: ");

						if (!newPin.matches("\\d{4}")) {
							System.out.println("PIN must be exactly 4 digits.");
							return;
						}
						user.setPin(passwordEncoder.encode(newPin));
						userRepository.save(user);
						System.out.println("Pin changed successfully");
					} else {
						System.out.println("Incorrect PIN!. Try again!");
					}
					break;
				case 3:
					String pword = readMaskedInput("Enter your password to reset PIN: ");

					if (user.getPassword().equals(pword)) {
						String newPin = readMaskedInput("Enter new 4-digit PIN: ");

						if (!newPin.matches("\\d{4}")) {
							System.out.println(" PIN must be exactly 4 digits.");
							return;
						}

						user.setPin(passwordEncoder.encode(newPin));
						userRepository.save(user);

						System.out.println("PIN reset successfully!");
					} else {
						System.out.println("Incorrect password!. Try again!");
					}
					break;
				case 4:
					// change password
					String oldPword = readMaskedInput("Enter old password: ");

					if (user.getPassword().equals(oldPword)) {
						String newPword = readMaskedInput("Enter new password: ");
						user.setPin(passwordEncoder.encode(newPword));
						userRepository.save(user);
						System.out.println("Password changed successfully!");
					} else {
						System.out.println("Incorrect old password");
					}
					break;
				case 5:
					return;

				default:
					System.out.println("Invalid Choice!. Try Again!");
			}
		}
	}

	private String readMaskedInput(String prompt) {
		System.out.print(prompt);

		StringBuilder input = new StringBuilder();
		try {
			while (true) {
				int ch = System.in.read();

				if (ch == '\n' || ch == '\r') { // Enter pressed
					System.out.println();
					break;
				} else if (ch == 8 || ch == 127) { // Backspace pressed
					if (input.length() > 0) {
						input.deleteCharAt(input.length() - 1);
						System.out.print("\b \b"); // remove last '*'
					}
				} else {
					input.append((char) ch);
					System.out.print("*"); // mask input
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		return input.toString();
	}

}
