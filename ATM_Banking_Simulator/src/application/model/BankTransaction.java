package application.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class BankTransaction {

	private long transactionId;
	private int accountId;
	private String transactionType;
	private BigDecimal amount;
	private BigDecimal balanceAfter;
	private Timestamp transactionTime;
	
	
	public BankTransaction(long transactionId, int accountId, String transactionType, BigDecimal amount,
			BigDecimal balanceAfter, Timestamp transactionTime) {
		super();
		this.transactionId = transactionId;
		this.accountId = accountId;
		this.transactionType = transactionType;
		this.amount = amount;
		this.balanceAfter = balanceAfter;
		this.transactionTime = transactionTime;
	}

	public long getTransactionId() {
		return transactionId;
	}
	
	public int getAccountId() {
		return accountId;
	}
	
	public String getTransactionType() {
		return transactionType;
	}
	
	public BigDecimal getAmount() {
		return amount;
	}

	public BigDecimal getBalanceAfter() {
		return balanceAfter;
	}

	public Timestamp getTransactionTime() {
		return transactionTime;
	}


}
