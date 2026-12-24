package com.vfs.loan;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Loan {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	public Long id;
	public Long customerUserId;
	public Long vehicleId;
	public long vehiclePriceVersion;
	@Column(precision = 14, scale = 2)
	public BigDecimal amount;
	@Column(precision = 14, scale = 2)
	public BigDecimal downPayment;
	public int tenureMonths;
	public String status = "DRAFT";
	@Version
	public Long version;
}
