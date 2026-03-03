package com.kodewala.bankingsystem;

import java.util.Arrays;
import java.util.List;

public class Main {
	public static void main(String[] args) throws InterruptedException {

		Bank bank = new Bank();
		bank.createAccount("1001", "A", 1000);
		bank.createAccount("1002", "B", 1000);
		bank.createAccount("1003", "C", 1000);

		List<String> ids = Arrays.asList("1001", "1002", "1003");

		Thread t1 = new Thread(new User(bank, ids, 5), "User-1");
		Thread t2 = new Thread(new User(bank, ids, 5), "User-2");
		Thread t3 = new Thread(new User(bank, ids, 5), "User-3");
		Thread t4 = new Thread(new User(bank, ids, 5), "User-4");
		Thread t5 = new Thread(new User(bank, ids, 5), "User-5");

		t1.start();
		t2.start();
		t3.start();
		t4.start();
		t5.start();

		t1.join();
		t2.join();
		t3.join();
		t4.join();
		t5.join();

		System.out.println("Final balances:");
		ids.forEach(id -> System.out.println(id + " => " + bank.getAccount(id).getBalance()));
	}
}