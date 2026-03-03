package com.kodewala.bankingsystem;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import com.kodewala.bankingsystem.exceptions.InsufficientFundsException;

public class BankAccount {

	private final String accountNumber;
	private final String holderName;
	private double balance;
	private final List<Transaction> transactions;
	private final ReentrantLock lock = new ReentrantLock();

	public BankAccount(String accountNumber, String holderName, double balance) {
		if (accountNumber == null || accountNumber.trim().isEmpty()) {
			throw new IllegalArgumentException("Account number cannot be null or empty");
		}
		if (holderName == null || holderName.trim().isEmpty()) {
			throw new IllegalArgumentException("Holder name cannot be null or empty");
		}
		if (balance < 0) {
			throw new IllegalArgumentException("Initial balance cannot be negative");
		}

		this.accountNumber = accountNumber;
		this.holderName = holderName;
		this.balance = balance;
		// Thread-safe list
		this.transactions = Collections.synchronizedList(new ArrayList<>());
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public String getHolderName() {
		return holderName;
	}

	public double getBalance() {
		lock.lock();
		try {
			return balance;
		} finally {
			lock.unlock();
		}
	}

	public List<Transaction> getTransactions() {
		// Return a copy to prevent external modification
		synchronized (transactions) {
			return new ArrayList<>(transactions);
		}
	}

	public void deposit(double amount) {
		if (amount <= 0) {
			throw new IllegalArgumentException("Deposit amount must be positive");
		}

		lock.lock();
		try {
			balance += amount;
			Transaction t = new Transaction(TransactionType.CREDIT, amount, LocalDateTime.now(),
					TransactionStatus.SUCCESS, "Deposit by " + Thread.currentThread().getName());
			transactions.add(t);

			System.out.printf("[%s] Deposited ₹%.2f to Account %s | New Balance: ₹%.2f%n",
					Thread.currentThread().getName(), amount, accountNumber, balance);
		} finally {
			lock.unlock();
		}
	}

	public void withdraw(double amount) throws InsufficientFundsException {
		if (amount <= 0) {
			throw new IllegalArgumentException("Withdrawal amount must be positive");
		}

		lock.lock();
		try {
			if (amount > balance) {
				Transaction t = new Transaction(TransactionType.DEBIT, amount, LocalDateTime.now(),
						TransactionStatus.FAILURE, "Debit Failed - Insufficient funds in " + this.accountNumber
								+ " via " + Thread.currentThread().getName());
				transactions.add(t);

				throw new InsufficientFundsException("Insufficient balance. Available: ₹" + balance);
			}

			balance -= amount;
			Transaction t = new Transaction(TransactionType.DEBIT, amount, LocalDateTime.now(),
					TransactionStatus.SUCCESS, "Withdrawal by " + Thread.currentThread().getName());
			transactions.add(t);

			System.out.printf("[%s] Withdrew ₹%.2f from Account %s | New Balance: ₹%.2f%n",
					Thread.currentThread().getName(), amount, accountNumber, balance);
		} finally {
			lock.unlock();
		}
	}

	// Package-private method for Bank class to use during transfers
	ReentrantLock getLock() {
		return lock;
	}

	// Package-private method for Bank class to use during transfers
	void debit(double amount, String description) throws InsufficientFundsException {
		// Called ONLY when lock is already held by Bank.transfer()
		if (balance < amount) {
			getTransactions()
					.add(new Transaction(TransactionType.DEBIT, amount, LocalDateTime.now(), TransactionStatus.FAILURE,
							"Insufficient funds to debit" + " via " + Thread.currentThread().getName()));

			throw new InsufficientFundsException("Insufficient balance in account: " + this.accountNumber);
		}
		balance -= amount;
		Transaction t = new Transaction(TransactionType.DEBIT, amount, LocalDateTime.now(), TransactionStatus.SUCCESS,
				description);
		transactions.add(t);
	}

	// Package-private method for Bank class to use during transfers
	void credit(double amount, String description) {
		// Called ONLY when lock is already held by Bank.transfer()
		balance += amount;
		Transaction t = new Transaction(TransactionType.CREDIT, amount, LocalDateTime.now(), TransactionStatus.SUCCESS,
				description);
		transactions.add(t);
	}

	@Override
	public int hashCode() {
		return accountNumber.hashCode();
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;

		BankAccount acc = (BankAccount) obj;
		return accountNumber.equals(acc.accountNumber);
	}

	@Override
	public String toString() {
		return String.format("Account[%s, %s, Balance: ₹%.2f]", accountNumber, holderName, getBalance());
	}
}