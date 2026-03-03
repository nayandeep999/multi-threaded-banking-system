package com.kodewala.bankingsystem;

import java.time.LocalDateTime;

enum TransactionType {
	CREDIT, DEBIT,
}

enum TransactionStatus {
	SUCCESS, FAILURE
}

public class Transaction {
	private TransactionType type;
	private double amount;
	private LocalDateTime timestamp;
	private TransactionStatus status;
	private String description;

	public Transaction(TransactionType type, double amount, LocalDateTime timestamp, TransactionStatus status,
			String description) {
		this.type = type;
		this.amount = amount;
		this.timestamp = timestamp;
		this.status = status;
		this.description = description;
	}

	@Override
	public String toString() {
		return "Description: " + description + "\n" + "Type: " + type + "\n" + "Amount: ₹" + amount + "\n" + "Status: "
				+ status + "\n" + "Time: " + timestamp + "\n" + "----------------------------";
	}

}
