package com.example.BankCLI;

import java.math.BigDecimal;
import java.util.Scanner;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
// import org.springframework.boot.autoconfigure.security.SecurityProperties.User;

import com.example.BankCLI.services.AccountService;
import com.example.BankCLI.services.TransactionService;
import com.example.BankCLI.services.UserService;
import com.example.BankCLI.models.AccountModel;
import com.example.BankCLI.models.TransactionModel;
import com.example.BankCLI.models.UserModel;
import com.example.BankCLI.repositories.AccountRepository;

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
				System.out.println("1. View Account Info");
				System.out.println("2. Transfer");
				System.out.println("3. Withdraw");
				System.out.println("4. Transactions");
				System.out.println("5. Logout");
				System.out.println("6. Exit");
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
						BigDecimal amount = scanner.nextBigDecimal();
						scanner.nextLine();

						AccountModel recipientAccount = accountRepository.findByAccountNumber(toAccountNumber)
								.orElseThrow(() -> new RuntimeException("Receiver account not found"));

						String client = recipientAccount.getUser().getUsername();

						try {
							accountService.transfer(fromAccountNumber, toAccountNumber, amount);
							System.out.println("Transfer to " + client + " Successful");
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

					case 5 -> {
						loggedInUser = null;
						System.out.println("Logged out successfully");
					}

					case 6 -> {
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

		System.out.println("set password: ");
		String password = scanner.nextLine();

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

		System.out.println("Enter pasword: ");
		String password = scanner.nextLine();

		var user = userService.login(email, password);
		if (user != null) {
			loggedInUser = user;
			System.out.println("\n Login successful! Welcome, " + user.getUsername());
		} else {
			System.out.println("Login failed. Invalid Credentials, Try again!");
		}
	}

}
