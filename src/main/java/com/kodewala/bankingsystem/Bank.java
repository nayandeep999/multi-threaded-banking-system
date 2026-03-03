package com.kodewala.bankingsystem;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.kodewala.bankingsystem.exceptions.InsufficientFundsException;

public class Bank {

	private final Map<String, BankAccount> accounts;

	public Bank() {
		this.accounts = Collections.synchronizedMap(new HashMap<>());
	}

	public void createAccount(String accountNumber, String holderName, double balance) {
		if (accounts.containsKey(accountNumber)) {
			throw new IllegalArgumentException("Account already exists: " + accountNumber);
		}
		if (balance < 0) {
			throw new IllegalArgumentException("Initial balance cannot be negative");
		}

		BankAccount acc = new BankAccount(accountNumber, holderName, balance);
		accounts.put(accountNumber, acc);
		System.out.println("Account created: " + accountNumber);
	}

	public BankAccount getAccount(String accountNumber) {
		BankAccount acc = accounts.get(accountNumber);
		if (acc == null) {
			throw new IllegalArgumentException("Invalid account number: " + accountNumber);
		}
		return acc;
	}

	public void transfer(String fromAccNum, String toAccNum, double amount) throws InsufficientFundsException {

		if (fromAccNum.equals(toAccNum)) {
			throw new IllegalArgumentException("Cannot transfer to same account");
		}
		if (amount <= 0) {
			throw new IllegalArgumentException("Amount must be positive");
		}

		BankAccount fromAcc = getAccount(fromAccNum);
		BankAccount toAcc = getAccount(toAccNum);

		BankAccount first = fromAccNum.compareTo(toAccNum) < 0 ? fromAcc : toAcc;
		BankAccount second = first == fromAcc ? toAcc : fromAcc;

		ReentrantLock firstLock = first.getLock();
		ReentrantLock secondLock = second.getLock();

		firstLock.lock();
		secondLock.lock();
		try {
			if (amount > fromAcc.getBalance()) {

				fromAcc.getTransactions()
						.add(new Transaction(TransactionType.DEBIT, amount, LocalDateTime.now(),
								TransactionStatus.FAILURE, "Transfer failed - Insufficient funds to " + toAccNum
										+ " via " + Thread.currentThread().getName()));

				throw new InsufficientFundsException("Insufficient balance in account: " + fromAccNum);
			}

			fromAcc.debit(amount, amount + "₹ transferred to " + toAccNum + " via " + Thread.currentThread().getName());

			toAcc.credit(amount, amount + "₹ received from " + fromAccNum + " via " + Thread.currentThread().getName());

		} finally {
			secondLock.unlock();
			firstLock.unlock();
		}
	}

}