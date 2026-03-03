package com.kodewala.bankingsystem;

import java.util.List;
import java.util.Random;

import com.kodewala.bankingsystem.exceptions.InsufficientFundsException;

public class User implements Runnable {
	private final Bank bank;
	private final List<String> listOfAccNums;
	private final int iterations;
	private final Random random = new Random();

	public User(Bank bank, List<String> listOfAccNums, int iterations) {
		this.bank = bank;
		if (listOfAccNums.size() < 1)
			throw new IllegalArgumentException("At least one account required");
		this.listOfAccNums = listOfAccNums;
		this.iterations = iterations;
	}

	@Override
	public void run() {

		for (int i = 0; i < iterations; i++) {
			int op = random.nextInt(3); // 0=deposit, 1=debit, 2=transfer
			double amount = (random.nextInt(5) + 1) * 100; // 100 - 500
			try {
				if (op == 0) {
					String accNum = pickRandomAccount();
					BankAccount bankAcc = bank.getAccount(accNum);
					bankAcc.credit(amount, amount + "₹ deposited by " + Thread.currentThread().getName());
					bankAcc.getTransactions().forEach(System.out::println);

				} else if (op == 1) {
					String accNum = pickRandomAccount();
					BankAccount bankAcc = bank.getAccount(accNum);
					bankAcc.withdraw(amount);
					bankAcc.getTransactions().forEach(System.out::println);
				} else {
					String fromAcc = pickRandomAccount();
					String toAcc = pickDifferentAccount(fromAcc);

					bank.transfer(fromAcc, toAcc, amount);
					bank.getAccount(fromAcc).getTransactions().forEach(System.out::println);
					bank.getAccount(toAcc).getTransactions().forEach(System.out::println);
				}
			} catch (InsufficientFundsException | IllegalArgumentException e) {
				System.out.println("[" + Thread.currentThread().getName() + "] " + e.getMessage());
			}

			try {
				Thread.sleep(50 + random.nextInt(100));
			} catch (InterruptedException ignored) {
			}

		}

	}

	private String pickRandomAccount() {
		return listOfAccNums.get(random.nextInt(listOfAccNums.size()));
	}

	private String pickDifferentAccount(String from) {
		String to;
		do {
			to = pickRandomAccount();
		} while (from.equals(to));

		return to;
	}

}
